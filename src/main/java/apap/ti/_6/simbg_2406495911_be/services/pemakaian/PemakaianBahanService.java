package apap.ti._6.simbg_2406495911_be.services.pemakaian;

import apap.ti._6.simbg_2406495911_be.dto.requests.pemakaian.CreatePemakaianBahanRequest;
import apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian.MenuSiklusTersediaResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian.PemakaianBahanResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian.PemakaianBahanSummaryResponse;
import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface PemakaianBahanService {
    List<PemakaianBahanSummaryResponse> findAll(
            StatusPemakaian status, LocalDate tanggalMulai, LocalDate tanggalSelesai);

    List<MenuSiklusTersediaResponse> findMenuSiklusTersedia(LocalDate tanggal, String dapurId);

    PemakaianBahanResponse create(CreatePemakaianBahanRequest request, String dapurId);

    Page<PemakaianBahanSummaryResponse> findPage(StatusPemakaian status, LocalDate tanggalMulai, LocalDate tanggalSelesai, Pageable pageable);
}
