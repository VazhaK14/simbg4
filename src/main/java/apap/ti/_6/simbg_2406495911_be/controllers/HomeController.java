package apap.ti._6.simbg_2406495911_be.controllers;

import apap.ti._6.simbg_2406495911_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.home.HomeSummaryResponse;
import apap.ti._6.simbg_2406495911_be.services.HomeService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@PreAuthorize("hasAnyRole('ADMIN', 'KOORDINATOR_BGN', 'KEPALA_SPPG', 'PETUGAS_SPPG')")
public class HomeController {
    private final HomeService homeService;

    public HomeController(HomeService homeService) {
        this.homeService = homeService;
    }

    @GetMapping("/beranda")
    public ResponseEntity<BaseResponse<HomeSummaryResponse>> getSummary() {
        return ResponseEntity.ok(
                BaseResponse.<HomeSummaryResponse>builder()
                        .status(HttpStatus.OK.value())
                        .message("Success")
                        .data(List.of(homeService.getSummary()))
                        .build());
    }

    @GetMapping("/")
    public ResponseEntity<BaseResponse<Map<String, Long>>> homeCheck() {
        HomeSummaryResponse summary = homeService.getSummary();
        Map<String, Long> data = Map.of(
                "jumlahPemasokAktif", summary.getJumlahPemasokAktif(),
                "jumlahPesananBerjalan", summary.getJumlahPesananBerjalan(),
                "jumlahPenerimaanHariIni", summary.getJumlahPenerimaanHariIni(),
                "jumlahBatchMendekatiKadaluarsa", summary.getJumlahBatchMendekatiKedaluwarsa(),
                "jumlahBatchKadaluarsa", summary.getJumlahBatchKedaluwarsa());
        return ResponseEntity.ok(
                BaseResponse.<Map<String, Long>>builder()
                        .status(HttpStatus.OK.value())
                        .message("Success")
                        .data(List.of(data))
                        .build());
    }
}
