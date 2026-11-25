package apap.ti._6.simbg_2406495911_be.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import apap.ti._6.simbg_2406495911_be.enums.Status;

import org.junit.jupiter.api.Test;

class PemasokUnitTests {

    @Test
    void deactivatesSupplierWithoutLosingIdentity() {
        Pemasok supplier = Pemasok.builder().id("SUP0001").nama("Pemasok Uji").build();

        supplier.deactivatePemasok();

        assertEquals(Status.TIDAK_AKTIF, supplier.getStatus());
        assertEquals("SUP0001", supplier.getId());
        assertEquals("Pemasok Uji", supplier.getNama());
        assertNotNull(supplier.getUpdatedAt());
    }
}
