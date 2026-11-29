package apap.ti._6.simbg_2406495911_be.controllers;

import apap.ti._6.simbg_2406495911_be.dto.responses.PagedResponse;
import apap.ti._6.simbg_2406495911_be.dto.requests.bahanbaku.UpdateStokMinimumRequest;
import apap.ti._6.simbg_2406495911_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.bahanbaku.BahanBakuResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.sinkronisasi.SinkronisasiResponse;
import apap.ti._6.simbg_2406495911_be.services.BahanBakuService;
import apap.ti._6.simbg_2406495911_be.enums.Status;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/bahan")
public class BahanBakuController {
    public static final String STOK_MINIMUM_ACCESS = "hasAnyRole('ADMIN', 'KEPALA_SPPG')";

    private final BahanBakuService bahanBakuService;

    public BahanBakuController(BahanBakuService bahanBakuService) {
        this.bahanBakuService = bahanBakuService;
    }

    @GetMapping(params = "!page")
    @PreAuthorize("hasAnyRole('ADMIN', 'KOORDINATOR_BGN', 'KEPALA_SPPG', 'PETUGAS_SPPG')")
    public ResponseEntity<BaseResponse<BahanBakuResponse>> findAll(
            @RequestParam(required = false) String kategori, @RequestParam(required = false) String status) {
        return ResponseEntity.ok(
                BaseResponse.<BahanBakuResponse>builder()
                        .status(HttpStatus.OK.value())
                        .message("Success")
                        .data(
                                bahanBakuService.findAll(kategori, parseStatus(status)).stream()
                                        .map(bahan -> bahan.toResponse())
                                        .toList())
                        .build());
    }

    @GetMapping(params = "page")
    @PreAuthorize("hasAnyRole('ADMIN', 'KOORDINATOR_BGN', 'KEPALA_SPPG', 'PETUGAS_SPPG')")
    public PagedResponse<BahanBakuResponse> findPage(
            @RequestParam(required = false) String kategori, @RequestParam(required = false) String status,
            @RequestParam String page) {
        return PagedResponse.load(page, pageable -> bahanBakuService.findPage(kategori, parseStatus(status), pageable)
                .map(bahan -> bahan.toResponse()));
    }

    @GetMapping("/kategori")
    @PreAuthorize("hasAnyRole('ADMIN', 'KOORDINATOR_BGN', 'KEPALA_SPPG', 'PETUGAS_SPPG')")
    public BaseResponse<String> findCategories() {
        return BaseResponse.<String>builder()
                .status(HttpStatus.OK.value()).message("Success")
                .data(bahanBakuService.findCategories()).build();
    }

    @PostMapping("/sinkron")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BaseResponse<SinkronisasiResponse>> sinkronisasi() {
        return ResponseEntity.ok(BaseResponse.<SinkronisasiResponse>builder()
                .status(HttpStatus.OK.value())
                .message("Success")
                .data(List.of(bahanBakuService.sinkronisasi(true)))
                .build());
    }

    @PutMapping("/{id}/stok-minimum")
    @PreAuthorize(STOK_MINIMUM_ACCESS)
    public ResponseEntity<BaseResponse<BahanBakuResponse>> updateStokMinimum(
            @PathVariable String id, @Valid @RequestBody UpdateStokMinimumRequest request) {
        double stokMinimum = request.getStokMinimum().doubleValue();
        if (!Double.isFinite(stokMinimum)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "stokMinimum melebihi batas penyimpanan");
        }
        return ResponseEntity.ok(BaseResponse.<BahanBakuResponse>builder()
                .status(HttpStatus.OK.value())
                .message("Success")
                .data(List.of(bahanBakuService.updateStokMinimum(id, stokMinimum).toResponse()))
                .build());
    }

    private Status parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        return switch (status.trim()) {
            case "AKTIF" -> Status.AKTIF;
            case "NONAKTIF", "TIDAK_AKTIF" -> Status.TIDAK_AKTIF;
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status bahan tidak valid");
        };
    }
}
