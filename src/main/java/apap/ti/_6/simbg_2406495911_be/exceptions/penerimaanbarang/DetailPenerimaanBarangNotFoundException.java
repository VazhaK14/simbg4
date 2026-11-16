package apap.ti._6.simbg_2406495911_be.exceptions.penerimaanbarang;

import apap.ti._6.simbg_2406495911_be.exceptions.ApiException;

import org.springframework.http.HttpStatus;

public class DetailPenerimaanBarangNotFoundException extends ApiException {
    public DetailPenerimaanBarangNotFoundException(String id) {
        super(
                String.format("DetailPenerimaanBarang with id %s not found", id),
                HttpStatus.NOT_FOUND);
    }
}
