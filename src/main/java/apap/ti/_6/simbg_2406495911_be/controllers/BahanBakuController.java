package apap.ti._6.simbg_2406495911_be.controllers;

import apap.ti._6.simbg_2406495911_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.bahanbaku.BahanBakuResponse;
import apap.ti._6.simbg_2406495911_be.services.BahanBakuService;
import apap.ti._6.simbg_2406495911_be.enums.Status;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/bahan")
public class BahanBakuController {
    private BahanBakuService bahanBakuService;

    public BahanBakuController(BahanBakuService bahanBakuService) {
        this.bahanBakuService = bahanBakuService;
    }

    @GetMapping
    public ResponseEntity<BaseResponse<BahanBakuResponse>> findAll(
            @RequestParam(required = false) Status status) {
        return ResponseEntity.ok(
                BaseResponse.<BahanBakuResponse>builder()
                        .status(HttpStatus.OK.value())
                        .message("Semua Bahan Baku Ditampilkan")
                        .data(
                                bahanBakuService.findAll(status).stream()
                                        .map(bahan -> bahan.toResponse())
                                        .toList())
                        .build());
    }
}
