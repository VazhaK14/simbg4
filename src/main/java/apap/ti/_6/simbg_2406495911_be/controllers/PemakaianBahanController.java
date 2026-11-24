package apap.ti._6.simbg_2406495911_be.controllers;

import apap.ti._6.simbg_2406495911_be.dto.requests.pemakaian.CreatePemakaianBahanRequest;
import apap.ti._6.simbg_2406495911_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian.MenuSiklusTersediaResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian.PemakaianBahanResponse;
import apap.ti._6.simbg_2406495911_be.services.PemakaianBahanService;

import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/pemakaian")
public class PemakaianBahanController {
    public static final String PENCATATAN_ACCESS = "hasAnyRole('ADMIN', 'PETUGAS_SPPG')";

    private final PemakaianBahanService pemakaianBahanService;

    public PemakaianBahanController(PemakaianBahanService pemakaianBahanService) {
        this.pemakaianBahanService = pemakaianBahanService;
    }

    @GetMapping("/menu-tersedia")
    @PreAuthorize(PENCATATAN_ACCESS)
    public BaseResponse<MenuSiklusTersediaResponse> findMenuTersedia(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tanggal,
            @RequestParam(required = false) String dapurId) {
        return BaseResponse.<MenuSiklusTersediaResponse>builder()
                .status(HttpStatus.OK.value())
                .message("Success")
                .data(pemakaianBahanService.findMenuSiklusTersedia(tanggal, dapurId))
                .build();
    }

    @PostMapping("/create")
    @PreAuthorize(PENCATATAN_ACCESS)
    @ResponseStatus(HttpStatus.CREATED)
    public BaseResponse<PemakaianBahanResponse> create(
            @RequestParam(required = false) String dapurId,
            @Valid @RequestBody CreatePemakaianBahanRequest request) {
        return BaseResponse.<PemakaianBahanResponse>builder()
                .status(HttpStatus.CREATED.value())
                .message("Pemakaian Bahan Berhasil Dibuat")
                .data(List.of(pemakaianBahanService.create(request, dapurId)))
                .build();
    }
}
