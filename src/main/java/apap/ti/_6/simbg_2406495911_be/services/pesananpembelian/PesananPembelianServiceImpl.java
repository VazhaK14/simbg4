package apap.ti._6.simbg_2406495911_be.services.pesananpembelian;

import apap.ti._6.simbg_2406495911_be.dto.requests.pesananpembelian.CreateDetailPesananRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.pesananpembelian.CreatePesananRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.pesananpembelian.UpdatePesananRequest;
import apap.ti._6.simbg_2406495911_be.dto.responses.penerimaanbarang.PenerimaanBarangResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.pesananpembelian.DetailPesananPembelianResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.pesananpembelian.PesananDetailResponse;
import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.enums.TipeModel;
import apap.ti._6.simbg_2406495911_be.enums.pesananpembelian.StatusPesanan;
import apap.ti._6.simbg_2406495911_be.exceptions.ResourceAccessDeniedException;
import apap.ti._6.simbg_2406495911_be.exceptions.bahanbaku.BahanBakuNotFoundException;
import apap.ti._6.simbg_2406495911_be.exceptions.dapur.DapurNotFoundException;
import apap.ti._6.simbg_2406495911_be.exceptions.pemasok.PemasokNotFoundException;
import apap.ti._6.simbg_2406495911_be.exceptions.pesananpembelian.InvalidPesananFilterException;
import apap.ti._6.simbg_2406495911_be.exceptions.pesananpembelian.InvalidPesananRequestException;
import apap.ti._6.simbg_2406495911_be.exceptions.pesananpembelian.InvalidPesananStateException;
import apap.ti._6.simbg_2406495911_be.exceptions.pesananpembelian.PesananPembelianNotFoundException;
import apap.ti._6.simbg_2406495911_be.models.BahanBaku;
import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.models.DetailPesananPembelian;
import apap.ti._6.simbg_2406495911_be.models.Pemasok;
import apap.ti._6.simbg_2406495911_be.models.PenerimaanBarang;
import apap.ti._6.simbg_2406495911_be.models.PesananPembelian;
import apap.ti._6.simbg_2406495911_be.repositories.DetailPenerimaanBarangRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DetailPesananPembelianRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PenerimaanBarangRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PesananPembelianRepository;
import apap.ti._6.simbg_2406495911_be.security.DapurScope;
import apap.ti._6.simbg_2406495911_be.security.UserRole;
import apap.ti._6.simbg_2406495911_be.services.BahanBakuService;
import apap.ti._6.simbg_2406495911_be.services.DapurService;
import apap.ti._6.simbg_2406495911_be.services.PemasokService;
import apap.ti._6.simbg_2406495911_be.utils.IdFactory;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional
public class PesananPembelianServiceImpl implements PesananPembelianService {
    private final PesananPembelianRepository pesananPembelianRepository;
    private final DetailPesananPembelianRepository detailPesananPembelianRepository;
    private final DetailPenerimaanBarangRepository detailPenerimaanBarangRepository;
    private final PenerimaanBarangRepository penerimaanBarangRepository;
    private final PemasokService pemasokService;
    private final BahanBakuService bahanBakuService;
    private final DapurService dapurService;

    public PesananPembelianServiceImpl(
            PesananPembelianRepository pesananPembelianRepository,
            DetailPesananPembelianRepository detailPesananPembelianRepository,
            PemasokService pemasokService,
            DetailPenerimaanBarangRepository detailPenerimaanBarangRepository,
            BahanBakuService bahanBakuService,
            DapurService dapurService,
            PenerimaanBarangRepository penerimaanBarangRepository) {
        this.pesananPembelianRepository = pesananPembelianRepository;
        this.detailPesananPembelianRepository = detailPesananPembelianRepository;
        this.pemasokService = pemasokService;
        this.detailPenerimaanBarangRepository = detailPenerimaanBarangRepository;
        this.bahanBakuService = bahanBakuService;
        this.dapurService = dapurService;
        this.penerimaanBarangRepository = penerimaanBarangRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PesananPembelian> findAll(
            String search,
            StatusPesanan status,
            String dapurId,
            String pemasokId,
            LocalDate tanggalMulai,
            LocalDate tanggalSelesai) {

        validateFilter(dapurId, pemasokId, tanggalMulai, tanggalSelesai);
        DapurScope scope = DapurScope.current();
        if (dapurId != null && !scope.allows(dapurId)) {
            return List.of();
        }
        String effectiveDapurId = dapurId == null ? scope.dapurId() : dapurId;
        List<PesananPembelian> daftarPesanan =
                effectiveDapurId == null
                        ? pesananPembelianRepository.findAll()
                        : pesananPembelianRepository.findAllByDapurId(effectiveDapurId);
        String normalizedSearch = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        return daftarPesanan.stream()
                .filter(pesanan -> status == null || pesanan.getStatus() == status)
                .filter(
                        pesanan ->
                                pemasokId == null || pesanan.getPemasok().getId().equals(pemasokId))
                .filter(
                        pesanan ->
                                tanggalMulai == null
                                        || !pesanan.getTanggalPesan().isBefore(tanggalMulai))
                .filter(
                        pesanan ->
                                tanggalSelesai == null
                                        || !pesanan.getTanggalPesan().isAfter(tanggalSelesai))
                .filter(
                        pesanan ->
                                normalizedSearch.isBlank()
                                        || pesanan.getId()
                                                .toLowerCase(Locale.ROOT)
                                                .contains(normalizedSearch)
                                        || pesanan.getPemasok()
                                                .getNama()
                                                .toLowerCase(Locale.ROOT)
                                                .contains(normalizedSearch))
                .sorted(
                        Comparator.comparing(PesananPembelian::getTanggalPesan)
                                .reversed()
                                .thenComparing(PesananPembelian::getId, Comparator.reverseOrder()))
                .toList();
    }

    private void validateFilter(
            String dapurId, String pemasokId, LocalDate tanggalMulai, LocalDate tanggalSelesai) {

        if (tanggalMulai != null
                && tanggalSelesai != null
                && tanggalMulai.isAfter(tanggalSelesai)) {
            throw new InvalidPesananFilterException(
                    "Tanggal mulai tidak boleh melebihi tanggal selesai");
        }

        if (dapurId != null && dapurId.isBlank()) {
            throw new InvalidPesananFilterException("Dapur ID tidak boleh kosong");
        }

        if (pemasokId != null && pemasokId.isBlank()) {
            throw new InvalidPesananFilterException("Pemasok ID tidak boleh kosong");
        }

        try {
            if (dapurId != null) {
                dapurService.findById(dapurId);
            }
            if (pemasokId != null) {
                pemasokService.findById(pemasokId);
            }
        } catch (DapurNotFoundException | PemasokNotFoundException exception) {
            throw new InvalidPesananFilterException(exception.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<PesananPembelian> findAllByPemasokId(String pemasokId) {
        pemasokService.findById(pemasokId);
        String dapurId = DapurScope.current().dapurId();
        List<PesananPembelian> pesanan =
                dapurId == null
                        ? pesananPembelianRepository.findAllByPemasokId(pemasokId)
                        : pesananPembelianRepository.findAllByPemasokIdAndDapurId(
                                pemasokId, dapurId);
        return pesanan.stream()
                .sorted(Comparator.comparing(PesananPembelian::getTanggalPesan).reversed())
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PesananPembelian findById(String id) {
        PesananPembelian pesanan =
                pesananPembelianRepository
                        .findById(id)
                        .orElseThrow(() -> new PesananPembelianNotFoundException(id));
        DapurScope.current().requireAccess(pesanan.getDapur().getId());
        return pesanan;
    }

    @Override
    @Transactional(readOnly = true)
    public PesananDetailResponse getDetailPesanan(String id) {
        PesananPembelian pesanan = findById(id);
        List<DetailPesananPembelianResponse> detailResponses =
                detailPesananPembelianRepository.findAllByPesananId(id).stream()
                        .map(this::toDetailResponse)
                        .toList();
        List<PenerimaanBarangResponse> penerimaanResponses =
                penerimaanBarangRepository.findAllByPesananId(id).stream()
                        .sorted(Comparator.comparing(PenerimaanBarang::getTanggalTerima).reversed())
                        .map(this::toPenerimaanResponse)
                        .toList();

        return PesananDetailResponse.builder()
                .pesanan(pesanan.toResponse())
                .detailPesanan(detailResponses)
                .penerimaan(penerimaanResponses)
                .build();
    }

    @Override
    public void closePesanan(String id) {
        PesananPembelian pesanan = findForUpdate(id);
        if (pesanan.getStatus() != StatusPesanan.SEBAGIAN_DITERIMA) {
            throw new InvalidPesananStateException("Status pesanan bukan sebagian diterima!");
        }

        List<DetailPesananPembelian> details =
                detailPesananPembelianRepository.findAllByPesananId(id);
        boolean hasReceived = false;
        boolean hasRemaining = false;
        for (DetailPesananPembelian detail : details) {
            BigDecimal jumlahDiterima =
                    detailPenerimaanBarangRepository.sumJumlahDiterima(detail.getId());
            hasReceived |= jumlahDiterima.signum() > 0;
            hasRemaining |=
                    jumlahDiterima.compareTo(BigDecimal.valueOf(detail.getJumlahDipesan())) < 0;
        }
        if (!hasReceived || !hasRemaining) {
            throw new InvalidPesananStateException(
                    "Pesanan harus memiliki barang diterima dan masih memiliki sisa " + "pesanan!");
        }

        pesanan.setStatus(StatusPesanan.DITUTUP);
    }

    @Override
    public PesananPembelian createPesanan(CreatePesananRequest request) {
        DapurScope scope = DapurScope.current();
        if (scope.role() != null && scope.role() != UserRole.ADMIN && scope.dapurId() == null) {
            throw new ResourceAccessDeniedException();
        }
        String dapurId = scope.dapurId() == null ? request.getDapurId() : scope.dapurId();
        if (dapurId == null || dapurId.isBlank()) {
            throw new InvalidPesananRequestException("Dapur tidak boleh kosong");
        }
        validateEstimasiTiba(request.getTanggalPesanan(), request.getEstimasiTiba());

        List<CreateDetailPesananRequest> details = request.getCreateDetailPesananRequest();
        Dapur dapur;
        try {
            dapur = dapurService.findById(dapurId);
        } catch (DapurNotFoundException exception) {
            throw new InvalidPesananRequestException(exception.getMessage());
        }
        requireActiveDapur(dapur);
        Pemasok pemasok = validateDetailsAndPemasok(details, request.getPemasokId());
        long totalPesanan = calculateTotal(details);
        String lastId =
                pesananPembelianRepository
                        .findTopByOrderByIdDesc()
                        .map(PesananPembelian::getId)
                        .orElse(null);
        PesananPembelian pesanan =
                PesananPembelian.builder()
                        .id(IdFactory.generateNextId(TipeModel.PESANAN_PEMBELIAN, lastId))
                        .dapur(dapur)
                        .pemasok(pemasok)
                        .tanggalPesan(request.getTanggalPesanan())
                        .estimasiTiba(request.getEstimasiTiba())
                        .totalPesanan(totalPesanan)
                        .status(StatusPesanan.DIPESAN)
                        .catatan(request.getCatatan())
                        .build();
        pesanan = pesananPembelianRepository.save(pesanan);
        saveDetails(pesanan, details);
        return pesanan;
    }

    @Override
    public void updatePesanan(UpdatePesananRequest request, String id) {
        PesananPembelian pesanan = findForUpdate(id);
        if (pesanan.getStatus() != StatusPesanan.DIPESAN
                || penerimaanBarangRepository.existsByPesananId(id)) {
            throw new InvalidPesananStateException(
                    "Pesanan hanya dapat diubah sebelum memiliki penerimaan barang!");
        }
        if (request.getId() != null && !id.equals(request.getId())) {
            throw new InvalidPesananRequestException(
                    "ID pesanan pada payload harus sesuai dengan URL");
        }
        if (request.getDapurId() != null
                && !pesanan.getDapur().getId().equals(request.getDapurId())) {
            throw new InvalidPesananRequestException("Dapur pesanan tidak dapat diubah");
        }
        requireActiveDapur(pesanan.getDapur());
        validateEstimasiTiba(pesanan.getTanggalPesan(), request.getEstimasiTiba());

        List<CreateDetailPesananRequest> details = request.getCreateDetailPesananRequest();
        Pemasok pemasok = validateDetailsAndPemasok(details, request.getPemasokId());
        long totalPesanan = calculateTotal(details);
        List<DetailPesananPembelian> oldDetails =
                detailPesananPembelianRepository.findAllByPesananId(id);
        detailPesananPembelianRepository.deleteAll(oldDetails);
        detailPesananPembelianRepository.flush();
        saveDetails(pesanan, details);
        pesanan.updatePesanan(pemasok, request.getEstimasiTiba(), request.getCatatan());
        pesanan.setTotalPesanan(totalPesanan);
    }

    @Override
    public void deletePesanan(String id) {
        PesananPembelian pesanan = findForUpdate(id);
        if (pesanan.getStatus() != StatusPesanan.DIPESAN) {
            throw new InvalidPesananStateException(
                    "Hanya pesanan berstatus dipesan yang dapat dibatalkan!");
        }
        if (penerimaanBarangRepository.existsByPesananId(id)) {
            throw new InvalidPesananStateException(
                    "Pesanan yang sudah mendapat penerimaan barang tidak dapat " + "dibatalkan!");
        }
        pesanan.setStatus(StatusPesanan.DIBATALKAN);
    }

    private PesananPembelian findForUpdate(String id) {
        PesananPembelian pesanan =
                pesananPembelianRepository
                        .findByIdForUpdate(id)
                        .orElseThrow(() -> new PesananPembelianNotFoundException(id));
        DapurScope.current().requireAccess(pesanan.getDapur().getId());
        return pesanan;
    }

    private void validateEstimasiTiba(LocalDate tanggalPesanan, LocalDate estimasiTiba) {
        if (estimasiTiba.isBefore(tanggalPesanan)) {
            throw new InvalidPesananRequestException(
                    "Estimasi tanggal tiba tidak boleh lebih awal daripada tanggal " + "pesanan!");
        }
    }

    private void requireActiveDapur(Dapur dapur) {
        if (dapur.getStatus() != Status.AKTIF) {
            throw new InvalidPesananRequestException("Dapur harus berstatus aktif!");
        }
    }

    private Pemasok validateDetailsAndPemasok(
            List<CreateDetailPesananRequest> details, String pemasokId) {
        try {
            validateDetails(details);
            Pemasok pemasok = pemasokService.findByIdForUpdate(pemasokId);
            if (pemasok.getStatus() != Status.AKTIF) {
                throw new InvalidPesananRequestException("Pemasok harus berstatus aktif!");
            }
            return pemasok;
        } catch (BahanBakuNotFoundException | PemasokNotFoundException exception) {
            throw new InvalidPesananRequestException(exception.getMessage());
        }
    }

    private void validateDetails(List<CreateDetailPesananRequest> details) {
        if (details == null || details.isEmpty()) {
            throw new InvalidPesananRequestException(
                    "Minimal terdapat satu DetailPesananPembelian!");
        }
        Set<String> bahanIds = new HashSet<>();
        for (CreateDetailPesananRequest detail : details) {
            if (detail == null
                    || detail.getBahanBakuId() == null
                    || detail.getBahanBakuId().isBlank()) {
                throw new InvalidPesananRequestException("Bahan baku pada detail wajib diisi!");
            }
            if (!bahanIds.add(detail.getBahanBakuId())) {
                throw new InvalidPesananRequestException("Terdapat duplikasi bahan baku!");
            }
            long jumlah = detail.getJumlahDipesan();
            if (jumlah <= 0 || detail.getHargaSatuan() <= 0) {
                throw new InvalidPesananRequestException(
                        "Jumlah dipesan dan harga satuan harus lebih dari 0!");
            }
            double jumlahTersimpan = jumlah;
            if (jumlahTersimpan >= Long.MAX_VALUE || (long) jumlahTersimpan != jumlah) {
                throw new InvalidPesananRequestException(
                        "Jumlah dipesan melebihi ketelitian penyimpanan!");
            }
            BahanBaku bahan = bahanBakuService.findById(detail.getBahanBakuId());
            if (bahan.getStatus() != Status.AKTIF) {
                throw new InvalidPesananRequestException("Semua bahan baku harus berstatus aktif!");
            }
        }
    }

    private void saveDetails(
            PesananPembelian pesanan, List<CreateDetailPesananRequest> detailRequests) {
        String lastId =
                detailPesananPembelianRepository
                        .findTopByOrderByIdDesc()
                        .map(DetailPesananPembelian::getId)
                        .orElse(null);
        for (CreateDetailPesananRequest request : detailRequests) {
            lastId = IdFactory.generateNextId(TipeModel.DETAIL_PESANAN_PEMBELIAN, lastId);
            DetailPesananPembelian detail =
                    DetailPesananPembelian.builder()
                            .id(lastId)
                            .pesanan(pesanan)
                            .bahanBaku(bahanBakuService.findById(request.getBahanBakuId()))
                            .jumlahDipesan(request.getJumlahDipesan())
                            .hargaSatuan(request.getHargaSatuan())
                            .subtotal(calculateSubtotal(request))
                            .build();
            detailPesananPembelianRepository.save(detail);
        }
    }

    private long calculateTotal(List<CreateDetailPesananRequest> details) {
        long total = 0;
        try {
            for (CreateDetailPesananRequest detail : details) {
                total = Math.addExact(total, calculateSubtotal(detail));
            }
        } catch (ArithmeticException exception) {
            throw new InvalidPesananRequestException("Nominal pesanan melebihi batas Long!");
        }
        return total;
    }

    private long calculateSubtotal(CreateDetailPesananRequest detail) {
        return Math.multiplyExact(detail.getJumlahDipesan(), detail.getHargaSatuan());
    }

    private DetailPesananPembelianResponse toDetailResponse(DetailPesananPembelian detail) {
        BigDecimal jumlahDiterima =
                detailPenerimaanBarangRepository.sumJumlahDiterima(detail.getId());
        BigDecimal sisa = BigDecimal.valueOf(detail.getJumlahDipesan()).subtract(jumlahDiterima);
        return DetailPesananPembelianResponse.builder()
                .id(detail.getId())
                .bahanBaku(detail.getBahanBaku().toResponse())
                .jumlahDipesan(detail.getJumlahDipesan())
                .hargaSatuan(detail.getHargaSatuan())
                .subtotal(detail.getSubtotal())
                .jumlahDiterima(jumlahDiterima.doubleValue())
                .sisaJumlah(sisa.max(BigDecimal.ZERO).doubleValue())
                .build();
    }

    private PenerimaanBarangResponse toPenerimaanResponse(PenerimaanBarang penerimaan) {
        long jumlahJenisDiterima =
                detailPenerimaanBarangRepository.countByPenerimaanIdAndJumlahDiterimaGreaterThan(
                        penerimaan.getId(), 0);
        PenerimaanBarangResponse response = penerimaan.toResponse();
        response.setJumlahJenisDiterima(jumlahJenisDiterima);
        return response;
    }

    @Override
    public Page<PesananPembelian> findPage(
            String search, StatusPesanan status, String dapurId, String pemasokId, LocalDate tanggalMulai, LocalDate tanggalSelesai, Pageable pageable) {
        validateFilter(dapurId, pemasokId, tanggalMulai, tanggalSelesai);
        DapurScope scope = DapurScope.current();
        if (dapurId != null && !scope.allows(dapurId)) {
            return Page.empty(pageable);
        }
        String effectiveDapurId = dapurId == null ? scope.dapurId() : dapurId;
        String normalizedSearch = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        return pesananPembelianRepository.findPage(normalizedSearch, status, effectiveDapurId,
                pemasokId, tanggalMulai, tanggalSelesai, pageable);
    }
}
