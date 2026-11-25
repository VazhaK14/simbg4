package apap.ti._6.simbg_2406495911_be.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import apap.ti._6.simbg_2406495911_be.enums.batchpersediaan.StatusMasaSimpan;
import apap.ti._6.simbg_2406495911_be.utils.MasaSimpanUtil;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

class MasaSimpanUtilUnitTests {
    @Test
    void masaSimpanBoundaryMatchesSpecification() {
        LocalDate today = LocalDate.of(2026, 10, 22);
        assertEquals(
                StatusMasaSimpan.HABIS,
                MasaSimpanUtil.determineStatus(0, today.plusDays(10), today));
        assertEquals(StatusMasaSimpan.KADALUWARSA, MasaSimpanUtil.determineStatus(1, today, today));
        assertEquals(
                StatusMasaSimpan.MENDEKATI_KADALUWARSA,
                MasaSimpanUtil.determineStatus(1, today.plusDays(1), today));
        assertEquals(
                StatusMasaSimpan.MENDEKATI_KADALUWARSA,
                MasaSimpanUtil.determineStatus(1, today.plusDays(7), today));
        assertEquals(
                StatusMasaSimpan.AMAN, MasaSimpanUtil.determineStatus(1, today.plusDays(8), today));
    }
}
