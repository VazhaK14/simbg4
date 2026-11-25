package apap.ti._6.simbg_2406495911_be.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.exceptions.pemasok.InvalidPemasokStateException;
import apap.ti._6.simbg_2406495911_be.support.SimbgIntegrationTestSupport;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("integration")
class PemasokServiceImplIntegrationTests extends SimbgIntegrationTestSupport {
    @Test
    void supplierCannotBeDeactivatedTwice() {
        pemasokService.deactivatePemasok(pemasok.getId());
        assertEquals(Status.TIDAK_AKTIF, pemasok.getStatus());
        assertThrows(
                InvalidPemasokStateException.class,
                () -> pemasokService.deactivatePemasok(pemasok.getId()));
    }
}
