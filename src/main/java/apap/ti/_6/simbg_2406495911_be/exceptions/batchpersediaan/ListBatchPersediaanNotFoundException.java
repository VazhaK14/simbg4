package apap.ti._6.simbg_2406495911_be.exceptions.batchpersediaan;

import apap.ti._6.simbg_2406495911_be.exceptions.ApiException;

import org.springframework.http.HttpStatus;

public class ListBatchPersediaanNotFoundException extends ApiException {
    public ListBatchPersediaanNotFoundException(String dapurId, String bahanId) {
        super(
                String.format(
                        "BatchPersediaan with Dapur id %s and Bahan id %s not found",
                        dapurId, bahanId),
                HttpStatus.NOT_FOUND);
    }
}
