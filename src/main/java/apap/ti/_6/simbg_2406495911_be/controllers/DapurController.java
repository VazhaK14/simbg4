package apap.ti._6.simbg_2406495911_be.controllers;

import apap.ti._6.simbg_2406495911_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.dapur.DapurResponse;
import apap.ti._6.simbg_2406495911_be.services.DapurService;
import apap.ti._6.simbg_2406495911_be.enums.Status;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/dapur")
public class DapurController {
    private DapurService dapurService;

    public DapurController(DapurService dapurService) {
        this.dapurService = dapurService;
    }

    @GetMapping
    public ResponseEntity<BaseResponse<DapurResponse>> findAll(
            @RequestParam(required = false) Status status) {
        return ResponseEntity.ok(
                BaseResponse.<DapurResponse>builder()
                        .status(HttpStatus.OK.value())
                        .message("Semua Dapur Ditampilkan")
                        .data(
                                dapurService.findAll(status).stream()
                                        .map(dapur -> dapur.toResponse())
                                        .toList())
                        .build());
    }
}
