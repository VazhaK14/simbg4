package apap.ti._6.simbg_2406495911_be.exceptions.pesananpembelian;

import apap.ti._6.simbg_2406495911_be.exceptions.ApiException;

import org.springframework.http.HttpStatus;

public class PesananPembelianNotFoundException extends ApiException {
    public PesananPembelianNotFoundException(String id) {
        super(String.format("PesananPembelian with id %s not found", id), HttpStatus.NOT_FOUND);
    }
}
