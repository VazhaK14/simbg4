package apap.ti._6.simbg_2406495911_be.exceptions.pesananpembelian;

import apap.ti._6.simbg_2406495911_be.exceptions.ApiException;

import org.springframework.http.HttpStatus;

public class DetailPesananPembelianNotFoundException extends ApiException {
    public DetailPesananPembelianNotFoundException(String id) {
        super(
                String.format("DetailPesananPembelian with id %s not found", id),
                HttpStatus.NOT_FOUND);
    }
}
