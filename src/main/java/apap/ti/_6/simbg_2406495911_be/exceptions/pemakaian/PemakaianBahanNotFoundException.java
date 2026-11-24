package apap.ti._6.simbg_2406495911_be.exceptions.pemakaian;

import apap.ti._6.simbg_2406495911_be.exceptions.ApiException;

import org.springframework.http.HttpStatus;

public class PemakaianBahanNotFoundException extends ApiException {
    public PemakaianBahanNotFoundException(String id) {
        super("Pemakaian bahan " + id + " tidak ditemukan", HttpStatus.NOT_FOUND);
    }
}
