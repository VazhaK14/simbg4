package apap.ti._6.simbg_2406495911_be.exceptions;

import org.springframework.http.HttpStatus;

public class ServiceUnavailableException extends ApiException {
    public ServiceUnavailableException(String service) {
        this(service, null);
    }

    public ServiceUnavailableException(String service, Throwable cause) {
        super(service + " tidak dapat dihubungi", HttpStatus.SERVICE_UNAVAILABLE);
        if (cause != null) {
            initCause(cause);
        }
    }
}
