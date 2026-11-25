package apap.ti._6.simbg_2406495911_be.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import apap.ti._6.simbg_2406495911_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.internal.PesananSelesaiResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.internal.StokLayakResponse;
import apap.ti._6.simbg_2406495911_be.services.BatchPersediaanService;
import apap.ti._6.simbg_2406495911_be.services.pesananpembelian.PesananInternalService;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

class InternalControllerUnitTests {

    private final BatchPersediaanService batches = mock(BatchPersediaanService.class);
    private final PesananInternalService orders = mock(PesananInternalService.class);
    private final InternalController controller = new InternalController(batches, orders);

    @Test
    void rejectsBlankKitchenBeforeReadingStock() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> controller.stokLayak(" ", null));

        assertEquals(400, exception.getStatusCode().value());
        verifyNoInteractions(batches);
    }

    @Test
    void forwardsStockFiltersAndWrapsTheResult() {
        StokLayakResponse stok = StokLayakResponse.builder().bahanBakuId("BHN0001").stokLayak(5).build();
        when(batches.findStokLayak("DPR0001", "BHN0001")).thenReturn(List.of(stok));

        BaseResponse<StokLayakResponse> response = controller.stokLayak("DPR0001", "BHN0001");

        assertEquals(200, response.getStatus());
        assertEquals("Success", response.getMessage());
        assertEquals(List.of(stok), response.getData());
    }

    @Test
    void forwardsOrderFiltersAndWrapsDetail() {
        LocalDate date = LocalDate.of(2026, 11, 24);
        PesananSelesaiResponse order = PesananSelesaiResponse.builder().id("PO0001").build();
        when(orders.findAll("DPR0001", date, date)).thenReturn(List.of(order));
        when(orders.findById("PO0001")).thenReturn(order);

        assertEquals(List.of(order), controller.daftarPesanan("DPR0001", date, date).getData());
        assertEquals(List.of(order), controller.detailPesanan("PO0001").getData());
    }
}
