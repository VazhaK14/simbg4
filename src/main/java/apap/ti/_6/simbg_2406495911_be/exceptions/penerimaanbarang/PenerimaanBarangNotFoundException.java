package apap.ti._6.simbg_2406495911_be.exceptions.penerimaanbarang;

import apap.ti._6.simbg_2406495911_be.exceptions.ApiException;

import org.springframework.http.HttpStatus;

public class PenerimaanBarangNotFoundException extends ApiException {
    public PenerimaanBarangNotFoundException(String id) {
        super(String.format("PenerimaanBarang with id %s not found", id), HttpStatus.NOT_FOUND);
    }
}
