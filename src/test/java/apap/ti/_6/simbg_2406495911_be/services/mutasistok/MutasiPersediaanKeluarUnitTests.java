package apap.ti._6.simbg_2406495911_be.services.mutasistok;

import static org.junit.jupiter.api.Assertions.assertEquals;

import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;

import org.junit.jupiter.api.Test;

class MutasiPersediaanKeluarUnitTests {

    @Test
    void subtractsFractionalStockExactly() {
        BatchPersediaan batch = BatchPersediaan.builder().stokTersedia(0.3).build();
        assertEquals(0.1, new MutasiPersediaanKeluar().hitungStokSesudah(batch, 0.2));
    }
}
