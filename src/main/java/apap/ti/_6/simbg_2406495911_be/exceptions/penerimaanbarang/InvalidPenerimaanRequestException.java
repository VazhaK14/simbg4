package apap.ti._6.simbg_2406495911_be.exceptions.penerimaanbarang;

import apap.ti._6.simbg_2406495911_be.exceptions.ApiException;

import org.springframework.http.HttpStatus;

public class InvalidPenerimaanRequestException extends ApiException {
    public InvalidPenerimaanRequestException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
