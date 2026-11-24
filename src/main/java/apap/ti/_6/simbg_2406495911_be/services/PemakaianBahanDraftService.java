package apap.ti._6.simbg_2406495911_be.services;

import apap.ti._6.simbg_2406495911_be.dto.integration.simbg1.BahanResep;
import apap.ti._6.simbg_2406495911_be.dto.integration.simbg1.KebutuhanBahanMenu;
import apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian.Detail;
import apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian.PemakaianBahanResponse;
import apap.ti._6.simbg_2406495911_be.enums.bahanbaku.Satuan;
import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;
import apap.ti._6.simbg_2406495911_be.exceptions.ServiceUnavailableException;
import apap.ti._6.simbg_2406495911_be.exceptions.pemakaian.PemakaianConflictException;
import apap.ti._6.simbg_2406495911_be.models.BahanBaku;
import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.models.DetailPemakaianBahan;
import apap.ti._6.simbg_2406495911_be.models.PemakaianBahan;
import apap.ti._6.simbg_2406495911_be.repositories.BahanBakuRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DapurRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PemakaianBahanRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PemakaianBahanDraftService {
    private final DapurRepository dapurRepository;
    private final BahanBakuRepository bahanBakuRepository;
    private final PemakaianBahanRepository pemakaianBahanRepository;
    private final BatchPersediaanService batchPersediaanService;

    public PemakaianBahanDraftService(
            DapurRepository dapurRepository,
            BahanBakuRepository bahanBakuRepository,
            PemakaianBahanRepository pemakaianBahanRepository,
            BatchPersediaanService batchPersediaanService) {
        this.dapurRepository = dapurRepository;
        this.bahanBakuRepository = bahanBakuRepository;
        this.pemakaianBahanRepository = pemakaianBahanRepository;
        this.batchPersediaanService = batchPersediaanService;
    }

    @Transactional
    public PemakaianBahanResponse create(
            String dapurId,
            KebutuhanBahanMenu menu,
            int jumlahPorsi,
            String dibuatOleh,
            String namaPembuat) {
        // Serialize the duplicate check and insert for the same kitchen.
        Dapur dapur =
                dapurRepository
                        .findByIdForUpdate(dapurId)
                        .orElseThrow(
                                () ->
                                        new PemakaianConflictException(
                                                "Dapur belum tersedia di SIMBG4"));
        if (pemakaianBahanRepository.existsByDapurIdAndMenuSiklusIdAndStatusNot(
                dapurId, menu.getMenuSiklusId(), StatusPemakaian.DIBATALKAN)) {
            throw new PemakaianConflictException("Menu sudah memiliki pemakaian di dapur ini");
        }

        PemakaianBahan pemakaian =
                PemakaianBahan.builder()
                        .dapur(dapur)
                        .menuSiklusId(menu.getMenuSiklusId())
                        .namaMenu(menu.getNamaMenu())
                        .tanggalProduksi(menu.getTanggal())
                        .jumlahPorsi(jumlahPorsi)
                        .status(StatusPemakaian.DRAFT)
                        .dibuatOleh(dibuatOleh)
                        .namaPembuat(namaPembuat)
                        .build();

        List<DetailPemakaianBahan> detail = hitungDetail(menu, pemakaian, jumlahPorsi);
        Map<String, BigDecimal> stokLayak =
                batchPersediaanService.findAll(dapurId, null, null).stream()
                        .collect(
                                Collectors.toMap(
                                        stok -> stok.getBahanBakuId(),
                                        stok -> BigDecimal.valueOf(stok.getTotalStokTersedia())));
        pemakaianBahanRepository.insertDraft(pemakaian, detail);

        return PemakaianBahanResponse.builder()
                .id(pemakaian.getId())
                .dapurId(dapurId)
                .namaDapur(dapur.getNama())
                .menuSiklusId(pemakaian.getMenuSiklusId())
                .namaMenu(pemakaian.getNamaMenu())
                .tanggalProduksi(pemakaian.getTanggalProduksi())
                .jumlahPorsi(jumlahPorsi)
                .status(pemakaian.getStatus())
                .dibuatOleh(dibuatOleh)
                .namaPembuat(namaPembuat)
                .detail(detail.stream().map(bahan -> toResponse(bahan, stokLayak)).toList())
                .build();
    }

    private List<DetailPemakaianBahan> hitungDetail(
            KebutuhanBahanMenu menu, PemakaianBahan pemakaian, int porsi) {
        if (menu.getBahan().stream()
                .anyMatch(bahan -> bahan == null || !StringUtils.hasText(bahan.getBahanBakuId()))) {
            throw new ServiceUnavailableException("SIMBG1");
        }
        List<String> ids =
                menu.getBahan().stream().map(BahanResep::getBahanBakuId).distinct().toList();
        Map<String, BahanBaku> bahanBaku =
                bahanBakuRepository.findAllById(ids).stream()
                        .collect(Collectors.toMap(BahanBaku::getId, Function.identity()));
        Map<String, BigDecimal> kebutuhan = new LinkedHashMap<>();
        BigDecimal porsiPemakaian = BigDecimal.valueOf(porsi);
        BigDecimal targetResep = BigDecimal.valueOf(menu.getTargetPorsiResep());
        for (BahanResep bahan : menu.getBahan()) {
            BahanBaku lokal = bahanBaku.get(bahan.getBahanBakuId());
            if (lokal == null) {
                throw new PemakaianConflictException(
                        "Bahan " + bahan.getBahanBakuId() + " belum tersedia di SIMBG4");
            }
            Satuan satuan = parseSatuan(bahan.getSatuan());
            if (satuan != lokal.getSatuan()) {
                throw new PemakaianConflictException(
                        "Satuan bahan " + lokal.getId() + " berbeda dengan satuan stok");
            }
            kebutuhan.merge(
                    lokal.getId(),
                    hitungJumlah(bahan, porsiPemakaian, targetResep),
                    BigDecimal::add);
        }
        return kebutuhan.entrySet().stream()
                .map(entry -> toDetail(pemakaian, bahanBaku.get(entry.getKey()), entry.getValue()))
                .toList();
    }

    private BigDecimal hitungJumlah(BahanResep bahan, BigDecimal porsi, BigDecimal targetResep) {
        if (bahan.getJumlah() != null) {
            return requirePositive(bahan.getJumlah())
                    .multiply(porsi)
                    .divide(targetResep, MathContext.DECIMAL128);
        }
        return requirePositive(bahan.getJumlahPerPorsiResep()).multiply(porsi);
    }

    private BigDecimal requirePositive(BigDecimal value) {
        if (value == null || value.signum() <= 0) {
            throw new ServiceUnavailableException("SIMBG1");
        }
        return value;
    }

    private Satuan parseSatuan(String satuan) {
        if (!StringUtils.hasText(satuan)) {
            throw new ServiceUnavailableException("SIMBG1");
        }
        try {
            return Satuan.valueOf(satuan.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new ServiceUnavailableException("SIMBG1", exception);
        }
    }

    private DetailPemakaianBahan toDetail(
            PemakaianBahan pemakaian, BahanBaku bahan, BigDecimal kebutuhan) {
        double jumlah = kebutuhan.doubleValue();
        if (!Double.isFinite(jumlah) || jumlah <= 0) {
            throw new ServiceUnavailableException("SIMBG1");
        }
        return DetailPemakaianBahan.builder()
                .pemakaianBahan(pemakaian)
                .bahanBaku(bahan)
                .jumlahKebutuhan(jumlah)
                .jumlahDipakai(0)
                .satuan(bahan.getSatuan())
                .build();
    }

    private Detail toResponse(DetailPemakaianBahan detail, Map<String, BigDecimal> stokLayak) {
        BahanBaku bahan = detail.getBahanBaku();
        BigDecimal kebutuhan = BigDecimal.valueOf(detail.getJumlahKebutuhan());
        BigDecimal stok = stokLayak.getOrDefault(bahan.getId(), BigDecimal.ZERO);
        return Detail.builder()
                .id(detail.getId())
                .bahanBakuId(bahan.getId())
                .namaBahan(bahan.getNama())
                .jumlahKebutuhan(kebutuhan)
                .jumlahDipakai(detail.getJumlahDipakai())
                .satuan(detail.getSatuan())
                .stokLayak(stok)
                .kekurangan(kebutuhan.subtract(stok).max(BigDecimal.ZERO))
                .build();
    }
}
