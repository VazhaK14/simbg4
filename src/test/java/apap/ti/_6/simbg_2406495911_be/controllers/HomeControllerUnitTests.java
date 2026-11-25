package apap.ti._6.simbg_2406495911_be.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import apap.ti._6.simbg_2406495911_be.dto.responses.home.HomeSummaryResponse;
import apap.ti._6.simbg_2406495911_be.services.HomeService;

import org.junit.jupiter.api.Test;

class HomeControllerUnitTests {

    @Test
    void exposesDraftCountOnCurrentRouteAndKeepsLegacySpelling() {
        HomeService service = mock(HomeService.class);
        HomeController controller = new HomeController(service);
        when(service.getSummary()).thenReturn(HomeSummaryResponse.builder()
                .jumlahPemakaianDraft(2).jumlahBatchKedaluwarsa(1).build());

        assertEquals(2L, controller.getSummary().getBody().getData().getFirst().getJumlahPemakaianDraft());
        assertEquals(1L, controller.homeCheck().getBody().getData().getFirst().get("jumlahBatchKadaluarsa"));
        assertFalse(controller.homeCheck().getBody().getData().getFirst().containsKey("jumlahPemakaianDraft"));
    }
}
