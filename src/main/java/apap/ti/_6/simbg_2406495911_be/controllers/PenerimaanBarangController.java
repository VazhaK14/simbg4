package apap.ti._6.simbg_2406495911_be.controllers;

import apap.ti._6.simbg_2406495911_be.dto.requests.penerimaanbarang.CatatPenerimaanRequest;
import apap.ti._6.simbg_2406495911_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.penerimaanbarang.PenerimaanBarangResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.penerimaanbarang.PenerimaanDetailResponse;
import apap.ti._6.simbg_2406495911_be.services.PenerimaanBarangService;

import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/penerimaan")
public class PenerimaanBarangController {
    private PenerimaanBarangService penerimaanBarangService;

    public PenerimaanBarangController(PenerimaanBarangService penerimaanBarangService) {
        this.penerimaanBarangService = penerimaanBarangService;
    }

    @GetMapping
    public ResponseEntity<BaseResponse<PenerimaanBarangResponse>> findAll(
            @RequestParam(required = false) String pemasokId,
            @RequestParam(required = false) String dapurId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate tanggalMulai,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate tanggalSelesai) {
        return ResponseEntity.ok(
                BaseResponse.<PenerimaanBarangResponse>builder()
                        .status(HttpStatus.OK.value())
                        .message("Semua Penerimaan Ditampilkan")
                        .data(
                                penerimaanBarangService.findAll(
                                        pemasokId, dapurId, tanggalMulai, tanggalSelesai))
                        .build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<PenerimaanDetailResponse>> findById(
            @PathVariable String id) {
        return ResponseEntity.ok(
                BaseResponse.<PenerimaanDetailResponse>builder()
                        .status(HttpStatus.OK.value())
                        .message("Detail Penerimaan Ditampilkan")
                        .data(List.of(penerimaanBarangService.getDetail(id)))
                        .build());
    }

    @GetMapping("/pesanan/{id}")
    public ResponseEntity<BaseResponse<PenerimaanBarangResponse>> findAllByPesananId(
            @PathVariable String id) {
        return ResponseEntity.ok(
                BaseResponse.<PenerimaanBarangResponse>builder()
                        .status(HttpStatus.OK.value())
                        .message("Riwayat Penerimaan Barang Ditampilkan")
                        .data(penerimaanBarangService.findAllByPesananId(id))
                        .build());
    }

    @PostMapping("/create")
    public ResponseEntity<BaseResponse<PenerimaanBarangResponse>> catatPenerimaan(
            @Valid @RequestBody CatatPenerimaanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        BaseResponse.<PenerimaanBarangResponse>builder()
                                .status(HttpStatus.CREATED.value())
                                .message("Penerimaan berhasil dicatat!")
                                .data(
                                        List.of(
                                                penerimaanBarangService
                                                        .catatPenerimaan(request)))
                                .build());
    }
}
