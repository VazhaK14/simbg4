package apap.ti._6.simbg_2406495911_be.services.pemakaian;

import apap.ti._6.simbg_2406495911_be.dto.integration.simbg1.BahanResep;
import apap.ti._6.simbg_2406495911_be.dto.integration.simbg1.KebutuhanBahanMenu;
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
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PemakaianBahanDraftServiceImpl implements PemakaianBahanDraftService {
    private final DapurRepository dapurRepository;
    private final BahanBakuRepository bahanBakuRepository;
    private final PemakaianBahanRepository pemakaianBahanRepository;
    private final PemakaianBahanResponseMapper responseMapper;

    public PemakaianBahanDraftServiceImpl(
            DapurRepository dapurRepository,
            BahanBakuRepository bahanBakuRepository,
            PemakaianBahanRepository pemakaianBahanRepository,
            PemakaianBahanResponseMapper responseMapper) {
        this.dapurRepository = dapurRepository;
        this.bahanBakuRepository = bahanBakuRepository;
        this.pemakaianBahanRepository = pemakaianBahanRepository;
        this.responseMapper = responseMapper;
    }

    @Override
    @Transactional
    public PemakaianBahanResponse create(
            String dapurId,
            KebutuhanBahanMenu menu,
            LocalDate tanggalProduksi,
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
                        .tanggalProduksi(tanggalProduksi)
                        .jumlahPorsi(jumlahPorsi)
                        .status(StatusPemakaian.DRAFT)
                        .dibuatOleh(dibuatOleh)
                        .namaPembuat(namaPembuat)
                        .build();

        List<DetailPemakaianBahan> detail = hitungDetail(menu, pemakaian, jumlahPorsi);
        pemakaianBahanRepository.insertDraft(pemakaian, detail);
        return responseMapper.toResponse(pemakaian, detail);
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
        if (bahan.getJumlahUntukTargetPorsi() != null) {
            return requirePositive(bahan.getJumlahUntukTargetPorsi())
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
        if (bahan.getSatuan() == Satuan.BUTIR || bahan.getSatuan() == Satuan.BUNGKUS) {
            kebutuhan = kebutuhan.setScale(0, RoundingMode.CEILING);
        }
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
}
