package apap.ti._6.simbg_2406495911_be.models;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PesananPembelianUnitTests {

    @Test
    void exposesExactStoredTotalAndFallsBackForLegacyOrders() {
        assertEquals(9_007_199_254_740_993L, PesananPembelian.builder()
                .totalPesanan(9_007_199_254_740_993L).totalPesananLama(5L).build().getTotalPesanan());
        assertEquals(15L, PesananPembelian.builder().totalPesananLama(15L).build().getTotalPesanan());
        assertEquals(0L, PesananPembelian.builder().build().getTotalPesanan());
    }
}
