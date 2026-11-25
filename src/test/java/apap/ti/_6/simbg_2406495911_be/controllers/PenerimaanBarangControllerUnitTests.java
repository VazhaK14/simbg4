package apap.ti._6.simbg_2406495911_be.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import apap.ti._6.simbg_2406495911_be.dto.requests.penerimaanbarang.CatatPenerimaanRequest;
import apap.ti._6.simbg_2406495911_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.penerimaanbarang.PenerimaanBarangResponse;
import apap.ti._6.simbg_2406495911_be.services.PenerimaanBarangService;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.List;

class PenerimaanBarangControllerUnitTests {

    @Test
    void returnsCreatedStatusAndWrapsRecordedReceipt() {
        PenerimaanBarangService service = mock(PenerimaanBarangService.class);
        PenerimaanBarangController controller = new PenerimaanBarangController(service);
        CatatPenerimaanRequest request = CatatPenerimaanRequest.builder().pesananId("PO0001").build();
        PenerimaanBarangResponse receipt = PenerimaanBarangResponse.builder().id("RCV0001").build();
        when(service.catatPenerimaan(request)).thenReturn(receipt);

        ResponseEntity<BaseResponse<PenerimaanBarangResponse>> response = controller.catatPenerimaan(request);

        assertEquals(201, response.getStatusCode().value());
        assertEquals(201, response.getBody().getStatus());
        assertEquals(List.of(receipt), response.getBody().getData());
    }
}
