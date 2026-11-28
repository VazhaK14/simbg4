package apap.ti._6.simbg_2406495911_be.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Alasan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Jenis;
import apap.ti._6.simbg_2406495911_be.exceptions.mutasistok.InvalidMutasiStokRequestException;
import apap.ti._6.simbg_2406495911_be.mapper.mutasistok.MutasiStokResponseMapperImpl;
import apap.ti._6.simbg_2406495911_be.repositories.DetailPemakaianBahanRepository;
import apap.ti._6.simbg_2406495911_be.services.mutasistok.MutasiStokService;

import org.junit.jupiter.api.Test;

import java.util.List;

class MutasiStokControllerUnitTests {

    @Test
    void translatesExpiryReasonAndRejectsUnknownReason() {
        MutasiStokService service = mock(MutasiStokService.class);
        MutasiStokController controller = new MutasiStokController(service,
                new MutasiStokResponseMapperImpl(mock(DetailPemakaianBahanRepository.class)));
        when(service.findAll("DPR0001", "BHN0001", Jenis.KELUAR, Alasan.KADALUWARSA)).thenReturn(List.of());

        assertEquals(List.of(), controller.findAll("DPR0001", "BHN0001", Jenis.KELUAR, "KEDALUWARSA")
                .getBody().getData());
        verify(service).findAll("DPR0001", "BHN0001", Jenis.KELUAR, Alasan.KADALUWARSA);
        assertThrows(InvalidMutasiStokRequestException.class,
                () -> controller.findAll(null, null, null, "INVALID"));
        verifyNoMoreInteractions(service);
    }
}
