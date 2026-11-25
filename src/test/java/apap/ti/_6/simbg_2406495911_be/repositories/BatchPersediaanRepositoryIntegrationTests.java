package apap.ti._6.simbg_2406495911_be.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import apap.ti._6.simbg_2406495911_be.enums.batchpersediaan.StatusMasaSimpan;
import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;
import apap.ti._6.simbg_2406495911_be.models.PemakaianBahan;
import apap.ti._6.simbg_2406495911_be.support.PemakaianBahanIntegrationTestSupport;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

@Tag("integration")
class BatchPersediaanRepositoryIntegrationTests extends PemakaianBahanIntegrationTestSupport {
    @Test
    void stockEligibilityRequiresUsableStatusPositiveQuantityAndFutureExpiry() throws Exception {
        LocalDate today = LocalDate.now();
        saveBatch("BAT9110", today.plusDays(3), today.minusDays(1), 10)
                .setStatusMasaSimpan(StatusMasaSimpan.KADALUWARSA);
        saveBatch("BAT9111", today.plusDays(4), today.minusDays(1), 10)
                .setStatusMasaSimpan(StatusMasaSimpan.HABIS);
        saveBatch("BAT9112", today, today.minusDays(1), 10)
                .setStatusMasaSimpan(StatusMasaSimpan.AMAN);
        saveBatch("BAT9113", today.plusDays(5), today.minusDays(1), 0)
                .setStatusMasaSimpan(StatusMasaSimpan.MENDEKATI_KADALUWARSA);
        PemakaianBahan draft = savePemakaian("PMK9101", DAPUR, StatusPemakaian.DRAFT);
        saveDetail("DPM9101", draft, "BAH0001", 3);
        long originalMutasi = mutasiRepository.count();

        mockMvc.perform(detailRequest(draft.getId(), "ADMIN", null))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].detail[0].stokLayak").value(0))
                .andExpect(jsonPath("$.data[0].detail[0].kekurangan").value(3));
        mockMvc.perform(konfirmasi(draft.getId(), "ADMIN", null))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.data[0].stokLayak").value(0))
                .andExpect(jsonPath("$.data[0].kurang").value(3));
        assertEquals(originalMutasi, mutasiRepository.count());
        assertEquals(10, batchRepository.findById("BAT9110").orElseThrow().getStokTersedia());
        assertEquals(10, batchRepository.findById("BAT9111").orElseThrow().getStokTersedia());
        assertEquals(10, batchRepository.findById("BAT9112").orElseThrow().getStokTersedia());
        assertEquals(0, batchRepository.findById("BAT9113").orElseThrow().getStokTersedia());
    }
}
