package apap.ti._6.simbg_2406495911_be.controllers;

import apap.ti._6.simbg_2406495911_be.dto.responses.PagedResponse;
import apap.ti._6.simbg_2406495911_be.dto.requests.pemasok.CreatePemasokRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.pemasok.UpdatePemasokRequest;
import apap.ti._6.simbg_2406495911_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.pemasok.PemasokResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.pemasok.PemasokDetailResponse;
import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.services.PemasokService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/pemasok")
public class PemasokController {
    public static final String WRITE_ACCESS = "hasAnyRole('ADMIN', 'KEPALA_SPPG')";

    private final PemasokService pemasokService;

    public PemasokController(PemasokService pemasokService) {
        this.pemasokService = pemasokService;
    }

    @GetMapping(params = "!page")
    @PreAuthorize("hasAnyRole('ADMIN', 'KOORDINATOR_BGN', 'KEPALA_SPPG', 'PETUGAS_SPPG')")
    public ResponseEntity<BaseResponse<PemasokResponse>> findAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Status status) {
        List<PemasokResponse> pemasok = pemasokService.findAll(search, status).stream()
                .map(supplier -> supplier.toResponse())
                .toList();
        return ResponseEntity.ok(
                BaseResponse.<PemasokResponse>builder()
                        .status(HttpStatus.OK.value())
                        .message(pemasok.isEmpty() ? "Success" : "Semua Pemasok Ditampilkan")
                        .data(pemasok)
                        .build());
    }

    @GetMapping(params = "page")
    @PreAuthorize("hasAnyRole('ADMIN', 'KOORDINATOR_BGN', 'KEPALA_SPPG', 'PETUGAS_SPPG')")
    public PagedResponse<PemasokResponse> findPage(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Status status,
            @RequestParam String page) {
        return PagedResponse.load(page, pageable -> pemasokService.findPage(search, status, pageable)
                .map(pemasok -> pemasok.toResponse()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'KOORDINATOR_BGN', 'KEPALA_SPPG', 'PETUGAS_SPPG')")
    public ResponseEntity<BaseResponse<PemasokDetailResponse>> findById(
            @PathVariable String id) {
        return ResponseEntity.ok(
                BaseResponse.<PemasokDetailResponse>builder()
                        .status(HttpStatus.OK.value())
                        .message("Semua Pemasok Ditampilkan")
                        .data(List.of(this.pemasokService.getDetail(id)))
                        .build());
    }

    @PostMapping("/create")
    @PreAuthorize(WRITE_ACCESS)
    public ResponseEntity<BaseResponse<PemasokResponse>> addPemasok(
            @Valid @RequestBody CreatePemasokRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        BaseResponse.<PemasokResponse>builder()
                                .status(HttpStatus.CREATED.value())
                                .message("Pemasok Berhasil Dibuat!")
                                .data(List.of(this.pemasokService.addPemasok(request).toResponse()))
                                .build());
    }

    @PutMapping("/{id}/update")
    @PreAuthorize(WRITE_ACCESS)
    public ResponseEntity<BaseResponse<Void>> updatePemasok(
            @Valid @RequestBody UpdatePemasokRequest request, @PathVariable String id) {
        if (request.getId() != null && !id.equals(request.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID pemasok pada payload harus sesuai dengan URL");
        }
        this.pemasokService.updatePemasok(request, id);
        return ResponseEntity.ok(
                BaseResponse.<Void>builder()
                        .status(HttpStatus.OK.value())
                        .message("Pemasok Berhasil Diupdate!")
                        .build());
    }

    @DeleteMapping("/{id}/deactivate")
    @PreAuthorize(WRITE_ACCESS)
    public ResponseEntity<BaseResponse<Void>> deactivatePemasok(@PathVariable String id) {
        this.pemasokService.deactivatePemasok(id);
        return ResponseEntity.ok(
                BaseResponse.<Void>builder()
                        .status(HttpStatus.OK.value())
                        .message("Pemasok Dinonaktifkan!")
                        .build());
    }
}
