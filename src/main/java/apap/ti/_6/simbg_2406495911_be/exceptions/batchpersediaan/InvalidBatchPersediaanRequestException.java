package apap.ti._6.simbg_2406495911_be.exceptions.batchpersediaan;

import apap.ti._6.simbg_2406495911_be.exceptions.ApiException;

import org.springframework.http.HttpStatus;

public class InvalidBatchPersediaanRequestException extends ApiException {
    public InvalidBatchPersediaanRequestException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
