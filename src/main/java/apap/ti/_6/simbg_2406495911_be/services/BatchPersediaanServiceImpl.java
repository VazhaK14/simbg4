package apap.ti._6.simbg_2406495911_be.services;

import apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan.PersediaanFilterOptionsResponse;
import apap.ti._6.simbg_2406495911_be.enums.bahanbaku.Satuan;
import apap.ti._6.simbg_2406495911_be.dto.requests.batchpersediaan.KeluarkanPersediaanRequest;
import apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan.BatchPersediaanResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan.MasaSimpanResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan.PersediaanDetailResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan.PersediaanSummaryResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.internal.StokLayakResponse;
import apap.ti._6.simbg_2406495911_be.enums.batchpersediaan.StatusMasaSimpan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Alasan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Jenis;
import apap.ti._6.simbg_2406495911_be.exceptions.batchpersediaan.BatchPersediaanNotFoundException;
import apap.ti._6.simbg_2406495911_be.exceptions.batchpersediaan.InvalidBatchPersediaanRequestException;
import apap.ti._6.simbg_2406495911_be.exceptions.batchpersediaan.InvalidBatchPersediaanStateException;
import apap.ti._6.simbg_2406495911_be.exceptions.batchpersediaan.ListBatchPersediaanNotFoundException;
import apap.ti._6.simbg_2406495911_be.mapper.mutasistok.MutasiStokResponseMapper;
import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;
import apap.ti._6.simbg_2406495911_be.models.MutasiStok;
import apap.ti._6.simbg_2406495911_be.repositories.BatchPersediaanRepository;
import apap.ti._6.simbg_2406495911_be.repositories.MutasiStokRepository;
import apap.ti._6.simbg_2406495911_be.security.DapurScope;
import apap.ti._6.simbg_2406495911_be.services.mutasistok.MutasiStokService;
import apap.ti._6.simbg_2406495911_be.utils.MasaSimpanUtil;

import jakarta.transaction.Transactional;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Locale;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class BatchPersediaanServiceImpl implements BatchPersediaanService {
    private final BatchPersediaanRepository batchPersediaanRepository;
    private final MutasiStokRepository mutasiStokRepository;
    private final MutasiStokService mutasiStokService;
    private final MutasiStokResponseMapper mutasiResponseMapper;

    public BatchPersediaanServiceImpl(
            BatchPersediaanRepository batchPersediaanRepository,
            MutasiStokRepository mutasiStokRepository,
            MutasiStokService mutasiStokService,
            MutasiStokResponseMapper mutasiResponseMapper) {
        this.batchPersediaanRepository = batchPersediaanRepository;
        this.mutasiStokRepository = mutasiStokRepository;
        this.mutasiStokService = mutasiStokService;
        this.mutasiResponseMapper = mutasiResponseMapper;
    }

    @Override
    public List<PersediaanSummaryResponse> findAll(
            String dapurId, String kategori, String kondisi) {
        DapurScope scope = DapurScope.current();
        if (dapurId != null && !scope.allows(dapurId)) {
            return List.of();
        }
        String effectiveDapurId = dapurId == null ? scope.dapurId() : dapurId;
        return summarize(findBatches(effectiveDapurId)).stream()
                .filter(summary -> kategori == null || summary.getKategori().equalsIgnoreCase(kategori))
                .filter(summary -> kondisi == null || summary.getKondisiStok().equalsIgnoreCase(kondisi))
                .toList();
    }

    @Override
    public List<StokLayakResponse> findStokLayak(String dapurId, String bahanBakuId) {
        List<BatchPersediaan> batches = bahanBakuId == null
                ? batchPersediaanRepository.findAllByDapurId(dapurId)
                : batchPersediaanRepository.findAllByDapurIdAndBahanBakuId(dapurId, bahanBakuId);
        return summarize(batches).stream().map(StokLayakResponse::from).toList();
    }

    private List<PersediaanSummaryResponse> summarize(List<BatchPersediaan> batches) {
        LocalDate today = LocalDate.now();
        Map<String, List<BatchPersediaan>> grouped =
                batches.stream()
                        .sorted(
                                Comparator.comparing(
                                                (BatchPersediaan batch) -> batch.getDapur().getId())
                                        .thenComparing(batch -> batch.getBahanBaku().getId()))
                        .collect(
                                Collectors.groupingBy(
                                        batch ->
                                                batch.getDapur().getId()
                                                        + "|"
                                                        + batch.getBahanBaku().getId(),
                                        LinkedHashMap::new,
                                        Collectors.toList()));

        return grouped.values().stream()
                .map(group -> toSummary(group, today))
                .toList();
    }

    @Override
    public PersediaanDetailResponse findDetail(String dapurId, String bahanId) {
        DapurScope.current().requireAccess(dapurId);
        List<BatchPersediaan> batches =
                batchPersediaanRepository.findAllByDapurIdAndBahanBakuId(dapurId, bahanId).stream()
                        .sorted(Comparator.comparing(BatchPersediaan::getTanggalKadaluarsa)
                                .thenComparing(BatchPersediaan::getId))
                        .toList();
        if (batches.isEmpty()) {
            throw new ListBatchPersediaanNotFoundException(dapurId, bahanId);
        }
        LocalDate today = LocalDate.now();
        List<String> batchIds = batches.stream().map(BatchPersediaan::getId).toList();
        List<MutasiStok> histori = mutasiStokRepository.findAllByBatchPersediaanIdIn(batchIds).stream()
                .sorted(Comparator.comparing(MutasiStok::getTanggalMutasi).reversed())
                .toList();
        return PersediaanDetailResponse.builder()
                .persediaan(toSummary(batches, today))
                .batch(batches.stream().map(batch -> toBatchResponse(batch, today)).toList())
                .historiMutasi(mutasiResponseMapper.toResponses(histori))
                .build();
    }

    @Override
    public BatchPersediaan findById(String id) {
        BatchPersediaan batch = batchPersediaanRepository
                .findById(id)
                .orElseThrow(() -> new BatchPersediaanNotFoundException(id));
        DapurScope.current().requireAccess(batch.getDapur().getId());
        return batch;
    }

    @Override
    public List<MasaSimpanResponse> findAllPersediaanByMasaSimpan() {
        LocalDate today = LocalDate.now();
        List<BatchPersediaan> batches = findBatches(DapurScope.current().dapurId());
        return batches.stream()
                .map(batch -> toMasaSimpanResponse(batch, today))
                .filter(batch -> batch.getStatusMasaSimpan() != StatusMasaSimpan.HABIS)
                .sorted(Comparator.comparingInt(
                                (MasaSimpanResponse batch) -> statusPriority(batch.getStatusMasaSimpan()))
                        .thenComparing(MasaSimpanResponse::getTanggalKadaluarsa)
                        .thenComparing(MasaSimpanResponse::getBatchId))
                .toList();
    }

    @Override
    public BatchPersediaanResponse findExpiredBatchById(String id) {
        BatchPersediaan batch = findById(id);
        LocalDate today = LocalDate.now();
        requireExpiredStock(batch, today);
        return toBatchResponse(batch, today);
    }

    private void requireExpiredStock(BatchPersediaan batch, LocalDate today) {
        if (statusAt(batch, today) != StatusMasaSimpan.KADALUWARSA) {
            throw new InvalidBatchPersediaanStateException(
                    "Batch belum kadaluarsa atau tidak memiliki stok tersedia!");
        }
    }

    @Override
    public void keluarkanStokKadaluarsa(String id, KeluarkanPersediaanRequest request) {
        BatchPersediaan batch = batchPersediaanRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new BatchPersediaanNotFoundException(id));
        DapurScope.current().requireAccess(batch.getDapur().getId());
        requireExpiredStock(batch, LocalDate.now());
        if (!Double.isFinite(request.getJumlahKeluar()) || request.getJumlahKeluar() <= 0) {
            throw new InvalidBatchPersediaanRequestException(
                    "Jumlah stok yang dikeluarkan harus lebih dari 0!");
        }
        if (request.getJumlahKeluar() > batch.getStokTersedia()) {
            throw new InvalidBatchPersediaanRequestException(
                    "Jumlah stok yang dikeluarkan tidak boleh melebihi stok tersedia!");
        }
        mutasiStokService.createMutasiStok(
                id,
                Jenis.KELUAR,
                request.getJumlahKeluar(),
                Alasan.KADALUWARSA,
                null,
                request.getKeterangan());
    }

    @Scheduled(cron = "0 0 * * * *")
    public void perbaruiStatusMasaSimpan() {
        LocalDate today = LocalDate.now();
        batchPersediaanRepository.updateStatusMasaSimpan(
                today, today.plusDays(7), StatusMasaSimpan.HABIS, StatusMasaSimpan.KADALUWARSA,
                StatusMasaSimpan.MENDEKATI_KADALUWARSA, StatusMasaSimpan.AMAN);
    }

    private List<BatchPersediaan> findBatches(String dapurId) {
        return dapurId == null
                ? batchPersediaanRepository.findAll()
                : batchPersediaanRepository.findAllByDapurId(dapurId);
    }

    private StatusMasaSimpan statusAt(BatchPersediaan batch, LocalDate today) {
        return MasaSimpanUtil.determineStatus(batch.getStokTersedia(), batch.getTanggalKadaluarsa(), today);
    }

    private BatchPersediaanResponse toBatchResponse(BatchPersediaan batch, LocalDate today) {
        BatchPersediaanResponse response = batch.toResponse();
        response.setStatusMasaSimpan(statusAt(batch, today));
        return response;
    }

    private PersediaanSummaryResponse toSummary(List<BatchPersediaan> batches, LocalDate today) {
        BatchPersediaan first = batches.getFirst();
        BigDecimal totalStok =
                batches.stream()
                        .filter(batch -> {
                            StatusMasaSimpan status = statusAt(batch, today);
                            return status == StatusMasaSimpan.AMAN
                                    || status == StatusMasaSimpan.MENDEKATI_KADALUWARSA;
                        })
                        .map(batch -> BigDecimal.valueOf(batch.getStokTersedia()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
        double stokMinimum = first.getBahanBaku().getStokMinimum();
        return PersediaanSummaryResponse.builder()
                .id(first.getId())
                .dapurId(first.getDapur().getId())
                .namaDapur(first.getDapur().getNama())
                .bahanBakuId(first.getBahanBaku().getId())
                .namaBahan(first.getBahanBaku().getNama())
                .kategori(first.getBahanBaku().getKategori())
                .satuan(first.getBahanBaku().getSatuan())
                .totalStokTersedia(totalStok.doubleValue())
                .stokMinimum(stokMinimum)
                .kondisiStok(totalStok.compareTo(BigDecimal.valueOf(stokMinimum)) > 0 ? "AMAN" : "STOK_RENDAH")
                .build();
    }

    private int statusPriority(StatusMasaSimpan status) {
        return switch (status) {
            case KADALUWARSA -> 0;
            case MENDEKATI_KADALUWARSA -> 1;
            case AMAN -> 2;
            case HABIS -> 3;
        };
    }

    @Override
    public Page<PersediaanSummaryResponse> findPage(
            String dapurId, String kategori, String kondisi, Pageable pageable) {
        DapurScope scope = DapurScope.current();
        if (dapurId != null && !scope.allows(dapurId)) {
            return Page.empty(pageable);
        }
        String effectiveDapurId = dapurId == null ? scope.dapurId() : dapurId;
        return batchPersediaanRepository.findSummaryPage(effectiveDapurId,
                kategori == null ? null : kategori.toLowerCase(Locale.ROOT),
                kondisi == null ? null : kondisi.toUpperCase(Locale.ROOT),
                LocalDate.now(), pageable).map(row -> PersediaanSummaryResponse.builder()
                        .id(row.getId())
                        .dapurId(row.getDapurId())
                        .namaDapur(row.getNamaDapur())
                        .bahanBakuId(row.getBahanBakuId())
                        .namaBahan(row.getNamaBahan())
                        .kategori(row.getKategori())
                        .satuan(Satuan.valueOf(row.getSatuan()))
                        .totalStokTersedia(row.getTotalStokTersedia().doubleValue())
                        .stokMinimum(row.getStokMinimum())
                        .kondisiStok(row.getKondisiStok())
                        .build());
    }

    @Override
    public Page<MasaSimpanResponse> findMasaSimpanPage(Pageable pageable) {
        LocalDate today = LocalDate.now();
        return batchPersediaanRepository.findMasaSimpanPage(DapurScope.current().dapurId(), pageable)
                .map(batch -> toMasaSimpanResponse(batch, today));
    }

    private MasaSimpanResponse toMasaSimpanResponse(BatchPersediaan batch, LocalDate today) {
        return MasaSimpanResponse.builder()
                .batchId(batch.getId())
                .namaDapur(batch.getDapur().getNama())
                .namaBahan(batch.getBahanBaku().getNama())
                .kodeBatch(batch.getKodeBatch())
                .tanggalMasuk(batch.getTanggalMasuk())
                .tanggalKadaluarsa(batch.getTanggalKadaluarsa())
                .sisaHari(ChronoUnit.DAYS.between(today, batch.getTanggalKadaluarsa()))
                .stokTersedia(batch.getStokTersedia())
                .statusMasaSimpan(statusAt(batch, today))
                .build();
    }

    @Override
    public PersediaanFilterOptionsResponse findFilterOptions() {
        String dapurId = DapurScope.current().dapurId();
        var dapur = batchPersediaanRepository.findDapurOptions(dapurId).stream()
                .map(option -> new PersediaanFilterOptionsResponse.DapurOption(option.getId(), option.getNama()))
                .toList();
        return new PersediaanFilterOptionsResponse(dapur, batchPersediaanRepository.findCategoryOptions(dapurId));
    }
}
