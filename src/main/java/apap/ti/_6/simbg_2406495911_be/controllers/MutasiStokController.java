package apap.ti._6.simbg_2406495911_be.controllers;

import apap.ti._6.simbg_2406495911_be.dto.responses.PagedResponse;
import apap.ti._6.simbg_2406495911_be.dto.requests.mutasistok.CreatePenyesuaianStokRequest;
import apap.ti._6.simbg_2406495911_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.mutasistok.MutasiStokResponse;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Alasan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Jenis;
import apap.ti._6.simbg_2406495911_be.exceptions.mutasistok.InvalidMutasiStokRequestException;
import apap.ti._6.simbg_2406495911_be.mapper.mutasistok.MutasiStokResponseMapper;
import apap.ti._6.simbg_2406495911_be.services.mutasistok.MutasiStokService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.data.domain.PageImpl;

import java.util.List;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/mutasi")
public class MutasiStokController {
    public static final String WRITE_ACCESS = "hasAnyRole('ADMIN', 'PETUGAS_SPPG')";

    private final MutasiStokService mutasiStokService;

    private final MutasiStokResponseMapper responseMapper;

    public MutasiStokController(MutasiStokService mutasiStokService, MutasiStokResponseMapper responseMapper) {
        this.mutasiStokService = mutasiStokService;
        this.responseMapper = responseMapper;
    }

    @GetMapping(params = "!page")
    @PreAuthorize("hasAnyRole('ADMIN', 'KOORDINATOR_BGN', 'KEPALA_SPPG', 'PETUGAS_SPPG')")
    public ResponseEntity<BaseResponse<MutasiStokResponse>> findAll(
            @RequestParam(required = false) String dapurId,
            @RequestParam(required = false) String bahanBakuId,
            @RequestParam(required = false) Jenis jenis,
            @RequestParam(required = false) String alasan) {
        Alasan alasanFilter = parseAlasan(alasan);
        return ResponseEntity.ok(
                BaseResponse.<MutasiStokResponse>builder()
                        .status(HttpStatus.OK.value())
                        .message("Success")
                        .data(
                                responseMapper.toResponses(
                                        mutasiStokService.findAll(dapurId, bahanBakuId, jenis, alasanFilter)))
                        .build());
    }

    @GetMapping(params = "page")
    @PreAuthorize("hasAnyRole('ADMIN', 'KOORDINATOR_BGN', 'KEPALA_SPPG', 'PETUGAS_SPPG')")
    public PagedResponse<MutasiStokResponse> findPage(
            @RequestParam(required = false) String dapurId,
            @RequestParam(required = false) String bahanBakuId,
            @RequestParam(required = false) Jenis jenis,
            @RequestParam(required = false) String alasan,
            @RequestParam String page) {
        Alasan alasanFilter = parseAlasan(alasan);
        return PagedResponse.load(page, pageable -> {
            var result = mutasiStokService.findPage(dapurId, bahanBakuId, jenis, alasanFilter, pageable);
            return new PageImpl<>(responseMapper.toResponses(result.getContent()), pageable, result.getTotalElements());
        });
    }

    @PostMapping("/adjustment")
    @PreAuthorize(WRITE_ACCESS)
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

    private Alasan parseAlasan(String alasan) {
        try {
            return alasan == null ? null : Alasan.fromApiValue(alasan);
        } catch (IllegalArgumentException exception) {
            throw new InvalidMutasiStokRequestException("Filter alasan mutasi tidak valid");
        }
    }
}
