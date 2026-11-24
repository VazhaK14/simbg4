package apap.ti._6.simbg_2406495911_be.exceptions;

import org.springframework.http.HttpStatus;

public class ResourceAccessDeniedException extends ApiException {
    public static final String MESSAGE = "Anda tidak memiliki akses ke resource ini.";

    public ResourceAccessDeniedException() {
        super(MESSAGE, HttpStatus.FORBIDDEN);
    }
}
