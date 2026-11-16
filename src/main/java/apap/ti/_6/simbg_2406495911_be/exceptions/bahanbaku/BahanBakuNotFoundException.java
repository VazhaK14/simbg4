package apap.ti._6.simbg_2406495911_be.exceptions.bahanbaku;

import apap.ti._6.simbg_2406495911_be.exceptions.ApiException;

import org.springframework.http.HttpStatus;

public class BahanBakuNotFoundException extends ApiException {
    public BahanBakuNotFoundException(String id) {
        super(String.format("BahanBaku with id %s not found", id), HttpStatus.NOT_FOUND);
    }
}
