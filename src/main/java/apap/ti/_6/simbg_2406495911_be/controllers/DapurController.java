package apap.ti._6.simbg_2406495911_be.controllers;

import apap.ti._6.simbg_2406495911_be.dto.responses.PagedResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.dapur.DapurResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.sinkronisasi.SinkronisasiResponse;
import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.services.DapurService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/dapur")
public class DapurController {
    private final DapurService dapurService;

    public DapurController(DapurService dapurService) {
        this.dapurService = dapurService;
    }

    @GetMapping(params = "!page")
    @PreAuthorize("hasAnyRole('ADMIN', 'KOORDINATOR_BGN', 'KEPALA_SPPG', 'PETUGAS_SPPG')")
    public ResponseEntity<BaseResponse<DapurResponse>> findAll(
            @RequestParam(required = false) Status status) {
        return ResponseEntity.ok(
                BaseResponse.<DapurResponse>builder()
                        .status(HttpStatus.OK.value())
                        .message("Success")
                        .data(
                                dapurService.findAll(status).stream()
                                        .map(dapur -> dapur.toResponse())
                                        .toList())
                        .build());
    }

    @GetMapping(params = "page")
    @PreAuthorize("hasAnyRole('ADMIN', 'KOORDINATOR_BGN', 'KEPALA_SPPG', 'PETUGAS_SPPG')")
    public PagedResponse<DapurResponse> findPage(
            @RequestParam(required = false) Status status,
            @RequestParam String page) {
        return PagedResponse.load(page, pageable -> dapurService.findPage(status, pageable)
                .map(dapur -> dapur.toResponse()));
    }

    @PostMapping("/sinkron")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BaseResponse<SinkronisasiResponse>> sinkronisasi() {
        return ResponseEntity.ok(
                BaseResponse.<SinkronisasiResponse>builder()
                        .status(HttpStatus.OK.value())
                        .message("Success")
                        .data(List.of(dapurService.sinkronisasi()))
                        .build());
    }
}
