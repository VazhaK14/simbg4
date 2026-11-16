package apap.ti._6.simbg_2406495911_be.exceptions.pemasok;

import apap.ti._6.simbg_2406495911_be.exceptions.ApiException;

import org.springframework.http.HttpStatus;

public class InvalidPemasokStateException extends ApiException {
    public InvalidPemasokStateException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}
