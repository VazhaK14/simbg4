package apap.ti._6.simbg_2406495911_be.exceptions.pesananpembelian;

import apap.ti._6.simbg_2406495911_be.exceptions.ApiException;

import org.springframework.http.HttpStatus;

public class PesananAccessDeniedException extends ApiException {

    public PesananAccessDeniedException() {
        super("Anda tidak memiliki akses ke resource ini.", HttpStatus.FORBIDDEN);
    }
}
