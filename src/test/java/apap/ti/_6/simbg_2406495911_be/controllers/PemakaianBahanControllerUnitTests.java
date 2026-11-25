package apap.ti._6.simbg_2406495911_be.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;
import apap.ti._6.simbg_2406495911_be.exceptions.pemakaian.InvalidPemakaianRequestException;
import apap.ti._6.simbg_2406495911_be.services.pemakaian.PemakaianBahanLifecycleService;
import apap.ti._6.simbg_2406495911_be.services.pemakaian.PemakaianBahanService;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

class PemakaianBahanControllerUnitTests {

    private final PemakaianBahanService service = mock(PemakaianBahanService.class);
    private final PemakaianBahanController controller =
            new PemakaianBahanController(service, mock(PemakaianBahanLifecycleService.class));

    @Test
    void bindsStatusAndDatesBeforeReadingUsage() {
        LocalDate date = LocalDate.of(2026, 11, 24);
        when(service.findAll(StatusPemakaian.DRAFT, date, null)).thenReturn(List.of());

        assertEquals(List.of(), controller.findAll("DRAFT", "2026-11-24", null).getData());
        verify(service).findAll(StatusPemakaian.DRAFT, date, null);
    }

    @Test
    void rejectsImpossibleDatesWithoutCallingService() {
        assertThrows(InvalidPemakaianRequestException.class, () -> controller.findAll(null, "2026-02-30", null));
        verifyNoInteractions(service);
    }
}
