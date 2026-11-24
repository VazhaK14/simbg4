package apap.ti._6.simbg_2406495911_be.services;

import apap.ti._6.simbg_2406495911_be.dto.requests.pemakaian.CreatePemakaianBahanRequest;
import apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian.MenuSiklusTersediaResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian.PemakaianBahanResponse;

import java.time.LocalDate;
import java.util.List;

public interface PemakaianBahanService {
    List<MenuSiklusTersediaResponse> findMenuSiklusTersedia(LocalDate tanggal, String dapurId);

    PemakaianBahanResponse create(CreatePemakaianBahanRequest request, String dapurId);
}
