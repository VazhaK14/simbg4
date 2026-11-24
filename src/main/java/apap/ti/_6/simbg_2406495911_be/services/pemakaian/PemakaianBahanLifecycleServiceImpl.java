package apap.ti._6.simbg_2406495911_be.services.pemakaian;

import apap.ti._6.simbg_2406495911_be.dto.requests.pemakaian.BatalkanPemakaianBahanRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.pemakaian.KonfirmasiPemakaianBahanRequest;
import apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian.KekuranganBahanResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian.PemakaianBahanResponse;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Alasan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Jenis;
import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;
import apap.ti._6.simbg_2406495911_be.exceptions.pemakaian.InvalidPemakaianRequestException;
import apap.ti._6.simbg_2406495911_be.exceptions.pemakaian.PemakaianBahanNotFoundException;
import apap.ti._6.simbg_2406495911_be.exceptions.pemakaian.PemakaianConflictException;
import apap.ti._6.simbg_2406495911_be.exceptions.pemakaian.StokPemakaianTidakCukupException;
import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;
import apap.ti._6.simbg_2406495911_be.models.DetailPemakaianBahan;
import apap.ti._6.simbg_2406495911_be.models.MutasiStok;
import apap.ti._6.simbg_2406495911_be.models.PemakaianBahan;
import apap.ti._6.simbg_2406495911_be.repositories.BatchPersediaanRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DetailPemakaianBahanRepository;
import apap.ti._6.simbg_2406495911_be.repositories.MutasiStokRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PemakaianBahanRepository;
import apap.ti._6.simbg_2406495911_be.security.DapurScope;
import apap.ti._6.simbg_2406495911_be.services.mutasistok.MutasiStokService;
import apap.ti._6.simbg_2406495911_be.utils.MasaSimpanUtil;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PemakaianBahanLifecycleServiceImpl implements PemakaianBahanLifecycleService {
    private static final ZoneId JAKARTA = ZoneId.of("Asia/Jakarta");

    private final PemakaianBahanRepository pemakaianRepository;
    private final DetailPemakaianBahanRepository detailRepository;
    private final BatchPersediaanRepository batchRepository;
    private final MutasiStokRepository mutasiRepository;
    private final MutasiStokService mutasiStokService;
    private final PemakaianBahanResponseMapper responseMapper;

    public PemakaianBahanLifecycleServiceImpl(
            PemakaianBahanRepository pemakaianRepository,
            DetailPemakaianBahanRepository detailRepository,
            BatchPersediaanRepository batchRepository,
            MutasiStokRepository mutasiRepository,
            MutasiStokService mutasiStokService,
            PemakaianBahanResponseMapper responseMapper) {
        this.pemakaianRepository = pemakaianRepository;
        this.detailRepository = detailRepository;
        this.batchRepository = batchRepository;
        this.mutasiRepository = mutasiRepository;
        this.mutasiStokService = mutasiStokService;
        this.responseMapper = responseMapper;
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public PemakaianBahanResponse findDetail(String id) {
        PemakaianBahan pemakaian = pemakaianRepository.findById(id)
                .orElseThrow(() -> new PemakaianBahanNotFoundException(id));
        DapurScope.current().requireAccess(pemakaian.getDapur().getId());

        List<DetailPemakaianBahan> details = findDetails(id);
        List<MutasiStok> mutasi = List.of();
        if (pemakaian.getStatus() == StatusPemakaian.DIKONFIRMASI && !details.isEmpty()) {
            List<String> referensiIds = details.stream().map(DetailPemakaianBahan::getId).toList();
            mutasi = mutasiRepository.findRiwayatPemakaian(pemakaian.getDapur().getId(), referensiIds);
        }
        return responseMapper.toDetailResponse(pemakaian, details, mutasi);
    }

    @Override
    @Transactional
    public PemakaianBahanResponse konfirmasi(
            String id, KonfirmasiPemakaianBahanRequest request, Jwt actor) {
        PemakaianBahan pemakaian = findDraftForUpdate(id);
        List<DetailPemakaianBahan> details = findDetails(id);
        if (details.isEmpty()) {
            throw new PemakaianConflictException("Pemakaian belum memiliki detail bahan");
        }

        Map<String, BigDecimal> jumlahDipakai = resolveJumlahDipakai(request, details);
        Set<String> bahanIds = details.stream().map(detail -> detail.getBahanBaku().getId())
                .collect(Collectors.toSet());
        if (bahanIds.size() != details.size()) {
            throw new PemakaianConflictException("Pemakaian memiliki detail bahan yang duplikat");
        }

        // Lock all eligible rows before checking availability so concurrent writes cannot change the plan.
        List<BatchPersediaan> batches = batchRepository.findBatchLayakForUpdate(
                pemakaian.getDapur().getId(), bahanIds, LocalDate.now());
        requireStokCukup(details, jumlahDipakai, MasaSimpanUtil.totalStokPerBahan(batches));

        Map<String, List<BatchPersediaan>> batchPerBahan = batches.stream()
                .collect(Collectors.groupingBy(batch -> batch.getBahanBaku().getId()));
        List<MutasiStok> mutasi = new ArrayList<>();
        for (DetailPemakaianBahan detail : details) {
            BigDecimal jumlah = jumlahDipakai.get(detail.getId());
            keluarkanStok(detail, jumlah, batchPerBahan.get(detail.getBahanBaku().getId()), mutasi);
            detail.setJumlahDipakai(jumlah.doubleValue());
        }
        pemakaian.konfirmasi(actor.getSubject(), actor.getClaimAsString("nama"), LocalDateTime.now(JAKARTA));
        pemakaianRepository.flush();
        return responseMapper.toDetailResponse(pemakaian, details, mutasi);
    }

    @Override
    @Transactional
    public PemakaianBahanResponse batalkan(BatalkanPemakaianBahanRequest request, Jwt actor) {
        PemakaianBahan pemakaian = findDraftForUpdate(request.getId().trim());
        pemakaian.batalkan(request.getAlasan().trim(), actor.getSubject(),
                actor.getClaimAsString("nama"), LocalDateTime.now(JAKARTA));
        pemakaianRepository.flush();
        return responseMapper.toDetailResponse(pemakaian, findDetails(pemakaian.getId()), List.of());
    }

    private PemakaianBahan findDraftForUpdate(String id) {
        PemakaianBahan pemakaian = pemakaianRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new PemakaianBahanNotFoundException(id));
        DapurScope.current().requireAccess(pemakaian.getDapur().getId());
        if (pemakaian.getStatus() != StatusPemakaian.DRAFT) {
            throw new PemakaianConflictException("Hanya pemakaian berstatus DRAFT yang dapat diubah");
        }
        return pemakaian;
    }

    private List<DetailPemakaianBahan> findDetails(String id) {
        return detailRepository.findAllByPemakaianBahanIdOrderByCreatedAtAscIdAsc(id);
    }

    private Map<String, BigDecimal> resolveJumlahDipakai(
            KonfirmasiPemakaianBahanRequest request, List<DetailPemakaianBahan> details) {
        Map<String, BigDecimal> overrides = new HashMap<>();
        Set<String> detailIds = details.stream().map(DetailPemakaianBahan::getId).collect(Collectors.toSet());
        if (request != null && request.getDetail() != null) {
            for (KonfirmasiPemakaianBahanRequest.Detail override : request.getDetail()) {
                String id = override.getId();
                if (!detailIds.contains(id)) {
                    throw new InvalidPemakaianRequestException("ID detail " + id + " bukan milik pemakaian ini");
                }
                BigDecimal jumlah = normalizeJumlah(override.getJumlahDipakai().doubleValue());
                if (overrides.putIfAbsent(id, jumlah) != null) {
                    throw new InvalidPemakaianRequestException("ID detail " + id + " dikirim lebih dari sekali");
                }
            }
        }
        Map<String, BigDecimal> jumlah = new HashMap<>();
        for (DetailPemakaianBahan detail : details) {
            BigDecimal override = overrides.get(detail.getId());
            jumlah.put(detail.getId(), override == null ? normalizeJumlah(detail.getJumlahKebutuhan()) : override);
        }
        return jumlah;
    }

    private BigDecimal normalizeJumlah(double jumlah) {
        if (!Double.isFinite(jumlah) || jumlah <= 0) {
            throw new InvalidPemakaianRequestException("Jumlah dipakai harus lebih dari 0 dan dapat disimpan");
        }
        return BigDecimal.valueOf(jumlah);
    }

    private void requireStokCukup(
            List<DetailPemakaianBahan> details, Map<String, BigDecimal> jumlah, Map<String, BigDecimal> stok) {
        List<KekuranganBahanResponse> kekurangan = new ArrayList<>();
        for (DetailPemakaianBahan detail : details) {
            String bahanId = detail.getBahanBaku().getId();
            BigDecimal dibutuhkan = jumlah.get(detail.getId());
            BigDecimal tersedia = stok.getOrDefault(bahanId, BigDecimal.ZERO);
            BigDecimal kurang = dibutuhkan.subtract(tersedia);
            if (kurang.signum() > 0) {
                kekurangan.add(KekuranganBahanResponse.builder()
                        .id(detail.getId())
                        .bahanBakuId(bahanId)
                        .namaBahan(detail.getBahanBaku().getNama())
                        .satuan(detail.getSatuan())
                        .dibutuhkan(dibutuhkan)
                        .stokLayak(tersedia)
                        .kurang(kurang)
                        .build());
            }
        }
        if (!kekurangan.isEmpty()) {
            throw new StokPemakaianTidakCukupException(kekurangan);
        }
    }

    private void keluarkanStok(
            DetailPemakaianBahan detail, BigDecimal jumlah, List<BatchPersediaan> batches,
            List<MutasiStok> mutasi) {
        BigDecimal sisa = jumlah;
        for (BatchPersediaan batch : batches) {
            if (sisa.signum() == 0) {
                break;
            }
            BigDecimal diambil = sisa.min(BigDecimal.valueOf(batch.getStokTersedia()));
            mutasi.add(mutasiStokService.createMutasiStok(
                    batch.getId(), Jenis.KELUAR, diambil.doubleValue(), Alasan.PEMAKAIAN, detail.getId(), null));
            sisa = sisa.subtract(diambil);
        }
    }
}
