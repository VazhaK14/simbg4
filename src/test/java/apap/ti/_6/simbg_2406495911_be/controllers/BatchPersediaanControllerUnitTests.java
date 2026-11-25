package apap.ti._6.simbg_2406495911_be.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import apap.ti._6.simbg_2406495911_be.dto.requests.batchpersediaan.KeluarkanPersediaanRequest;
import apap.ti._6.simbg_2406495911_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406495911_be.services.BatchPersediaanService;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

class BatchPersediaanControllerUnitTests {

    @Test
    void passesExpiredStockRemovalToServiceAndReturnsSuccess() {
        BatchPersediaanService service = mock(BatchPersediaanService.class);
        BatchPersediaanController controller = new BatchPersediaanController(service);
        KeluarkanPersediaanRequest request = KeluarkanPersediaanRequest.builder().jumlahKeluar(2).build();

        ResponseEntity<BaseResponse<Void>> response = controller.keluarkanStokKadaluarsa("BAT0001", request);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(200, response.getBody().getStatus());
        verify(service).keluarkanStokKadaluarsa("BAT0001", request);
    }
}
