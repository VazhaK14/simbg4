package apap.ti._6.simbg_2406495911_be.exceptions.pemakaian;

import apap.ti._6.simbg_2406495911_be.exceptions.ApiException;

import org.springframework.http.HttpStatus;

public class InvalidPemakaianRequestException extends ApiException {
    public InvalidPemakaianRequestException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
