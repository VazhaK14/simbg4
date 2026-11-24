package apap.ti._6.simbg_2406495911_be.exceptions.pesananpembelian;

import apap.ti._6.simbg_2406495911_be.exceptions.ApiException;

import org.springframework.http.HttpStatus;

public class InvalidPesananRequestException extends ApiException {
    public InvalidPesananRequestException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
