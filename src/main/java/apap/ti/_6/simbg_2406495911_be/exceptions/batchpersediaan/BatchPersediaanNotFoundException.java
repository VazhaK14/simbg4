package apap.ti._6.simbg_2406495911_be.exceptions.batchpersediaan;

import apap.ti._6.simbg_2406495911_be.exceptions.ApiException;

import org.springframework.http.HttpStatus;

public class BatchPersediaanNotFoundException extends ApiException {
    public BatchPersediaanNotFoundException(String id) {
        super(String.format("BatchPersediaan with id %s not found", id), HttpStatus.NOT_FOUND);
    }
}
