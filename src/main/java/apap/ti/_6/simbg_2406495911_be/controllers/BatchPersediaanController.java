package apap.ti._6.simbg_2406495911_be.controllers;

import apap.ti._6.simbg_2406495911_be.dto.responses.PagedResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan.PersediaanFilterOptionsResponse;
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
import org.springframework.security.access.prepost.PreAuthorize;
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
    private static final String STOCK_READ_ACCESS =
            "hasAnyRole('ADMIN', 'KOORDINATOR_BGN', 'KEPALA_SPPG', 'PETUGAS_SPPG', 'AHLI_GIZI')";
    private static final String MASA_SIMPAN_ACCESS =
            "hasAnyRole('ADMIN', 'KOORDINATOR_BGN', 'KEPALA_SPPG', 'PETUGAS_SPPG')";
    public static final String WRITE_ACCESS = "hasAnyRole('ADMIN', 'PETUGAS_SPPG')";

    private final BatchPersediaanService batchPersediaanService;

    public BatchPersediaanController(BatchPersediaanService batchPersediaanService) {
        this.batchPersediaanService = batchPersediaanService;
    }

    @GetMapping(params = "!page")
    @PreAuthorize(STOCK_READ_ACCESS)
    public ResponseEntity<BaseResponse<PersediaanSummaryResponse>> findAll(
            @RequestParam(required = false) String dapurId,
            @RequestParam(required = false) String kategori,
            @RequestParam(required = false) String kondisi) {
        return ResponseEntity.ok(
                BaseResponse.<PersediaanSummaryResponse>builder()
                        .status(HttpStatus.OK.value())
                        .message("Success")
                        .data(batchPersediaanService.findAll(dapurId, kategori, kondisi))
                        .build());
    }

    @GetMapping(params = "page")
    @PreAuthorize(STOCK_READ_ACCESS)
    public PagedResponse<PersediaanSummaryResponse> findPage(
            @RequestParam(required = false) String dapurId,
            @RequestParam(required = false) String kategori,
            @RequestParam(required = false) String kondisi,
            @RequestParam String page) {
        return PagedResponse.load(page, pageable -> batchPersediaanService.findPage(dapurId, kategori, kondisi, pageable));
    }

    @GetMapping("/filter-options")
    @PreAuthorize(STOCK_READ_ACCESS)
    public BaseResponse<PersediaanFilterOptionsResponse> findFilterOptions() {
        return BaseResponse.<PersediaanFilterOptionsResponse>builder()
                .status(HttpStatus.OK.value()).message("Success")
                .data(List.of(batchPersediaanService.findFilterOptions())).build();
    }

    @GetMapping("/{dapurId}/{bahanId}")
    @PreAuthorize(STOCK_READ_ACCESS)
    public ResponseEntity<BaseResponse<PersediaanDetailResponse>> findByDapurIdAndBahanId(
            @PathVariable String dapurId, @PathVariable String bahanId) {
        return ResponseEntity.ok(
                BaseResponse.<PersediaanDetailResponse>builder()
                        .status(HttpStatus.OK.value())
                        .message("Detail Persediaan Ditampilkan")
                        .data(List.of(batchPersediaanService.findDetail(dapurId, bahanId)))
                        .build());
    }

    @GetMapping(path = "/masa-simpan", params = "!page")
    @PreAuthorize(MASA_SIMPAN_ACCESS)
    public ResponseEntity<BaseResponse<MasaSimpanResponse>> findAllPersediaanByMasaSimpan() {
        return ResponseEntity.ok(
                BaseResponse.<MasaSimpanResponse>builder()
                        .status(HttpStatus.OK.value())
                        .message("Success")
                        .data(batchPersediaanService.findAllPersediaanByMasaSimpan())
                        .build());
    }

    @GetMapping(path = "/masa-simpan", params = "page")
    @PreAuthorize(MASA_SIMPAN_ACCESS)
    public PagedResponse<MasaSimpanResponse> findMasaSimpanPage(
            @RequestParam String page) {
        return PagedResponse.load(page, batchPersediaanService::findMasaSimpanPage);
    }

    @PutMapping("/batch/{id}/expired")
    @PreAuthorize(WRITE_ACCESS)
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
    @PreAuthorize(STOCK_READ_ACCESS)
    public ResponseEntity<BaseResponse<BatchPersediaanResponse>> findExpiredBatchById(
            @PathVariable String id) {
        return ResponseEntity.ok(
                BaseResponse.<BatchPersediaanResponse>builder()
                        .status(HttpStatus.OK.value())
                        .message("Stok Kadaluarsa Berhasil Ditampilkan!")
                        .data(List.of(batchPersediaanService.findExpiredBatchById(id)))
                        .build());
    }
}
