package apap.ti._6.simbg_2406495911_be.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import apap.ti._6.simbg_2406495911_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.pesananpembelian.PesananDetailResponse;
import apap.ti._6.simbg_2406495911_be.services.pesananpembelian.PesananPembelianService;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.List;

class PesananPembelianControllerUnitTests {

    @Test
    void wrapsDetailFromServiceWithSuccessStatus() {
        PesananPembelianService service = mock(PesananPembelianService.class);
        PesananPembelianController controller = new PesananPembelianController(service);
        PesananDetailResponse detail = PesananDetailResponse.builder().build();
        when(service.getDetailPesanan("PO0001")).thenReturn(detail);

        ResponseEntity<BaseResponse<PesananDetailResponse>> response = controller.getDetailPesanan("PO0001");

        assertEquals(200, response.getStatusCode().value());
        assertEquals(List.of(detail), response.getBody().getData());
        verify(service).getDetailPesanan("PO0001");
    }
}
