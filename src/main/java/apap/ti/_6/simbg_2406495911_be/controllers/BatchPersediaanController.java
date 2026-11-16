package apap.ti._6.simbg_2406495911_be.controllers;

import apap.ti._6.simbg_2406495911_be.dto.requests.batchpersediaan.KeluarkanPersediaanRequest;
import apap.ti._6.simbg_2406495911_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan.BatchPersediaanResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan.MasaSimpanResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan.PersediaanDetailResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan.PersediaanSummaryResponse;
import apap.ti._6.simbg_2406495911_be.services.BatchPersediaanService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/persediaan")
public class BatchPersediaanController {
    private BatchPersediaanService batchPersediaanService;

    public BatchPersediaanController(BatchPersediaanService batchPersediaanService) {
        this.batchPersediaanService = batchPersediaanService;
    }

    @GetMapping
    public ResponseEntity<BaseResponse<PersediaanSummaryResponse>> findAll(
            @RequestParam(required = false) String dapurId,
            @RequestParam(required = false) String kategori,
            @RequestParam(required = false) String kondisi) {
        return ResponseEntity.ok(
                BaseResponse.<PersediaanSummaryResponse>builder()
                        .status(HttpStatus.OK.value())
                        .message("Semua Persediaan Ditampilkan")
                        .data(batchPersediaanService.findAll(dapurId, kategori, kondisi))
                        .build());
    }

    @GetMapping("/{dapurId}/{bahanId}")
    public ResponseEntity<BaseResponse<PersediaanDetailResponse>> findByDapurIdAndBahanId(
            @PathVariable String dapurId, @PathVariable String bahanId) {
        return ResponseEntity.ok(
                BaseResponse.<PersediaanDetailResponse>builder()
                        .status(HttpStatus.OK.value())
                        .message("Detail Persediaan Ditampilkan")
                        .data(List.of(batchPersediaanService.findDetail(dapurId, bahanId)))
                        .build());
    }

    @GetMapping("/masa-simpan")
    public ResponseEntity<BaseResponse<MasaSimpanResponse>> findAllPersediaanByMasaSimpan() {
        return ResponseEntity.ok(
                BaseResponse.<MasaSimpanResponse>builder()
                        .status(HttpStatus.OK.value())
                        .message("Semua Persediaan Berdasarkan Masa Simpan Ditampilkan")
                        .data(batchPersediaanService.findAllPersediaanByMasaSimpan())
                        .build());
    }

    @PutMapping("/batch/{id}/expired")
    public ResponseEntity<BaseResponse<Void>> keluarkanStokKadaluarsa(
            @PathVariable String id, @Valid @RequestBody KeluarkanPersediaanRequest request) {
        batchPersediaanService.keluarkanStokKadaluarsa(id, request);
        return ResponseEntity.ok(
                BaseResponse.<Void>builder()
                        .status(HttpStatus.OK.value())
                        .message("Stok Kadaluarsa Berhasil Dikeluarkan!")
                        .build());
    }

    @GetMapping("/batch/{id}/expired")
    public ResponseEntity<BaseResponse<BatchPersediaanResponse>> findExpiredBatchById(
            @PathVariable String id) {
        return ResponseEntity.ok(
                BaseResponse.<BatchPersediaanResponse>builder()
                        .status(HttpStatus.OK.value())
                        .message("Stok Kadaluarsa Berhasil Ditampilkan!")
                        .data(
                                List.of(
                                        batchPersediaanService
                                                .findExpiredBatchById(id)
                                                .toResponse()))
                        .build());
    }
}
