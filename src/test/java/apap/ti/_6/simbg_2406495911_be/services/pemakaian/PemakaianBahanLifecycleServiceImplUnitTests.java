package apap.ti._6.simbg_2406495911_be.services.pemakaian;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;
import apap.ti._6.simbg_2406495911_be.exceptions.pemakaian.PemakaianConflictException;
import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.models.PemakaianBahan;
import apap.ti._6.simbg_2406495911_be.repositories.BatchPersediaanRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DetailPemakaianBahanRepository;
import apap.ti._6.simbg_2406495911_be.repositories.MutasiStokRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PemakaianBahanRepository;
import apap.ti._6.simbg_2406495911_be.services.mutasistok.MutasiStokService;

import org.junit.jupiter.api.Test;

import java.util.Optional;

class PemakaianBahanLifecycleServiceImplUnitTests {

    @Test
    void refusesToConfirmAnAlreadyCancelledUsage() {
        PemakaianBahanRepository usage = mock(PemakaianBahanRepository.class);
        DetailPemakaianBahanRepository details = mock(DetailPemakaianBahanRepository.class);
        BatchPersediaanRepository batches = mock(BatchPersediaanRepository.class);
        MutasiStokService mutasi = mock(MutasiStokService.class);
        PemakaianBahanLifecycleServiceImpl service = new PemakaianBahanLifecycleServiceImpl(usage, details,
                batches, mock(MutasiStokRepository.class), mutasi, mock(PemakaianBahanResponseMapper.class));
        when(usage.findByIdForUpdate("PMK0001")).thenReturn(Optional.of(PemakaianBahan.builder()
                .dapur(Dapur.builder().id("DPR0001").build()).status(StatusPemakaian.DIBATALKAN).build()));

        assertThrows(PemakaianConflictException.class, () -> service.konfirmasi("PMK0001", null, null));
        verifyNoInteractions(details, batches, mutasi);
    }
}
