package apap.ti._6.simbg_2406495911_be.exceptions.mutasistok;

import apap.ti._6.simbg_2406495911_be.exceptions.ApiException;

import org.springframework.http.HttpStatus;

public class MutasiStokNotFoundException extends ApiException {
    public MutasiStokNotFoundException(String id) {
        super(String.format("MutasiStok with id %s not found", id), HttpStatus.NOT_FOUND);
    }
}
