package apap.ti._6.simbg_2406495911_be.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import apap.ti._6.simbg_2406495911_be.enums.TipeModel;

import org.junit.jupiter.api.Test;

class IdFactoryUnitTests {

    @Test
    void generatesDomainPrefixesWithoutTrimmingLongSequences() {
        assertEquals("RCV0004", IdFactory.generateId(TipeModel.PENERIMAAN_BARANG, 4));
        assertEquals("PO10000", IdFactory.generateId(TipeModel.PESANAN_PEMBELIAN, 10_000));
        assertEquals("BAT0001", IdFactory.generateId(TipeModel.BATCH_PERSEDIAAN, 1));
        assertThrows(IllegalArgumentException.class, () -> IdFactory.generateId(null, 1));
    }

    @Test
    void rejectsExistingIdentifierWithoutANumericSequence() {
        assertThrows(IllegalArgumentException.class, () -> IdFactory.generateNextId(TipeModel.PEMASOK, "SUP"));
    }
}
