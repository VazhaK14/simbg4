package apap.ti._6.simbg_2406495911_be.controllers;

import apap.ti._6.simbg_2406495911_be.dto.responses.PagedResponse;
import apap.ti._6.simbg_2406495911_be.dto.requests.pemakaian.BatalkanPemakaianBahanRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.pemakaian.CreatePemakaianBahanRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.pemakaian.KonfirmasiPemakaianBahanRequest;
import apap.ti._6.simbg_2406495911_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian.MenuSiklusTersediaResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian.PemakaianBahanResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian.PemakaianBahanSummaryResponse;
import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;
import apap.ti._6.simbg_2406495911_be.exceptions.pemakaian.InvalidPemakaianRequestException;
import apap.ti._6.simbg_2406495911_be.services.pemakaian.PemakaianBahanLifecycleService;
import apap.ti._6.simbg_2406495911_be.services.pemakaian.PemakaianBahanService;

import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/pemakaian")
public class PemakaianBahanController {
    public static final String PENCATATAN_ACCESS = "hasAnyRole('ADMIN', 'PETUGAS_SPPG')";
    private static final String READ_ACCESS =
            "hasAnyRole('ADMIN', 'KOORDINATOR_BGN', 'KEPALA_SPPG', 'PETUGAS_SPPG', 'AHLI_GIZI')";
    private static final Pattern DATE_FORMAT = Pattern.compile("[0-9]{4}-[0-9]{2}-[0-9]{2}");

    private final PemakaianBahanService pemakaianBahanService;
    private final PemakaianBahanLifecycleService lifecycleService;

    public PemakaianBahanController(
            PemakaianBahanService pemakaianBahanService,
            PemakaianBahanLifecycleService lifecycleService) {
        this.pemakaianBahanService = pemakaianBahanService;
        this.lifecycleService = lifecycleService;
    }

    @GetMapping(params = "!page")
    @PreAuthorize(READ_ACCESS)
    public BaseResponse<PemakaianBahanSummaryResponse> findAll(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String tanggalMulai,
            @RequestParam(required = false) String tanggalSelesai) {
        List<PemakaianBahanSummaryResponse> daftar = pemakaianBahanService.findAll(
                parseStatus(status), parseDate(tanggalMulai, "tanggalMulai"),
                parseDate(tanggalSelesai, "tanggalSelesai"));
        return BaseResponse.<PemakaianBahanSummaryResponse>builder()
                .status(HttpStatus.OK.value())
                .message("Success")
                .data(daftar)
                .build();
    }

    @GetMapping(params = "page")
    @PreAuthorize(READ_ACCESS)
    public PagedResponse<PemakaianBahanSummaryResponse> findPage(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String tanggalMulai,
            @RequestParam(required = false) String tanggalSelesai,
            @RequestParam String page) {
        return PagedResponse.load(page, pageable -> pemakaianBahanService.findPage(
                parseStatus(status), parseDate(tanggalMulai, "tanggalMulai"),
                parseDate(tanggalSelesai, "tanggalSelesai"), pageable));
    }

    @GetMapping("/menu-tersedia")
    @PreAuthorize(PENCATATAN_ACCESS)
    public BaseResponse<MenuSiklusTersediaResponse> findMenuTersedia(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tanggal,
            @RequestParam(required = false) String dapurId) {
        return BaseResponse.<MenuSiklusTersediaResponse>builder()
                .status(HttpStatus.OK.value())
                .message("Success")
                .data(pemakaianBahanService.findMenuSiklusTersedia(tanggal, dapurId))
                .build();
    }

    @PostMapping("/create")
    @PreAuthorize(PENCATATAN_ACCESS)
    @ResponseStatus(HttpStatus.CREATED)
    public BaseResponse<PemakaianBahanResponse> create(
            @RequestParam(required = false) String dapurId,
            @Valid @RequestBody CreatePemakaianBahanRequest request) {
        return BaseResponse.<PemakaianBahanResponse>builder()
                .status(HttpStatus.CREATED.value())
                .message("Pemakaian Bahan Berhasil Dibuat")
                .data(List.of(pemakaianBahanService.create(request, dapurId)))
                .build();
    }

    @GetMapping("/{id}")
    @PreAuthorize(READ_ACCESS)
    public BaseResponse<PemakaianBahanResponse> findDetail(@PathVariable String id) {
        return success(lifecycleService.findDetail(id));
    }

    @PutMapping("/{id}/konfirmasi")
    @PreAuthorize(PENCATATAN_ACCESS)
    public BaseResponse<PemakaianBahanResponse> konfirmasi(
            @PathVariable String id,
            @Valid @RequestBody(required = false) KonfirmasiPemakaianBahanRequest request,
            @AuthenticationPrincipal Jwt actor) {
        return success(lifecycleService.konfirmasi(id, request, actor));
    }

    @PutMapping("/batalkan")
    @PreAuthorize(PENCATATAN_ACCESS)
    public BaseResponse<PemakaianBahanResponse> batalkan(
            @Valid @RequestBody BatalkanPemakaianBahanRequest request,
            @AuthenticationPrincipal Jwt actor) {
        return success(lifecycleService.batalkan(request, actor));
    }

    private BaseResponse<PemakaianBahanResponse> success(PemakaianBahanResponse response) {
        return BaseResponse.<PemakaianBahanResponse>builder()
                .status(HttpStatus.OK.value())
                .message("Success")
                .data(List.of(response))
                .build();
    }

    private StatusPemakaian parseStatus(String status) {
        if (status == null) {
            return null;
        }
        try {
            return StatusPemakaian.valueOf(status);
        } catch (IllegalArgumentException exception) {
            throw new InvalidPemakaianRequestException("Status pemakaian tidak valid");
        }
    }

    private LocalDate parseDate(String value, String parameter) {
        if (value == null) {
            return null;
        }
        if (DATE_FORMAT.matcher(value).matches()) {
            try {
                return LocalDate.parse(value);
            } catch (DateTimeParseException exception) {
                throw new InvalidPemakaianRequestException(parameter + " harus berupa tanggal yang valid");
            }
        }
        throw new InvalidPemakaianRequestException(parameter + " harus memakai format yyyy-MM-dd");
    }
}
