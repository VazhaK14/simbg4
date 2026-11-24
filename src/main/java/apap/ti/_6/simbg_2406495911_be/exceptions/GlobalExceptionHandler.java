package apap.ti._6.simbg_2406495911_be.exceptions;

import apap.ti._6.simbg_2406495911_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian.KekuranganBahanResponse;
import apap.ti._6.simbg_2406495911_be.exceptions.pemakaian.StokPemakaianTidakCukupException;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(StokPemakaianTidakCukupException.class)
    public ResponseEntity<BaseResponse<KekuranganBahanResponse>> handleStokPemakaianTidakCukup(
            StokPemakaianTidakCukupException exception) {
        return ResponseEntity.status(exception.getStatus())
                .body(BaseResponse.<KekuranganBahanResponse>builder()
                        .status(exception.getStatus().value())
                        .message(exception.getMessage())
                        .data(exception.getKekurangan())
                        .build());
    }

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<BaseResponse<Void>> handleApiException(ApiException exception) {
        return error(exception.getStatus(), exception.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<BaseResponse<Void>> handleAccessDenied() {
        return error(HttpStatus.FORBIDDEN, ResourceAccessDeniedException.MESSAGE);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<BaseResponse<Void>> handleUnhandledException(Exception exception) {
        if (exception instanceof ErrorResponse webError) {
            return ResponseEntity.status(webError.getStatusCode())
                    .headers(webError.getHeaders())
                    .body(BaseResponse.error(webError.getStatusCode().value(), webError.getBody().getDetail()));
        }
        return error(HttpStatus.INTERNAL_SERVER_ERROR, exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BaseResponse<Void>> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException exception) {
        String message =
                exception.getBindingResult().getFieldErrors().stream()
                        .map(error -> error.getDefaultMessage())
                        .collect(Collectors.joining(";"));

        return error(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler({
        HttpMessageNotReadableException.class,
        MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<BaseResponse<Void>> handleBadRequest() {
        return error(HttpStatus.BAD_REQUEST, "Format request tidak valid");
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<BaseResponse<Void>> handleMissingParameter(
            MissingServletRequestParameterException exception) {
        return error(HttpStatus.BAD_REQUEST, "Parameter " + exception.getParameterName() + " wajib diisi");
    }

    private ResponseEntity<BaseResponse<Void>> error(HttpStatusCode status, String message) {
        return ResponseEntity.status(status).body(BaseResponse.error(status.value(), message));
    }
}
