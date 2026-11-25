package apap.ti._6.simbg_2406495911_be.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import apap.ti._6.simbg_2406495911_be.support.MasterDataSyncTestSupport;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.Instant;

@Tag("integration")
class BahanBakuServiceImplIntegrationTests extends MasterDataSyncTestSupport {
    @Test
    void cursorRetainsChangesWithinTheSamePostgresqlMicrosecond() throws Exception {
        String firstTimestamp = "2026-11-24T02:00:00.000000900Z";
        String latestTimestamp = "2026-11-24T02:00:00.000000950Z";
        String first = bahan("BHN0001", "Beras", "Karbohidrat", "GRAM", "AKTIF", firstTimestamp);
        response = request -> ok("[" + first + "]");
        mockMvc.perform(auth(post(BAHAN + "/sinkron"), "ADMIN", null)).andExpect(status().isOk());
        assertEquals(Instant.parse(firstTimestamp), bahanRepository.findById("BHN0001").orElseThrow().getUpdatedAtMbg1());

        String latest = bahan("BHN0002", "Telur", "Protein", "BUTIR", "AKTIF", latestTimestamp);
        response = request -> ok("[" + first + "," + latest + "]");
        assertEquals(1, bahanService.sinkronisasi(false).getJumlahDitambahkan());
        assertEquals("/api/internal/bahan-baku?updatedSince=" + firstTimestamp, REQUESTS.getLast());
        assertEquals(Instant.parse(latestTimestamp), bahanRepository.findById("BHN0002").orElseThrow().getUpdatedAtMbg1());

        assertEquals(0, bahanService.sinkronisasi(false).getJumlahDitambahkan());
        assertEquals("/api/internal/bahan-baku?updatedSince=" + latestTimestamp, REQUESTS.getLast());
    }
}
