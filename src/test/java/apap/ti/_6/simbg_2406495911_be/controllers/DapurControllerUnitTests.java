package apap.ti._6.simbg_2406495911_be.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import apap.ti._6.simbg_2406495911_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.dapur.DapurResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.sinkronisasi.SinkronisasiResponse;
import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.services.DapurService;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

class DapurControllerUnitTests {

    private final DapurService service = mock(DapurService.class);
    private final DapurController controller = new DapurController(service);

    @Test
    void mapsDapurIdentityAndUpdatedAt() {
        LocalDateTime updatedAt = LocalDateTime.of(2026, 11, 24, 8, 0);
        Dapur dapur = Dapur.builder().id("DPR0001").nama("Dapur Uji").lokasi("Depok")
                .status(Status.AKTIF).updatedAt(updatedAt).build();
        when(service.findAll(Status.AKTIF)).thenReturn(List.of(dapur));

        BaseResponse<DapurResponse> response = controller.findAll(Status.AKTIF).getBody();

        assertEquals("Success", response.getMessage());
        assertEquals(dapur.toResponse(), response.getData().getFirst());
    }

    @Test
    void wrapsSyncCountsAsSingleResult() {
        SinkronisasiResponse hasil = SinkronisasiResponse.builder().jumlahDitambahkan(2).build();
        when(service.sinkronisasi()).thenReturn(hasil);

        assertEquals(List.of(hasil), controller.sinkronisasi().getBody().getData());
    }
}
