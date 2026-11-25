package apap.ti._6.simbg_2406495911_be.services.mutasistok;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Alasan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Jenis;
import apap.ti._6.simbg_2406495911_be.exceptions.mutasistok.InvalidMutasiStokStateException;
import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;
import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.repositories.BatchPersediaanRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DetailPemakaianBahanRepository;
import apap.ti._6.simbg_2406495911_be.repositories.MutasiStokRepository;

import org.junit.jupiter.api.Test;

import java.util.Optional;

class MutasiStokServiceImplUnitTests {

    @Test
    void refusesOverdrawWithoutChangingStockOrWritingHistory() {
        MutasiStokRepository audit = mock(MutasiStokRepository.class);
        BatchPersediaanRepository batches = mock(BatchPersediaanRepository.class);
        MutasiPersediaanFactory factory = mock(MutasiPersediaanFactory.class);
        MutasiStokServiceImpl service = new MutasiStokServiceImpl(audit, batches,
                mock(DetailPemakaianBahanRepository.class), factory);
        BatchPersediaan batch = BatchPersediaan.builder().id("BAT0001")
                .dapur(Dapur.builder().id("DPR0001").build()).stokTersedia(2).build();
        when(batches.findByIdForUpdate("BAT0001")).thenReturn(Optional.of(batch));

        assertThrows(InvalidMutasiStokStateException.class,
                () -> service.createMutasiStok("BAT0001", Jenis.KELUAR, 3, Alasan.PENYESUAIAN, null, null));
        assertEquals(2.0, batch.getStokTersedia());
        verifyNoInteractions(audit, factory);
    }
}
