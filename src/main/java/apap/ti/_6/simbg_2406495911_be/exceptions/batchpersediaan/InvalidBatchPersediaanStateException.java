package apap.ti._6.simbg_2406495911_be.exceptions.batchpersediaan;

import apap.ti._6.simbg_2406495911_be.exceptions.ApiException;

import org.springframework.http.HttpStatus;

public class InvalidBatchPersediaanStateException extends ApiException {
    public InvalidBatchPersediaanStateException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}
