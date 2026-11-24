package apap.ti._6.simbg_2406495911_be.controllers;

import apap.ti._6.simbg_2406495911_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.internal.PesananSelesaiResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.internal.StokLayakResponse;
import apap.ti._6.simbg_2406495911_be.services.BatchPersediaanService;
import apap.ti._6.simbg_2406495911_be.services.pesananpembelian.PesananInternalService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/internal")
public class InternalController {
    private final BatchPersediaanService batchPersediaanService;
    private final PesananInternalService pesananInternalService;

    public InternalController(BatchPersediaanService batchPersediaanService,
            PesananInternalService pesananInternalService) {
        this.batchPersediaanService = batchPersediaanService;
        this.pesananInternalService = pesananInternalService;
    }

    @GetMapping("/persediaan")
    public BaseResponse<StokLayakResponse> stokLayak(
            @RequestParam String dapurId, @RequestParam(required = false) String bahanBakuId) {
        if (dapurId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Parameter dapurId wajib diisi");
        }
        return success(batchPersediaanService.findAll(dapurId, null, null).stream()
                .filter(stok -> bahanBakuId == null || bahanBakuId.equals(stok.getBahanBakuId()))
                .map(StokLayakResponse::from)
                .toList());
    }

    @GetMapping("/pesanan")
    public BaseResponse<PesananSelesaiResponse> daftarPesanan(
            @RequestParam(required = false) String dapurId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate tanggalMulai,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate tanggalSelesai) {
        return success(pesananInternalService.findAll(dapurId, tanggalMulai, tanggalSelesai));
    }

    @GetMapping("/pesanan/{id}")
    public BaseResponse<PesananSelesaiResponse> detailPesanan(@PathVariable String id) {
        return success(List.of(pesananInternalService.findById(id)));
    }

    private <T> BaseResponse<T> success(List<T> data) {
        return BaseResponse.<T>builder().status(HttpStatus.OK.value()).message("Success").data(data).build();
    }
}
