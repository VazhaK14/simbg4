package apap.ti._6.simbg_2406495911_be.controllers;

import apap.ti._6.simbg_2406495911_be.dto.requests.mutasistok.CreatePenyesuaianStokRequest;
import apap.ti._6.simbg_2406495911_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.mutasistok.MutasiStokResponse;
import apap.ti._6.simbg_2406495911_be.services.mutasistok.MutasiStokService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/mutasi")
public class MutasiStokController {
    private MutasiStokService mutasiStokService;

    public MutasiStokController(MutasiStokService mutasiStokService) {
        this.mutasiStokService = mutasiStokService;
    }

    @GetMapping
    public ResponseEntity<BaseResponse<MutasiStokResponse>> findAll() {
        return ResponseEntity.ok(
                BaseResponse.<MutasiStokResponse>builder()
                        .status(HttpStatus.OK.value())
                        .message("Semua Mutasi Stok Ditampilkan")
                        .data(
                                mutasiStokService.findAll().stream()
                                        .map(bahan -> bahan.toResponse())
                                        .toList())
                        .build());
    }

    @PostMapping("/adjustment")
    public ResponseEntity<BaseResponse<MutasiStokResponse>> createPenyesuaianStok(
            @Valid @RequestBody CreatePenyesuaianStokRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        BaseResponse.<MutasiStokResponse>builder()
                                .status(HttpStatus.CREATED.value())
                                .message("Mutasi Stok Penyesuaian Dibuat!")
                                .data(
                                        List.of(
                                                mutasiStokService
                                                        .createPenyesuaianStok(request)
                                                        .toResponse()))
                                .build());
    }
}
