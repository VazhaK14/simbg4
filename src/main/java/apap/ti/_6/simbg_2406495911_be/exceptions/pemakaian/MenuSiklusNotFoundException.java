package apap.ti._6.simbg_2406495911_be.exceptions.pemakaian;

import apap.ti._6.simbg_2406495911_be.exceptions.ApiException;

import org.springframework.http.HttpStatus;

public class MenuSiklusNotFoundException extends ApiException {
    public MenuSiklusNotFoundException(String id) {
        super("Menu siklus " + id + " tidak ditemukan", HttpStatus.NOT_FOUND);
    }
}
