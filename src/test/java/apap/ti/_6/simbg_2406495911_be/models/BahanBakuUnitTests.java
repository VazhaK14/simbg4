package apap.ti._6.simbg_2406495911_be.models;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.time.Instant;

class BahanBakuUnitTests {

    @Test
    void preservesNanosecondCursorAndHandlesLegacyRoundedValues() {
        Instant rounded = Instant.parse("2026-11-24T02:00:00.123457Z");
        BahanBaku ingredient = BahanBaku.builder().updatedAtMbg1(rounded).build();
        assertEquals(Instant.parse("2026-11-24T02:00:00.123456Z"), ingredient.batasBawahUpdatedAtMbg1());

        Instant exact = Instant.parse("2026-11-24T02:00:00.123456999Z");
        ingredient.setUpdatedAtMbg1(exact);
        assertEquals(exact, ingredient.getUpdatedAtMbg1());
        assertEquals(exact, ingredient.batasBawahUpdatedAtMbg1());
    }
}
