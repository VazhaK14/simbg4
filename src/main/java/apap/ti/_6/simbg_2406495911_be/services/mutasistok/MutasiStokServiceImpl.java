package apap.ti._6.simbg_2406495911_be.services.mutasistok;

import apap.ti._6.simbg_2406495911_be.dto.requests.mutasistok.CreatePenyesuaianStokRequest;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Alasan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Jenis;
import apap.ti._6.simbg_2406495911_be.exceptions.batchpersediaan.BatchPersediaanNotFoundException;
import apap.ti._6.simbg_2406495911_be.exceptions.mutasistok.InvalidMutasiStokRequestException;
import apap.ti._6.simbg_2406495911_be.exceptions.mutasistok.InvalidMutasiStokStateException;
import apap.ti._6.simbg_2406495911_be.exceptions.mutasistok.MutasiStokNotFoundException;
import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;
import apap.ti._6.simbg_2406495911_be.models.MutasiStok;
import apap.ti._6.simbg_2406495911_be.repositories.BatchPersediaanRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DetailPemakaianBahanRepository;
import apap.ti._6.simbg_2406495911_be.repositories.MutasiStokRepository;
import apap.ti._6.simbg_2406495911_be.security.DapurScope;
import apap.ti._6.simbg_2406495911_be.utils.MasaSimpanUtil;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class MutasiStokServiceImpl implements MutasiStokService {
    private final MutasiStokRepository mutasiStokRepository;
    private final BatchPersediaanRepository batchPersediaanRepository;
    private final DetailPemakaianBahanRepository detailPemakaianBahanRepository;
    private final MutasiPersediaanFactory mutasiPersediaanFactory;

    public MutasiStokServiceImpl(
            MutasiStokRepository mutasiStokRepository,
            BatchPersediaanRepository batchPersediaanRepository,
            DetailPemakaianBahanRepository detailPemakaianBahanRepository,
            MutasiPersediaanFactory mutasiPersediaanFactory) {
        this.mutasiStokRepository = mutasiStokRepository;
        this.batchPersediaanRepository = batchPersediaanRepository;
        this.detailPemakaianBahanRepository = detailPemakaianBahanRepository;
        this.mutasiPersediaanFactory = mutasiPersediaanFactory;
    }

    public List<MutasiStok> findAll(String dapurId, String bahanBakuId, Jenis jenis, Alasan alasan) {
        DapurScope scope = DapurScope.current();
        if (dapurId != null && !scope.allows(dapurId)) {
            return List.of();
        }
        String effectiveDapurId = dapurId == null ? scope.dapurId() : dapurId;
        List<MutasiStok> mutasi = effectiveDapurId == null
                ? mutasiStokRepository.findAll()
                : mutasiStokRepository.findAllByBatchPersediaan_DapurId(effectiveDapurId);
        return mutasi.stream()
                .filter(entry -> bahanBakuId == null
                        || bahanBakuId.equals(entry.getBatchPersediaan().getBahanBaku().getId()))
                .filter(entry -> jenis == null || jenis == entry.getJenis())
                .filter(entry -> alasan == null || alasan == entry.getAlasan())
                .sorted(Comparator.comparing(MutasiStok::getTanggalMutasi).reversed()
                        .thenComparing(MutasiStok::getId, Comparator.reverseOrder()))
                .toList();
    }

    public MutasiStok findById(String id) {
        MutasiStok mutasi = mutasiStokRepository
                .findById(id)
                .orElseThrow(() -> new MutasiStokNotFoundException(id));
        DapurScope.current().requireAccess(mutasi.getBatchPersediaan().getDapur().getId());
        return mutasi;
    }

    public MutasiStok createPenyesuaianStok(CreatePenyesuaianStokRequest request) {
        DapurScope.current().requireAccess(request.getDapurId());
        BatchPersediaan batch;
        try {
            batch = findBatchForUpdate(request.getBatchId());
        } catch (BatchPersediaanNotFoundException exception) {
            throw new InvalidMutasiStokRequestException(exception.getMessage());
        }
        if (!batch.getDapur().getId().equals(request.getDapurId())
                || !batch.getBahanBaku().getId().equals(request.getBahanId())) {
            throw new InvalidMutasiStokRequestException(
                    "Batch yang dipilih harus berasal dari dapur dan bahan yang sesuai!");
        }
        if (request.getKeterangan() == null || request.getKeterangan().isBlank()) {
            throw new InvalidMutasiStokRequestException(
                    "Keterangan wajib diisi untuk penyesuaian stok!");
        }
        return createMutasi(
                batch,
                request.getJenisPenyesuaian(),
                request.getJumlah(),
                Alasan.PENYESUAIAN,
                null,
                request.getKeterangan().trim());
    }

    public MutasiStok createMutasiStok(
            String batchId,
            Jenis jenis,
            double jumlah,
            Alasan alasan,
            String referensiId,
            String keterangan) {
        return createMutasi(
                findBatchForUpdate(batchId), jenis, jumlah, alasan, referensiId, keterangan);
    }

    private MutasiStok createMutasi(
            BatchPersediaan batch,
            Jenis jenis,
            double jumlah,
            Alasan alasan,
            String referensiId,
            String keterangan) {
        if (jenis == null || alasan == null) {
            throw new InvalidMutasiStokRequestException("Jenis dan alasan mutasi wajib diisi!");
        }
        if (!Double.isFinite(jumlah) || jumlah <= 0) {
            throw new InvalidMutasiStokRequestException("Jumlah mutasi harus berupa angka terbatas lebih dari 0!");
        }
        if (jenis == Jenis.KELUAR && jumlah > batch.getStokTersedia()) {
            throw new InvalidMutasiStokStateException(
                    "Jumlah tidak boleh melebihi stok tersedia pada batch persediaan!");
        }
        if (alasan == Alasan.PEMAKAIAN) {
            validateReferensiPemakaian(batch, referensiId);
        }

        double stokSebelum = batch.getStokTersedia();
        MutasiPersediaan mutasiPersediaan = mutasiPersediaanFactory.get(jenis);
        double stokSesudah = mutasiPersediaan.hitungStokSesudah(batch, jumlah);
        if (!Double.isFinite(stokSesudah)) {
            throw new InvalidMutasiStokRequestException("Total stok melebihi batas penyimpanan!");
        }
        String dilakukanOleh = "SISTEM";
        String namaPelaku = "SISTEM";
        if (SecurityContextHolder.getContext().getAuthentication() instanceof
                JwtAuthenticationToken authentication) {
            dilakukanOleh = authentication.getToken().getSubject();
            namaPelaku = authentication.getToken().getClaimAsString("nama");
        }
        MutasiStok mutasi =
                MutasiStok.builder()
                        .batchPersediaan(batch)
                        .tanggalMutasi(LocalDateTime.now())
                        .jenis(jenis)
                        .jumlah(jumlah)
                        .alasan(alasan)
                        .stokSebelum(stokSebelum)
                        .stokSesudah(stokSesudah)
                        .referensiId(referensiId)
                        .keterangan(keterangan)
                        .dilakukanOleh(dilakukanOleh)
                        .namaPelaku(namaPelaku)
                        .build();

        batch.setStokTersedia(stokSesudah);
        batch.setStatusMasaSimpan(
                MasaSimpanUtil.determineStatus(
                        stokSesudah, batch.getTanggalKadaluarsa(), LocalDate.now()));
        return mutasiStokRepository.insert(mutasi);
    }

    private void validateReferensiPemakaian(BatchPersediaan batch, String referensiId) {
        if (referensiId == null || referensiId.isBlank()
                || !detailPemakaianBahanRepository.existsByIdAndPemakaianBahanDapurIdAndBahanBakuId(
                        referensiId, batch.getDapur().getId(), batch.getBahanBaku().getId())) {
            throw new InvalidMutasiStokRequestException(
                    "Referensi pemakaian harus berupa ID detail pemakaian untuk dapur dan bahan batch yang sama!");
        }
    }

    private BatchPersediaan findBatchForUpdate(String id) {
        BatchPersediaan batch = batchPersediaanRepository
                .findByIdForUpdate(id)
                .orElseThrow(() -> new BatchPersediaanNotFoundException(id));
        DapurScope.current().requireAccess(batch.getDapur().getId());
        return batch;
    }

    @Override
    public Page<MutasiStok> findPage(
            String dapurId, String bahanBakuId, Jenis jenis, Alasan alasan, Pageable pageable) {
        DapurScope scope = DapurScope.current();
        if (dapurId != null && !scope.allows(dapurId)) {
            return Page.empty(pageable);
        }
        String effectiveDapurId = dapurId == null ? scope.dapurId() : dapurId;
        return mutasiStokRepository.findPage(effectiveDapurId, bahanBakuId, jenis, alasan, pageable);
    }
}
