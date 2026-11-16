package apap.ti._6.simbg_2406495911_be.services;

import apap.ti._6.simbg_2406495911_be.dto.requests.batchpersediaan.KeluarkanPersediaanRequest;
import apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan.MasaSimpanResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan.PersediaanDetailResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan.PersediaanSummaryResponse;
import apap.ti._6.simbg_2406495911_be.enums.batchpersediaan.StatusMasaSimpan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Alasan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Jenis;
import apap.ti._6.simbg_2406495911_be.exceptions.batchpersediaan.BatchPersediaanNotFoundException;
import apap.ti._6.simbg_2406495911_be.exceptions.batchpersediaan.InvalidBatchPersediaanStateException;
import apap.ti._6.simbg_2406495911_be.exceptions.batchpersediaan.ListBatchPersediaanNotFoundException;
import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;
import apap.ti._6.simbg_2406495911_be.models.MutasiStok;
import apap.ti._6.simbg_2406495911_be.repositories.BatchPersediaanRepository;
import apap.ti._6.simbg_2406495911_be.repositories.MutasiStokRepository;
import apap.ti._6.simbg_2406495911_be.services.mutasistok.MutasiStokService;
import apap.ti._6.simbg_2406495911_be.utils.MasaSimpanUtil;

import jakarta.transaction.Transactional;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class BatchPersediaanServiceImpl implements BatchPersediaanService {
    private final BatchPersediaanRepository batchPersediaanRepository;
    private final MutasiStokRepository mutasiStokRepository;
    private final MutasiStokService mutasiStokService;

    public BatchPersediaanServiceImpl(
            BatchPersediaanRepository batchPersediaanRepository,
            MutasiStokRepository mutasiStokRepository,
            MutasiStokService mutasiStokService) {
        this.batchPersediaanRepository = batchPersediaanRepository;
        this.mutasiStokRepository = mutasiStokRepository;
        this.mutasiStokService = mutasiStokService;
    }

    @Override
    public List<PersediaanSummaryResponse> findAll(
            String dapurId, String kategori, String kondisi) {
        refreshStatuses();
        Map<String, List<BatchPersediaan>> grouped =
                batchPersediaanRepository.findAll().stream()
                        .sorted(
                                Comparator.comparing(
                                                (BatchPersediaan batch) -> batch.getDapur().getId())
                                        .thenComparing(batch -> batch.getBahanBaku().getId()))
                        .collect(
                                java.util.stream.Collectors.groupingBy(
                                        batch ->
                                                batch.getDapur().getId()
                                                        + "|"
                                                        + batch.getBahanBaku().getId(),
                                        LinkedHashMap::new,
                                        java.util.stream.Collectors.toList()));

        return grouped.values().stream()
                .map(this::toSummary)
                .filter(summary -> dapurId == null || summary.getDapurId().equals(dapurId))
                .filter(
                        summary ->
                                kategori == null
                                        || summary.getKategori().equalsIgnoreCase(kategori))
                .filter(
                        summary ->
                                kondisi == null
                                        || summary.getKondisiStok().equalsIgnoreCase(kondisi))
                .toList();
    }

    @Override
    public PersediaanDetailResponse findDetail(String dapurId, String bahanId) {
        refreshStatuses();
        List<BatchPersediaan> batches =
                batchPersediaanRepository.findAllByDapurIdAndBahanBakuId(dapurId, bahanId).stream()
                        .sorted(Comparator.comparing(BatchPersediaan::getTanggalKadaluarsa))
                        .toList();
        if (batches.isEmpty()) {
            throw new ListBatchPersediaanNotFoundException(dapurId, bahanId);
        }
        List<String> batchIds = batches.stream().map(BatchPersediaan::getId).toList();
        return PersediaanDetailResponse.builder()
                .persediaan(toSummary(batches))
                .batch(batches.stream().map(BatchPersediaan::toResponse).toList())
                .historiMutasi(
                        mutasiStokRepository.findAllByBatchPersediaanIdIn(batchIds).stream()
                                .sorted(
                                        Comparator.comparing(MutasiStok::getTanggalMutasi)
                                                .reversed())
                                .map(MutasiStok::toResponse)
                                .toList())
                .build();
    }

    @Override
    public BatchPersediaan findById(String id) {
        return batchPersediaanRepository
                .findById(id)
                .orElseThrow(() -> new BatchPersediaanNotFoundException(id));
    }

    @Override
    public List<MasaSimpanResponse> findAllPersediaanByMasaSimpan() {
        refreshStatuses();
        LocalDate today = LocalDate.now();
        return batchPersediaanRepository.findAll().stream()
                .filter(batch -> batch.getStatusMasaSimpan() != StatusMasaSimpan.HABIS)
                .sorted(
                        Comparator.comparingInt(
                                        (BatchPersediaan batch) ->
                                                statusPriority(batch.getStatusMasaSimpan()))
                                .thenComparing(BatchPersediaan::getTanggalKadaluarsa))
                .map(
                        batch ->
                                MasaSimpanResponse.builder()
                                        .batchId(batch.getId())
                                        .namaDapur(batch.getDapur().getNama())
                                        .namaBahan(batch.getBahanBaku().getNama())
                                        .kodeBatch(batch.getKodeBatch())
                                        .tanggalMasuk(batch.getTanggalMasuk())
                                        .tanggalKadaluarsa(batch.getTanggalKadaluarsa())
                                        .sisaHari(
                                                ChronoUnit.DAYS.between(
                                                        today, batch.getTanggalKadaluarsa()))
                                        .stokTersedia(batch.getStokTersedia())
                                        .statusMasaSimpan(batch.getStatusMasaSimpan())
                                        .build())
                .toList();
    }

    @Override
    public BatchPersediaan findExpiredBatchById(String id) {
        BatchPersediaan batch = findById(id);
        updateStatus(batch, LocalDate.now());
        if (batch.getStatusMasaSimpan() != StatusMasaSimpan.KADALUWARSA
                || batch.getStokTersedia() <= 0) {
            throw new InvalidBatchPersediaanStateException(
                    "Batch belum kadaluarsa atau tidak memiliki stok tersedia!");
        }
        return batch;
    }

    @Override
    public void keluarkanStokKadaluarsa(String id, KeluarkanPersediaanRequest request) {
        BatchPersediaan batch = findExpiredBatchById(id);
        if (request.getJumlahKeluar() <= 0) {
            throw new InvalidBatchPersediaanStateException(
                    "Jumlah stok yang dikeluarkan harus lebih dari 0!");
        }
        if (request.getJumlahKeluar() > batch.getStokTersedia()) {
            throw new InvalidBatchPersediaanStateException(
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
        refreshStatuses();
    }

    private void refreshStatuses() {
        LocalDate today = LocalDate.now();
        batchPersediaanRepository.findAll().forEach(batch -> updateStatus(batch, today));
    }

    private void updateStatus(BatchPersediaan batch, LocalDate today) {
        batch.setStatusMasaSimpan(
                MasaSimpanUtil.determineStatus(
                        batch.getStokTersedia(), batch.getTanggalKadaluarsa(), today));
    }

    private PersediaanSummaryResponse toSummary(List<BatchPersediaan> batches) {
        BatchPersediaan first = batches.getFirst();
        double totalStok =
                batches.stream()
                        .filter(
                                batch ->
                                        batch.getStatusMasaSimpan() != StatusMasaSimpan.KADALUWARSA)
                        .mapToDouble(BatchPersediaan::getStokTersedia)
                        .sum();
        double stokMinimum = first.getBahanBaku().getStokMinimum();
        return PersediaanSummaryResponse.builder()
                .id(first.getId())
                .dapurId(first.getDapur().getId())
                .namaDapur(first.getDapur().getNama())
                .bahanBakuId(first.getBahanBaku().getId())
                .namaBahan(first.getBahanBaku().getNama())
                .kategori(first.getBahanBaku().getKategori())
                .satuan(first.getBahanBaku().getSatuan())
                .totalStokTersedia(totalStok)
                .stokMinimum(stokMinimum)
                .kondisiStok(totalStok > stokMinimum ? "AMAN" : "STOK_RENDAH")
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
}
