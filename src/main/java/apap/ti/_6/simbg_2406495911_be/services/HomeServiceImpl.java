package apap.ti._6.simbg_2406495911_be.services;

import apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan.MasaSimpanResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.home.HomeSummaryResponse;
import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.enums.batchpersediaan.StatusMasaSimpan;
import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;
import apap.ti._6.simbg_2406495911_be.enums.pesananpembelian.StatusPesanan;
import apap.ti._6.simbg_2406495911_be.repositories.PemasokRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PemakaianBahanRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PenerimaanBarangRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PesananPembelianRepository;
import apap.ti._6.simbg_2406495911_be.security.DapurScope;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class HomeServiceImpl implements HomeService {
    private static final List<StatusPesanan> STATUS_BERJALAN =
            List.of(StatusPesanan.DIPESAN, StatusPesanan.SEBAGIAN_DITERIMA);

    private final PemasokRepository pemasokRepository;
    private final PesananPembelianRepository pesananPembelianRepository;
    private final PenerimaanBarangRepository penerimaanBarangRepository;
    private final BatchPersediaanService batchPersediaanService;
    private final PemakaianBahanRepository pemakaianBahanRepository;

    public HomeServiceImpl(
            PemasokRepository pemasokRepository,
            PesananPembelianRepository pesananPembelianRepository,
            PenerimaanBarangRepository penerimaanBarangRepository,
            BatchPersediaanService batchPersediaanService,
            PemakaianBahanRepository pemakaianBahanRepository) {
        this.pemasokRepository = pemasokRepository;
        this.pesananPembelianRepository = pesananPembelianRepository;
        this.penerimaanBarangRepository = penerimaanBarangRepository;
        this.batchPersediaanService = batchPersediaanService;
        this.pemakaianBahanRepository = pemakaianBahanRepository;
    }

    @Override
    public HomeSummaryResponse getSummary() {
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();
        String dapurId = DapurScope.current().dapurId();
        long jumlahPesananBerjalan = dapurId == null
                ? pesananPembelianRepository.countByStatusIn(STATUS_BERJALAN)
                : pesananPembelianRepository.countByDapurIdAndStatusIn(dapurId, STATUS_BERJALAN);
        long jumlahPemakaianDraft = dapurId == null
                ? pemakaianBahanRepository.countByStatus(StatusPemakaian.DRAFT)
                : pemakaianBahanRepository.countByDapurIdAndStatus(dapurId, StatusPemakaian.DRAFT);

        List<MasaSimpanResponse> masaSimpan = batchPersediaanService.findAllPersediaanByMasaSimpan();
        long jumlahBatchMendekatiKedaluwarsa = masaSimpan.stream()
                .filter(batch -> batch.getStatusMasaSimpan() == StatusMasaSimpan.MENDEKATI_KADALUWARSA)
                .count();
        long jumlahBatchKedaluwarsa = masaSimpan.stream()
                .filter(batch -> batch.getStatusMasaSimpan() == StatusMasaSimpan.KADALUWARSA)
                .filter(batch -> batch.getStokTersedia() > 0)
                .count();

        return HomeSummaryResponse.builder()
                .jumlahPemasokAktif(pemasokRepository.countByStatus(Status.AKTIF))
                .jumlahPesananBerjalan(jumlahPesananBerjalan)
                .jumlahPenerimaanHariIni(penerimaanBarangRepository.countByTanggalTerima(start, end, dapurId))
                .jumlahBatchMendekatiKedaluwarsa(jumlahBatchMendekatiKedaluwarsa)
                .jumlahBatchKedaluwarsa(jumlahBatchKedaluwarsa)
                .jumlahPemakaianDraft(jumlahPemakaianDraft)
                .build();
    }
}
