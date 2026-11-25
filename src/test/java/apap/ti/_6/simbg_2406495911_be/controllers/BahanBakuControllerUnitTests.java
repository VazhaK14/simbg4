package apap.ti._6.simbg_2406495911_be.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import apap.ti._6.simbg_2406495911_be.dto.requests.bahanbaku.UpdateStokMinimumRequest;
import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.services.BahanBakuService;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

class BahanBakuControllerUnitTests {

    private final BahanBakuService service = mock(BahanBakuService.class);
    private final BahanBakuController controller = new BahanBakuController(service);

    @Test
    void normalizesNonaktifFilterBeforeCallingService() {
        when(service.findAll("Protein", Status.TIDAK_AKTIF)).thenReturn(List.of());

        assertEquals(List.of(), controller.findAll("Protein", " NONAKTIF ").getBody().getData());
        verify(service).findAll("Protein", Status.TIDAK_AKTIF);
    }

    @Test
    void rejectsMinimumOutsideTheStorageRange() {
        UpdateStokMinimumRequest request = new UpdateStokMinimumRequest();
        request.setStokMinimum(new BigDecimal("1e309"));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> controller.updateStokMinimum("BHN0001", request));

        assertEquals(400, exception.getStatusCode().value());
        verifyNoInteractions(service);
    }
}
