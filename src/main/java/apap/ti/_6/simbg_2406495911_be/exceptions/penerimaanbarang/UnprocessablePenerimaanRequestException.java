package apap.ti._6.simbg_2406495911_be.exceptions.penerimaanbarang;

import apap.ti._6.simbg_2406495911_be.exceptions.ApiException;

import org.springframework.http.HttpStatus;

public class UnprocessablePenerimaanRequestException extends ApiException {
    public UnprocessablePenerimaanRequestException(String message) {
        super(message, HttpStatus.UNPROCESSABLE_CONTENT);
    }
}
