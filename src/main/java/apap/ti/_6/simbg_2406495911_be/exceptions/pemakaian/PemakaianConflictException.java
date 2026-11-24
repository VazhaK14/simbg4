package apap.ti._6.simbg_2406495911_be.exceptions.pemakaian;

import apap.ti._6.simbg_2406495911_be.exceptions.ApiException;

import org.springframework.http.HttpStatus;

public class PemakaianConflictException extends ApiException {
    public PemakaianConflictException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}
