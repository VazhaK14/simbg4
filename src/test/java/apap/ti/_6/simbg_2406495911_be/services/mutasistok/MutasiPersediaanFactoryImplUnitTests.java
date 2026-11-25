package apap.ti._6.simbg_2406495911_be.services.mutasistok;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Jenis;

import org.junit.jupiter.api.Test;

import java.util.Map;

class MutasiPersediaanFactoryImplUnitTests {

    @Test
    void resolvesRegisteredStrategyAndRejectsMissingStrategy() {
        MutasiPersediaan masuk = mock(MutasiPersediaan.class);
        MutasiPersediaanFactoryImpl factory = new MutasiPersediaanFactoryImpl(Map.of("MASUK", masuk));

        assertSame(masuk, factory.get(Jenis.MASUK));
        assertThrows(IllegalArgumentException.class, () -> factory.get(Jenis.KELUAR));
    }
}
