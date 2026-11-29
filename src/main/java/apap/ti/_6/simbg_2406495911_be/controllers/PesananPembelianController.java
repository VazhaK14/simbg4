package apap.ti._6.simbg_2406495911_be.controllers;

import apap.ti._6.simbg_2406495911_be.dto.responses.PagedResponse;
import apap.ti._6.simbg_2406495911_be.dto.requests.pesananpembelian.CreatePesananRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.pesananpembelian.UpdatePesananRequest;
import apap.ti._6.simbg_2406495911_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.pesananpembelian.PesananDetailResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.pesananpembelian.PesananPembelianResponse;
import apap.ti._6.simbg_2406495911_be.enums.pesananpembelian.StatusPesanan;
import apap.ti._6.simbg_2406495911_be.exceptions.pesananpembelian.InvalidPesananFilterException;
import apap.ti._6.simbg_2406495911_be.services.pesananpembelian.PesananPembelianService;

import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/pesanan")
public class PesananPembelianController {
    private static final String READ_ACCESS =
            "hasAnyRole('ADMIN', 'KOORDINATOR_BGN', 'KEPALA_SPPG', 'PETUGAS_SPPG')";
    public static final String WRITE_ACCESS = "hasAnyRole('ADMIN', 'KEPALA_SPPG', 'PETUGAS_SPPG')";
    private static final String FINALIZE_ACCESS = "hasAnyRole('ADMIN', 'KEPALA_SPPG')";

    private final PesananPembelianService pesananPembelianService;

    public PesananPembelianController(PesananPembelianService pesananPembelianService) {
        this.pesananPembelianService = pesananPembelianService;
    }

    @GetMapping(params = "!page")
    @PreAuthorize(READ_ACCESS)
    public ResponseEntity<BaseResponse<PesananPembelianResponse>> findAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) StatusPesanan status,
            @RequestParam(required = false) String dapurId,
            @RequestParam(required = false) String pemasokId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate tanggalMulai,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate tanggalSelesai,
            @RequestParam Map<String, String> query) {
        validateQuery(query);
        return ResponseEntity.ok(
                BaseResponse.<PesananPembelianResponse>builder()
                        .status(HttpStatus.OK.value())
                        .message("Success")
                        .data(
                                pesananPembelianService
                                        .findAll(
                                                search,
                                                status,
                                                dapurId,
                                                pemasokId,
                                                tanggalMulai,
                                                tanggalSelesai)
                                        .stream()
                                        .map(pesanan -> pesanan.toResponse())
                                        .toList())
                        .build());
    }

    @GetMapping(params = "page")
    @PreAuthorize(READ_ACCESS)
    public PagedResponse<PesananPembelianResponse> findPage(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) StatusPesanan status,
            @RequestParam(required = false) String dapurId,
            @RequestParam(required = false) String pemasokId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate tanggalMulai,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate tanggalSelesai,
            @RequestParam Map<String, String> query,
            @RequestParam String page) {
        validateQuery(query);
        return PagedResponse.load(page, pageable -> pesananPembelianService
                .findPage(search, status, dapurId, pemasokId, tanggalMulai, tanggalSelesai, pageable)
                .map(pesanan -> pesanan.toResponse()));
    }

    @GetMapping("/{id}")
    @PreAuthorize(READ_ACCESS)
    public ResponseEntity<BaseResponse<PesananDetailResponse>> getDetailPesanan(
            @PathVariable String id) {
        return ResponseEntity.ok(
                BaseResponse.<PesananDetailResponse>builder()
                        .status(HttpStatus.OK.value())
                        .message("Detail Pesanan Ditampilkan")
                        .data(List.of(pesananPembelianService.getDetailPesanan(id)))
                        .build());
    }

    @GetMapping("/pemasok/{id}")
    @PreAuthorize(READ_ACCESS)
    public ResponseEntity<BaseResponse<PesananPembelianResponse>> findAllByPemasokId(
            @PathVariable String id) {
        return ResponseEntity.ok(
                BaseResponse.<PesananPembelianResponse>builder()
                        .status(HttpStatus.OK.value())
                        .message("Semua Pesanan Pemasok Ditampilkan")
                        .data(
                                pesananPembelianService.findAllByPemasokId(id).stream()
                                        .map(pesanan -> pesanan.toResponse())
                                        .toList())
                        .build());
    }

    @PostMapping("/create")
    @PreAuthorize(WRITE_ACCESS)
    public ResponseEntity<BaseResponse<PesananPembelianResponse>> createPesanan(
            @Valid @RequestBody CreatePesananRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        BaseResponse.<PesananPembelianResponse>builder()
                                .status(HttpStatus.CREATED.value())
                                .message("Pesanan Berhasil Dibuat")
                                .data(
                                        List.of(
                                                pesananPembelianService
                                                        .createPesanan(request)
                                                        .toResponse()))
                                .build());
    }

    @PutMapping("/{id}/close")
    @PreAuthorize(FINALIZE_ACCESS)
    public ResponseEntity<BaseResponse<Void>> closePesanan(@PathVariable String id) {
        pesananPembelianService.closePesanan(id);
        return ResponseEntity.ok(
                BaseResponse.<Void>builder()
                        .status(HttpStatus.OK.value())
                        .message("Pesanan Berhasil Ditutup!")
                        .build());
    }

    @PutMapping("/{id}/update")
    @PreAuthorize(WRITE_ACCESS)
    public ResponseEntity<BaseResponse<Void>> updatePesanan(
            @Valid @RequestBody UpdatePesananRequest request, @PathVariable String id) {
        pesananPembelianService.updatePesanan(request, id);
        return ResponseEntity.ok(
                BaseResponse.<Void>builder()
                        .status(HttpStatus.OK.value())
                        .message("Pesanan Berhasil Diupdate!")
                        .build());
    }

    @DeleteMapping("/{id}/cancel")
    @PreAuthorize(FINALIZE_ACCESS)
    public ResponseEntity<BaseResponse<Void>> deletePesanan(@PathVariable String id) {
        pesananPembelianService.deletePesanan(id);
        return ResponseEntity.ok(
                BaseResponse.<Void>builder()
                        .status(HttpStatus.OK.value())
                        .message("Pesanan Berhasil Dibatalkan!")
                        .build());
    }

    private void validateQuery(Map<String, String> query) {
        for (String filter : List.of("status", "tanggalMulai", "tanggalSelesai")) {
            String value = query.get(filter);
            if (value != null && value.isBlank()) {
                throw new InvalidPesananFilterException("Filter " + filter + " tidak boleh kosong");
            }
        }
    }
}
