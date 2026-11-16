package apap.ti._6.simbg_2406495911_be.exceptions.mutasistok;

import apap.ti._6.simbg_2406495911_be.exceptions.ApiException;

import org.springframework.http.HttpStatus;

public class InvalidMutasiStokStateException extends ApiException {
    public InvalidMutasiStokStateException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}
