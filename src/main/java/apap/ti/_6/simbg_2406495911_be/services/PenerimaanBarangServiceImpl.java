package apap.ti._6.simbg_2406495911_be.services;

import apap.ti._6.simbg_2406495911_be.dto.requests.penerimaanbarang.CatatDetailPenerimaanRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.penerimaanbarang.CatatPenerimaanRequest;
import apap.ti._6.simbg_2406495911_be.dto.responses.penerimaanbarang.DetailPenerimaanBarangResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.penerimaanbarang.PenerimaanBarangResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.penerimaanbarang.PenerimaanDetailResponse;
import apap.ti._6.simbg_2406495911_be.enums.TipeModel;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Alasan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Jenis;
import apap.ti._6.simbg_2406495911_be.enums.pesananpembelian.StatusPesanan;
import apap.ti._6.simbg_2406495911_be.exceptions.penerimaanbarang.PenerimaanBarangNotFoundException;
import apap.ti._6.simbg_2406495911_be.exceptions.penerimaanbarang.UnprocessablePenerimaanRequestException;
import apap.ti._6.simbg_2406495911_be.exceptions.pesananpembelian.InvalidPesananStateException;
import apap.ti._6.simbg_2406495911_be.exceptions.pesananpembelian.PesananPembelianNotFoundException;
import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;
import apap.ti._6.simbg_2406495911_be.models.DetailPenerimaanBarang;
import apap.ti._6.simbg_2406495911_be.models.DetailPesananPembelian;
import apap.ti._6.simbg_2406495911_be.models.MutasiStok;
import apap.ti._6.simbg_2406495911_be.models.PenerimaanBarang;
import apap.ti._6.simbg_2406495911_be.models.PesananPembelian;
import apap.ti._6.simbg_2406495911_be.repositories.BatchPersediaanRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DetailPenerimaanBarangRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DetailPesananPembelianRepository;
import apap.ti._6.simbg_2406495911_be.repositories.MutasiStokRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PenerimaanBarangRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PesananPembelianRepository;
import apap.ti._6.simbg_2406495911_be.security.DapurScope;
import apap.ti._6.simbg_2406495911_be.utils.IdFactory;
import apap.ti._6.simbg_2406495911_be.utils.MasaSimpanUtil;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class PenerimaanBarangServiceImpl implements PenerimaanBarangService {
    private final PenerimaanBarangRepository penerimaanBarangRepository;
    private final DetailPenerimaanBarangRepository detailPenerimaanBarangRepository;
    private final PesananPembelianRepository pesananPembelianRepository;
    private final DetailPesananPembelianRepository detailPesananPembelianRepository;
    private final BatchPersediaanRepository batchPersediaanRepository;
    private final MutasiStokRepository mutasiStokRepository;

    public PenerimaanBarangServiceImpl(
            PenerimaanBarangRepository penerimaanBarangRepository,
            DetailPenerimaanBarangRepository detailPenerimaanBarangRepository,
            PesananPembelianRepository pesananPembelianRepository,
            DetailPesananPembelianRepository detailPesananPembelianRepository,
            BatchPersediaanRepository batchPersediaanRepository,
            MutasiStokRepository mutasiStokRepository) {
        this.penerimaanBarangRepository = penerimaanBarangRepository;
        this.detailPenerimaanBarangRepository = detailPenerimaanBarangRepository;
        this.pesananPembelianRepository = pesananPembelianRepository;
        this.detailPesananPembelianRepository = detailPesananPembelianRepository;
        this.batchPersediaanRepository = batchPersediaanRepository;
        this.mutasiStokRepository = mutasiStokRepository;
    }

    @Override
    public List<PenerimaanBarangResponse> findAll(
            String pemasokId, String dapurId, LocalDate tanggalMulai, LocalDate tanggalSelesai) {
        DapurScope scope = DapurScope.current();
        if (dapurId != null && !scope.allows(dapurId)) {
            return List.of();
        }
        String effectiveDapurId = dapurId == null ? scope.dapurId() : dapurId;
        List<PenerimaanBarang> daftarPenerimaan = effectiveDapurId == null
                ? penerimaanBarangRepository.findAll()
                : penerimaanBarangRepository.findAllByPesanan_DapurId(effectiveDapurId);
        return daftarPenerimaan.stream()
                .filter(
                        penerimaan ->
                                pemasokId == null
                                        || penerimaan
                                                .getPesanan()
                                                .getPemasok()
                                                .getId()
                                                .equals(pemasokId))
                .filter(
                        penerimaan ->
                                tanggalMulai == null
                                        || !penerimaan
                                                .getTanggalTerima()
                                                .toLocalDate()
                                                .isBefore(tanggalMulai))
                .filter(
                        penerimaan ->
                                tanggalSelesai == null
                                        || !penerimaan
                                                .getTanggalTerima()
                                                .toLocalDate()
                                                .isAfter(tanggalSelesai))
                .sorted(Comparator.comparing(PenerimaanBarang::getTanggalTerima).reversed())
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<PenerimaanBarangResponse> findAllByPesananId(String pesananId) {
        PesananPembelian pesanan = pesananPembelianRepository.findById(pesananId)
                .orElseThrow(() -> new PesananPembelianNotFoundException(pesananId));
        DapurScope.current().requireAccess(pesanan.getDapur().getId());
        return penerimaanBarangRepository.findAllByPesananId(pesananId).stream()
                .sorted(Comparator.comparing(PenerimaanBarang::getTanggalTerima).reversed())
                .map(this::toResponse)
                .toList();
    }

    @Override
    public PenerimaanBarang findById(String id) {
        PenerimaanBarang penerimaan = penerimaanBarangRepository
                .findById(id)
                .orElseThrow(() -> new PenerimaanBarangNotFoundException(id));
        DapurScope.current().requireAccess(penerimaan.getPesanan().getDapur().getId());
        return penerimaan;
    }

    @Override
    public PenerimaanDetailResponse getDetail(String id) {
        PenerimaanBarang penerimaan = findById(id);
        return PenerimaanDetailResponse.builder()
                .penerimaan(toResponse(penerimaan))
                .detailPenerimaan(
                        detailPenerimaanBarangRepository.findAllByPenerimaanId(id).stream()
                                .map(this::toDetailResponse)
                                .toList())
                .build();
    }

    @Override
    @Transactional
    public PenerimaanBarangResponse catatPenerimaan(CatatPenerimaanRequest request) {
        PesananPembelian pesanan =
                pesananPembelianRepository
                        .findByIdForUpdate(request.getPesananId())
                        .orElseThrow(
                                () ->
                                        new PesananPembelianNotFoundException(
                                                request.getPesananId()));
        DapurScope.current().requireAccess(pesanan.getDapur().getId());
        if (pesanan.getStatus() != StatusPesanan.DIPESAN
                && pesanan.getStatus() != StatusPesanan.SEBAGIAN_DITERIMA) {
            throw new InvalidPesananStateException(
                    "Pesanan hanya dapat diproses ketika berstatus dipesan atau "
                            + "sebagian diterima!");
        }
        validateHeader(request, pesanan);
        validateDetails(request, pesanan);

        String penerimaanLastId =
                penerimaanBarangRepository
                        .findTopByOrderByIdDesc()
                        .map(PenerimaanBarang::getId)
                        .orElse(null);
        PenerimaanBarang penerimaan =
                PenerimaanBarang.builder()
                        .id(IdFactory.generateNextId(TipeModel.PENERIMAAN_BARANG, penerimaanLastId))
                        .pesanan(pesanan)
                        .tanggalTerima(request.getTanggalPenerimaan())
                        .nomorDokumen(normalizeNullable(request.getNomorDokumen()))
                        .catatan(normalizeNullable(request.getCatatan()))
                        .build();
        penerimaan = penerimaanBarangRepository.save(penerimaan);

        String detailLastId =
                detailPenerimaanBarangRepository
                        .findTopByOrderByIdDesc()
                        .map(DetailPenerimaanBarang::getId)
                        .orElse(null);
        String batchLastId =
                batchPersediaanRepository
                        .findTopByOrderByIdDesc()
                        .map(BatchPersediaan::getId)
                        .orElse(null);
        String mutasiLastId =
                mutasiStokRepository.findTopByOrderByIdDesc().map(MutasiStok::getId).orElse(null);

        for (CatatDetailPenerimaanRequest detailRequest : request.getDetailPenerimaan()) {
            if (detailRequest.getJumlahDiterima() == 0 && detailRequest.getJumlahDitolak() == 0) {
                continue;
            }
            DetailPesananPembelian detailPesanan =
                    detailPesananPembelianRepository
                            .findById(detailRequest.getDetailPesananId())
                            .orElseThrow(
                                    () ->
                                            new UnprocessablePenerimaanRequestException(
                                                    "Detail pesanan tidak ditemukan!"));
            detailLastId =
                    IdFactory.generateNextId(TipeModel.DETAIL_PENERIMAAN_BARANG, detailLastId);
            DetailPenerimaanBarang detailPenerimaan =
                    DetailPenerimaanBarang.builder()
                            .id(detailLastId)
                            .penerimaan(penerimaan)
                            .detailPesanan(detailPesanan)
                            .jumlahDiterima(detailRequest.getJumlahDiterima())
                            .jumlahDitolak(detailRequest.getJumlahDitolak())
                            .alasanPenolakan(normalizeNullable(detailRequest.getAlasanPenolakan()))
                            .kodeBatch(normalizeNullable(detailRequest.getKodeBatch()))
                            .tanggalKadaluarsa(detailRequest.getTanggalKadaluarsa())
                            .build();
            detailPenerimaan = detailPenerimaanBarangRepository.save(detailPenerimaan);

            if (detailRequest.getJumlahDiterima() > 0) {
                batchLastId = IdFactory.generateNextId(TipeModel.BATCH_PERSEDIAAN, batchLastId);
                BatchPersediaan batch =
                        BatchPersediaan.builder()
                                .id(batchLastId)
                                .dapur(pesanan.getDapur())
                                .bahanBaku(detailPesanan.getBahanBaku())
                                .detailPenerimaanBarang(detailPenerimaan)
                                .kodeBatch(detailRequest.getKodeBatch().trim())
                                .tanggalMasuk(request.getTanggalPenerimaan())
                                .tanggalKadaluarsa(detailRequest.getTanggalKadaluarsa())
                                .stokAwal(detailRequest.getJumlahDiterima())
                                .stokTersedia(detailRequest.getJumlahDiterima())
                                .statusMasaSimpan(
                                        MasaSimpanUtil.determineStatus(
                                                detailRequest.getJumlahDiterima(),
                                                detailRequest.getTanggalKadaluarsa(),
                                                LocalDate.now()))
                                .build();
                batch = batchPersediaanRepository.save(batch);

                mutasiLastId = IdFactory.generateNextId(TipeModel.MUTASI_STOK, mutasiLastId);
                MutasiStok mutasi =
                        MutasiStok.builder()
                                .id(mutasiLastId)
                                .batchPersediaan(batch)
                                .tanggalMutasi(LocalDateTime.now())
                                .jenis(Jenis.MASUK)
                                .jumlah(detailRequest.getJumlahDiterima())
                                .alasan(Alasan.PENERIMAAN)
                                .stokSebelum(0)
                                .stokSesudah(detailRequest.getJumlahDiterima())
                                .referensiId(detailPenerimaan.getId())
                                .keterangan("Penerimaan barang")
                                .build();
                mutasiStokRepository.save(mutasi);
            }
        }

        updateStatusPesanan(pesanan);
        return toResponse(penerimaan);
    }

    private void validateHeader(CatatPenerimaanRequest request, PesananPembelian pesanan) {
        LocalDateTime tanggalPenerimaan = request.getTanggalPenerimaan();
        if (tanggalPenerimaan.toLocalDate().isBefore(pesanan.getTanggalPesan())) {
            throw new UnprocessablePenerimaanRequestException(
                    "Tanggal penerimaan tidak boleh lebih awal daripada tanggal " + "pesanan!");
        }
        if (tanggalPenerimaan.isAfter(LocalDateTime.now())) {
            throw new UnprocessablePenerimaanRequestException(
                    "Tanggal penerimaan tidak boleh berada di masa depan!");
        }
    }

    private void validateDetails(CatatPenerimaanRequest request, PesananPembelian pesanan) {
        if (request.getDetailPenerimaan() == null || request.getDetailPenerimaan().isEmpty()) {
            throw new UnprocessablePenerimaanRequestException(
                    "Minimal terdapat satu detail penerimaan!");
        }
        Set<String> detailIds = new HashSet<>();
        boolean hasQuantity = false;
        for (CatatDetailPenerimaanRequest requestDetail : request.getDetailPenerimaan()) {
            if (!detailIds.add(requestDetail.getDetailPesananId())) {
                throw new UnprocessablePenerimaanRequestException(
                        "Detail pesanan yang sama tidak boleh dicatat lebih dari satu " + "kali!");
            }
            DetailPesananPembelian detail =
                    detailPesananPembelianRepository
                            .findById(requestDetail.getDetailPesananId())
                            .orElseThrow(
                                    () ->
                                            new UnprocessablePenerimaanRequestException(
                                                    "Detail pesanan tidak ditemukan!"));
            if (!detail.getPesanan().getId().equals(pesanan.getId())) {
                throw new UnprocessablePenerimaanRequestException(
                        "Detail penerimaan harus berasal dari pesanan yang sama!");
            }
            if (requestDetail.getJumlahDiterima() < 0 || requestDetail.getJumlahDitolak() < 0) {
                throw new UnprocessablePenerimaanRequestException(
                        "Jumlah diterima dan ditolak tidak boleh negatif!");
            }
            hasQuantity =
                    hasQuantity
                            || requestDetail.getJumlahDiterima() > 0
                            || requestDetail.getJumlahDitolak() > 0;
            double alreadyReceived =
                    detailPenerimaanBarangRepository
                            .findAllByDetailPesananId(detail.getId())
                            .stream()
                            .mapToDouble(DetailPenerimaanBarang::getJumlahDiterima)
                            .sum();
            if (alreadyReceived + requestDetail.getJumlahDiterima() > detail.getJumlahDipesan()) {
                throw new UnprocessablePenerimaanRequestException(
                        "Akumulasi jumlah diterima tidak boleh melebihi jumlah dipesan!");
            }
            if (requestDetail.getJumlahDiterima() > 0) {
                if (requestDetail.getKodeBatch() == null
                        || requestDetail.getKodeBatch().isBlank()) {
                    throw new UnprocessablePenerimaanRequestException(
                            "Kode batch wajib diisi untuk barang yang diterima!");
                }
                if (requestDetail.getTanggalKadaluarsa() == null) {
                    throw new UnprocessablePenerimaanRequestException(
                            "Tanggal kadaluarsa wajib diisi untuk barang yang diterima!");
                }
                if (requestDetail
                        .getTanggalKadaluarsa()
                        .isBefore(request.getTanggalPenerimaan().toLocalDate())) {
                    throw new UnprocessablePenerimaanRequestException(
                            "Tanggal kadaluarsa tidak boleh lebih awal daripada tanggal "
                                    + "penerimaan!");
                }
            }
            if (requestDetail.getJumlahDitolak() > 0
                    && (requestDetail.getAlasanPenolakan() == null
                            || requestDetail.getAlasanPenolakan().isBlank())) {
                throw new UnprocessablePenerimaanRequestException(
                        "Alasan penolakan wajib diisi untuk barang yang ditolak!");
            }
        }
        if (!hasQuantity) {
            throw new UnprocessablePenerimaanRequestException(
                    "Minimal terdapat satu bahan yang diterima atau ditolak!");
        }
    }

    private void updateStatusPesanan(PesananPembelian pesanan) {
        List<DetailPesananPembelian> details =
                detailPesananPembelianRepository.findAllByPesananId(pesanan.getId());
        boolean allCompleted =
                details.stream()
                        .allMatch(detail -> getJumlahDiterima(detail) >= detail.getJumlahDipesan());
        boolean hasReceived = details.stream().anyMatch(detail -> getJumlahDiterima(detail) > 0);
        if (allCompleted) {
            pesanan.setStatus(StatusPesanan.SELESAI);
        } else if (hasReceived) {
            pesanan.setStatus(StatusPesanan.SEBAGIAN_DITERIMA);
        } else {
            pesanan.setStatus(StatusPesanan.DIPESAN);
        }
    }

    private double getJumlahDiterima(DetailPesananPembelian detail) {
        return detailPenerimaanBarangRepository.findAllByDetailPesananId(detail.getId()).stream()
                .mapToDouble(DetailPenerimaanBarang::getJumlahDiterima)
                .sum();
    }

    private PenerimaanBarangResponse toResponse(PenerimaanBarang penerimaan) {
        PenerimaanBarangResponse response = penerimaan.toResponse();
        response.setJumlahJenisDiterima(
                detailPenerimaanBarangRepository.findAllByPenerimaanId(penerimaan.getId()).stream()
                        .filter(detail -> detail.getJumlahDiterima() > 0)
                        .count());
        return response;
    }

    private DetailPenerimaanBarangResponse toDetailResponse(DetailPenerimaanBarang detail) {
        DetailPenerimaanBarangResponse response = detail.toResponse();
        response.setBatchId(
                batchPersediaanRepository
                        .findByDetailPenerimaanBarangId(detail.getId())
                        .map(BatchPersediaan::getId)
                        .orElse(null));
        return response;
    }

    private String normalizeNullable(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
