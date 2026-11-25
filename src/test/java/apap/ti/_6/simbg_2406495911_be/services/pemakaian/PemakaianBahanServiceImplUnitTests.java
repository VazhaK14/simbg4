package apap.ti._6.simbg_2406495911_be.services.pemakaian;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;
import apap.ti._6.simbg_2406495911_be.exceptions.pemakaian.InvalidPemakaianRequestException;
import apap.ti._6.simbg_2406495911_be.repositories.DapurRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PemakaianBahanRepository;
import apap.ti._6.simbg_2406495911_be.services.clients.Simbg1ApiService;
import apap.ti._6.simbg_2406495911_be.services.clients.Simbg3ApiService;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

class PemakaianBahanServiceImplUnitTests {

    @Test
    void readsTheRequestedStatusAndRejectsInvertedRangeBeforeQuerying() {
        PemakaianBahanRepository usage = mock(PemakaianBahanRepository.class);
        PemakaianBahanServiceImpl service = new PemakaianBahanServiceImpl(mock(Simbg1ApiService.class),
                mock(Simbg3ApiService.class), usage, mock(DapurRepository.class), mock(PemakaianBahanDraftService.class));
        LocalDate date = LocalDate.of(2026, 11, 24);
        when(usage.findSummaries(null, StatusPemakaian.DRAFT, date, date)).thenReturn(List.of());

        assertThrows(InvalidPemakaianRequestException.class,
                () -> service.findAll(StatusPemakaian.DRAFT, date, date.minusDays(1)));
        verifyNoInteractions(usage);
        assertEquals(List.of(), service.findAll(StatusPemakaian.DRAFT, date, date));
        verify(usage).findSummaries(null, StatusPemakaian.DRAFT, date, date);
    }
}
