package apap.ti._6.simbg_2406495911_be.exceptions.dapur;

import apap.ti._6.simbg_2406495911_be.exceptions.ApiException;

import org.springframework.http.HttpStatus;

public class DapurNotFoundException extends ApiException {
    public DapurNotFoundException(String id) {
        super(String.format("Dapur with id %s not found", id), HttpStatus.NOT_FOUND);
    }
}
