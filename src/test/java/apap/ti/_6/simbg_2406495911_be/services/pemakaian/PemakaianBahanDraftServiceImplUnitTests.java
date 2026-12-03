package apap.ti._6.simbg_2406495911_be.services.pemakaian;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import apap.ti._6.simbg_2406495911_be.dto.integration.simbg1.KebutuhanBahanMenu;
import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;
import apap.ti._6.simbg_2406495911_be.exceptions.pemakaian.PemakaianConflictException;
import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.repositories.BahanBakuRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DapurRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PemakaianBahanRepository;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

class PemakaianBahanDraftServiceImplUnitTests {

    @Test
    void rejectsDuplicateMenuBeforeCalculatingOrPersistingDraft() {
        DapurRepository dapur = mock(DapurRepository.class);
        BahanBakuRepository bahan = mock(BahanBakuRepository.class);
        PemakaianBahanRepository usage = mock(PemakaianBahanRepository.class);
        PemakaianBahanResponseMapper mapper = mock(PemakaianBahanResponseMapper.class);
        PemakaianBahanDraftServiceImpl service = new PemakaianBahanDraftServiceImpl(dapur, bahan, usage, mapper);
        KebutuhanBahanMenu menu = KebutuhanBahanMenu.builder().menuSiklusId("MSK0001").build();
        when(dapur.findByIdForUpdate("DPR0001")).thenReturn(Optional.of(Dapur.builder().id("DPR0001").build()));
        when(usage.existsByDapurIdAndMenuSiklusIdAndStatusNot("DPR0001", "MSK0001", StatusPemakaian.DIBATALKAN))
                .thenReturn(true);

        assertThrows(PemakaianConflictException.class, () -> service.create("DPR0001", menu, LocalDate.of(2026, 11, 24), 10, "akun", "Uji"));
        verify(usage, never()).insertDraft(any(), any());
        verifyNoInteractions(bahan, mapper);
    }
}
