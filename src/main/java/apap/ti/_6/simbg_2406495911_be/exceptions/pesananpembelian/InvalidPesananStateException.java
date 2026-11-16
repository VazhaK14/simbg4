package apap.ti._6.simbg_2406495911_be.exceptions.pesananpembelian;

import apap.ti._6.simbg_2406495911_be.exceptions.ApiException;

import org.springframework.http.HttpStatus;

public class InvalidPesananStateException extends ApiException {
    public InvalidPesananStateException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}
