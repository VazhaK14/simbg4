package apap.ti._6.simbg_2406495911_be.controllers;

import apap.ti._6.simbg_2406495911_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian.MenuSiklusTersediaResponse;
import apap.ti._6.simbg_2406495911_be.services.PemakaianBahanService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/pemakaian")
public class PemakaianBahanController {
    public static final String MENU_TERSEDIA_ACCESS = "hasAnyRole('ADMIN', 'PETUGAS_SPPG')";

    private final PemakaianBahanService pemakaianBahanService;

    public PemakaianBahanController(PemakaianBahanService pemakaianBahanService) {
        this.pemakaianBahanService = pemakaianBahanService;
    }

    @GetMapping("/menu-tersedia")
    @PreAuthorize(MENU_TERSEDIA_ACCESS)
    public BaseResponse<MenuSiklusTersediaResponse> findMenuTersedia(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tanggal,
            @RequestParam(required = false) String dapurId) {
        return BaseResponse.<MenuSiklusTersediaResponse>builder()
                .status(HttpStatus.OK.value())
                .message("Success")
                .data(pemakaianBahanService.findMenuSiklusTersedia(tanggal, dapurId))
                .build();
    }
}
