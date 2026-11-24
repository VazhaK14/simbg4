package apap.ti._6.simbg_2406495911_be.services.pesananpembelian;

import apap.ti._6.simbg_2406495911_be.dto.responses.internal.PesananSelesaiResponse;
import apap.ti._6.simbg_2406495911_be.enums.pesananpembelian.StatusPesanan;
import apap.ti._6.simbg_2406495911_be.exceptions.pesananpembelian.InvalidPesananFilterException;
import apap.ti._6.simbg_2406495911_be.exceptions.pesananpembelian.PesananPembelianNotFoundException;
import apap.ti._6.simbg_2406495911_be.models.DetailPesananPembelian;
import apap.ti._6.simbg_2406495911_be.models.PesananPembelian;
import apap.ti._6.simbg_2406495911_be.repositories.DetailPenerimaanBarangRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DetailPesananPembelianRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PesananPembelianRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class PesananInternalServiceImpl implements PesananInternalService {
    private static final List<StatusPesanan> STATUS_FINAL =
            List.of(StatusPesanan.SELESAI, StatusPesanan.DITUTUP);

    private final PesananPembelianRepository pesananRepository;
    private final DetailPesananPembelianRepository detailPesananRepository;
    private final DetailPenerimaanBarangRepository detailPenerimaanRepository;

    public PesananInternalServiceImpl(
            PesananPembelianRepository pesananRepository,
            DetailPesananPembelianRepository detailPesananRepository,
            DetailPenerimaanBarangRepository detailPenerimaanRepository) {
        this.pesananRepository = pesananRepository;
        this.detailPesananRepository = detailPesananRepository;
        this.detailPenerimaanRepository = detailPenerimaanRepository;
    }

    @Override
    public List<PesananSelesaiResponse> findAll(
            String dapurId, LocalDate tanggalMulai, LocalDate tanggalSelesai) {
        if (dapurId != null && dapurId.isBlank()) {
            throw new InvalidPesananFilterException("Dapur ID tidak boleh kosong");
        }
        if (tanggalMulai != null
                && tanggalSelesai != null
                && tanggalMulai.isAfter(tanggalSelesai)) {
            throw new InvalidPesananFilterException(
                    "Tanggal mulai tidak boleh melebihi tanggal selesai");
        }
        return pesananRepository
                .findAllByStatusInOrderByTanggalPesanDescIdDesc(STATUS_FINAL)
                .stream()
                .filter(pesanan -> dapurId == null || dapurId.equals(pesanan.getDapur().getId()))
                .filter(
                        pesanan ->
                                tanggalMulai == null
                                        || !pesanan.getTanggalPesan().isBefore(tanggalMulai))
                .filter(
                        pesanan ->
                                tanggalSelesai == null
                                        || !pesanan.getTanggalPesan().isAfter(tanggalSelesai))
                .map(this::toResponse)
                .toList();
    }

    @Override
    public PesananSelesaiResponse findById(String id) {
        return pesananRepository
                .findById(id)
                .filter(pesanan -> STATUS_FINAL.contains(pesanan.getStatus()))
                .map(this::toResponse)
                .orElseThrow(() -> new PesananPembelianNotFoundException(id));
    }

    private PesananSelesaiResponse toResponse(PesananPembelian pesanan) {
        Map<String, BigDecimal> jumlahPerDetail = new HashMap<>();
        detailPenerimaanRepository
                .findAllByDetailPesananPesananId(pesanan.getId())
                .forEach(
                        detail ->
                                jumlahPerDetail.merge(
                                        detail.getDetailPesanan().getId(),
                                        BigDecimal.valueOf(detail.getJumlahDiterima()),
                                        BigDecimal::add));

        List<PesananSelesaiResponse.Detail> detailResponse = new ArrayList<>();
        long totalNilaiDiterima = 0;
        for (DetailPesananPembelian detail :
                detailPesananRepository.findAllByPesananId(pesanan.getId())) {
            BigDecimal jumlahDiterima =
                    jumlahPerDetail.getOrDefault(detail.getId(), BigDecimal.ZERO);
            long nilaiDiterima =
                    jumlahDiterima
                            .multiply(BigDecimal.valueOf(detail.getHargaSatuan()))
                            .setScale(0, RoundingMode.HALF_UP)
                            .longValueExact();
            totalNilaiDiterima = Math.addExact(totalNilaiDiterima, nilaiDiterima);
            detailResponse.add(
                    PesananSelesaiResponse.Detail.builder()
                            .id(detail.getId())
                            .bahanBakuId(detail.getBahanBaku().getId())
                            .namaBahan(detail.getBahanBaku().getNama())
                            .jumlahDiterima(jumlahDiterima.doubleValue())
                            .hargaSatuan(detail.getHargaSatuan())
                            .nilaiDiterima(nilaiDiterima)
                            .build());
        }
        return PesananSelesaiResponse.builder()
                .id(pesanan.getId())
                .dapurId(pesanan.getDapur().getId())
                .pemasok(pesanan.getPemasok().toResponse())
                .tanggalPesanan(pesanan.getTanggalPesan())
                .status(pesanan.getStatus())
                .detail(detailResponse)
                .totalNilaiDiterima(totalNilaiDiterima)
                .build();
    }
}
