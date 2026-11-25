package apap.ti._6.simbg_2406495911_be.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import apap.ti._6.simbg_2406495911_be.dto.requests.pemasok.UpdatePemasokRequest;
import apap.ti._6.simbg_2406495911_be.services.PemasokService;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class PemasokControllerUnitTests {

    @Test
    void rejectsPayloadIdThatDisagreesWithThePath() {
        PemasokService service = mock(PemasokService.class);
        PemasokController controller = new PemasokController(service);
        UpdatePemasokRequest request = new UpdatePemasokRequest();
        request.setId("SUP0002");

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> controller.updatePemasok(request, "SUP0001"));

        assertEquals(400, exception.getStatusCode().value());
        verifyNoInteractions(service);
    }
}
