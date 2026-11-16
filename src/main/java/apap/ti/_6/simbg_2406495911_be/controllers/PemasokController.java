package apap.ti._6.simbg_2406495911_be.controllers;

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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@RestController
@RequestMapping("/pemasok")
public class PemasokController {
    private PemasokService pemasokService;

    public PemasokController(PemasokService pemasokService) {
        this.pemasokService = pemasokService;
    }

    @GetMapping
    public ResponseEntity<BaseResponse<PemasokResponse>> findAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Status status) {
        return ResponseEntity.ok(
                BaseResponse.<PemasokResponse>builder()
                        .status(HttpStatus.OK.value())
                        .message("Semua Pemasok Ditampilkan")
                        .data(
                                this.pemasokService.findAll(search, status).stream()
                                        .map(dapur -> dapur.toResponse())
                                        .toList())
                        .build());
    }

    @GetMapping("/{id}")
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

    @PutMapping("{id}/update")
    public ResponseEntity<BaseResponse<Void>> updatePemasok(
            @Valid @RequestBody UpdatePemasokRequest request, @PathVariable String id) {
        this.pemasokService.updatePemasok(request, id);
        return ResponseEntity.ok(
                BaseResponse.<Void>builder()
                        .status(HttpStatus.OK.value())
                        .message("Pemasok Berhasil Diupdate!")
                        .build());
    }

    @DeleteMapping("{id}/deactivate")
    public ResponseEntity<BaseResponse<Void>> deactivatePemasok(@PathVariable String id) {
        this.pemasokService.deactivatePemasok(id);
        return ResponseEntity.ok(
                BaseResponse.<Void>builder()
                        .status(HttpStatus.OK.value())
                        .message("Pemasok Dinonaktifkan!")
                        .build());
    }
}
