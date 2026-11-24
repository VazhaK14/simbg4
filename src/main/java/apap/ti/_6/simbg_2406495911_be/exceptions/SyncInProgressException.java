package apap.ti._6.simbg_2406495911_be.exceptions;

import org.springframework.http.HttpStatus;

public class SyncInProgressException extends ApiException {
    public SyncInProgressException() {
        super("Sinkronisasi sedang berjalan", HttpStatus.CONFLICT);
    }
}
