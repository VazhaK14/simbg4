package apap.ti._6.simbg_2406495911_be.services;

import apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan.MasaSimpanResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.home.HomeSummaryResponse;
import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.enums.batchpersediaan.StatusMasaSimpan;
import apap.ti._6.simbg_2406495911_be.enums.pesananpembelian.StatusPesanan;
import apap.ti._6.simbg_2406495911_be.repositories.PemasokRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PenerimaanBarangRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PesananPembelianRepository;
import apap.ti._6.simbg_2406495911_be.security.DapurScope;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class HomeServiceImpl implements HomeService {
    private final PemasokRepository pemasokRepository;
    private final PesananPembelianRepository pesananPembelianRepository;
    private final PenerimaanBarangRepository penerimaanBarangRepository;
    private final BatchPersediaanService batchPersediaanService;

    public HomeServiceImpl(
            PemasokRepository pemasokRepository,
            PesananPembelianRepository pesananPembelianRepository,
            PenerimaanBarangRepository penerimaanBarangRepository,
            BatchPersediaanService batchPersediaanService) {
        this.pemasokRepository = pemasokRepository;
        this.pesananPembelianRepository = pesananPembelianRepository;
        this.penerimaanBarangRepository = penerimaanBarangRepository;
        this.batchPersediaanService = batchPersediaanService;
    }

    public HomeSummaryResponse getSummary() {
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();
        String dapurId = DapurScope.current().dapurId();
        List<StatusPesanan> statusBerjalan =
                List.of(StatusPesanan.DIPESAN, StatusPesanan.SEBAGIAN_DITERIMA);
        long jumlahPesananBerjalan = dapurId == null
                ? pesananPembelianRepository.countByStatusIn(statusBerjalan)
                : pesananPembelianRepository.countByDapurIdAndStatusIn(dapurId, statusBerjalan);
        long jumlahPenerimaanHariIni = dapurId == null
                ? penerimaanBarangRepository.countByTanggalTerimaBetween(start, end)
                : penerimaanBarangRepository.countByPesanan_DapurIdAndTanggalTerimaBetween(
                        dapurId, start, end);
        List<MasaSimpanResponse> masaSimpan =
                batchPersediaanService.findAllPersediaanByMasaSimpan();
        return HomeSummaryResponse.builder()
                .jumlahPemasokAktif(pemasokRepository.countByStatus(Status.AKTIF))
                .jumlahPesananBerjalan(jumlahPesananBerjalan)
                .jumlahPenerimaanHariIni(jumlahPenerimaanHariIni)
                .jumlahBatchMendekatiKadaluarsa(
                        masaSimpan.stream()
                                .filter(
                                        batch ->
                                                batch.getStatusMasaSimpan()
                                                        == StatusMasaSimpan
                                                                .MENDEKATI_KADALUWARSA)
                                .count())
                .jumlahBatchKadaluarsa(
                        masaSimpan.stream()
                                .filter(
                                        batch ->
                                                batch.getStatusMasaSimpan()
                                                        == StatusMasaSimpan.KADALUWARSA)
                                .count())
                .build();
    }
}
