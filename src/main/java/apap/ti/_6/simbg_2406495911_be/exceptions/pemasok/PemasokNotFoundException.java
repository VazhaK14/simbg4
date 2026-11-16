package apap.ti._6.simbg_2406495911_be.exceptions.pemasok;

import apap.ti._6.simbg_2406495911_be.exceptions.ApiException;

import org.springframework.http.HttpStatus;

public class PemasokNotFoundException extends ApiException {
    public PemasokNotFoundException(String id) {
        super(String.format("Pemasok with id %s not found", id), HttpStatus.NOT_FOUND);
    }
}
