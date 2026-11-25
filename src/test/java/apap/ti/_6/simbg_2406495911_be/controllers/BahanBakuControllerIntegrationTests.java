package apap.ti._6.simbg_2406495911_be.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.enums.bahanbaku.Satuan;
import apap.ti._6.simbg_2406495911_be.models.BahanBaku;
import apap.ti._6.simbg_2406495911_be.support.MasterDataSyncTestSupport;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

@Tag("integration")
class BahanBakuControllerIntegrationTests extends MasterDataSyncTestSupport {
    @Test
    void bahanSyncPreservesMinimumAndAppliesOnlyChangesAfterCursor() throws Exception {
        bahanRepository.save(BahanBaku.builder().id("BAH0001").nama("Beras Contoh")
                .kategori("Karbohidrat").satuan(Satuan.KG).status(Status.TIDAK_AKTIF).build());
        mockMvc.perform(auth(get(BAHAN), "ADMIN", null))
                .andExpect(status().isOk()).andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data").isEmpty());
        String beras = bahan("BHN0001", "Beras", "Karbohidrat", "GRAM", "TERSEDIA", WAKTU_AWAL);
        String telur = bahan("BHN0002", "Telur", "Protein", "BUTIR", "AKTIF", "2026-11-24T08:00:00+07:00");
        response = request -> ok("[" + telur + "," + beras + "]");
        mockMvc.perform(auth(post(BAHAN + "/sinkron"), "ADMIN", null))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data[0].jumlahDitambahkan").value(2));
        assertEquals(List.of("/api/internal/bahan-baku"), REQUESTS);
        mockMvc.perform(auth(get(BAHAN), "PETUGAS_SPPG", "DPR0001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].id").value("BHN0001"))
                .andExpect(jsonPath("$.data[0].satuan").value("GRAM"))
                .andExpect(jsonPath("$.data[0].stokMinimum").value(0))
                .andExpect(jsonPath("$.data[0].status").value("AKTIF"))
                .andExpect(jsonPath("$.data[1].id").value("BHN0002"));
        mockMvc.perform(minimum("KEPALA_SPPG", "BHN0001", "{\"stokMinimum\":12.5}"))
                .andExpect(status().isOk());

        response = request -> ok("[" + telur + "," +
                bahan("BHN0001", "Beras Baru", "Karbohidrat", "GRAM", "NONAKTIF", "2026-11-24T10:00:00+07:00")
                + "]");
        assertEquals(1, bahanService.sinkronisasi(false).getJumlahDiperbarui());
        assertEquals("/api/internal/bahan-baku?updatedSince=2026-11-24T02:00:00Z", REQUESTS.getLast());
        BahanBaku saved = bahanRepository.findById("BHN0001").orElseThrow();
        assertEquals(12.5, saved.getStokMinimum());
        assertEquals(Instant.parse("2026-11-24T03:00:00Z"), saved.getUpdatedAtMbg1());
        mockMvc.perform(auth(get(BAHAN), "ADMIN", null)
                        .param("kategori", "karbohidrat").param("status", "NONAKTIF"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].nama").value("Beras Baru"))
                .andExpect(jsonPath("$.data[0].status").value("NONAKTIF"));
        mockMvc.perform(auth(get(BAHAN), "ADMIN", null).param("kategori", "Protein").param("status", "NONAKTIF"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data").isEmpty());

        response = request -> request.getRequestURI().getQuery() == null
                ? ok("[" + beras + "," + telur + "]") : new UpstreamResponse(400, "[]");
        assertEquals(0, bahanService.sinkronisasi(false).getJumlahDiperbarui());
        assertEquals("/api/internal/bahan-baku?updatedSince=2026-11-24T03:00:00Z", REQUESTS.get(2));
        assertEquals("/api/internal/bahan-baku", REQUESTS.getLast());
        assertEquals(3, bahanRepository.count());
        assertTrue(bahanRepository.existsById("BAH0001"));
    }

    @Test
    void minimumOnlyChangesItsColumnAndValidatesPayloadAndAccess() throws Exception {
        bahanRepository.save(BahanBaku.builder()
                .id("BHN0001").nama("Beras").kategori("Karbohidrat").satuan(Satuan.GRAM)
                .status(Status.TIDAK_AKTIF).updatedAtMbg1(Instant.parse("2026-11-24T02:00:00Z")).build());
        BahanBaku before = bahanRepository.findById("BHN0001").orElseThrow();
        for (String invalid : List.of("{}", "{\"stokMinimum\":null}", "{\"stokMinimum\":-0.01}",
                "{\"stokMinimum\":1e400}")) {
            mockMvc.perform(minimum("ADMIN", before.getId(), invalid)).andExpect(status().isBadRequest());
        }
        mockMvc.perform(minimum("ADMIN", "BHN9999", "{\"stokMinimum\":12}")).andExpect(status().isNotFound());
        mockMvc.perform(minimum("ADMIN", before.getId(), "{\"stokMinimum\":7,\"nama\":\"Nama Lain\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data[0].stokMinimum").value(7));
        BahanBaku after = bahanRepository.findById(before.getId()).orElseThrow();
        assertEquals(before.getNama(), after.getNama());
        assertEquals(before.getKategori(), after.getKategori());
        assertEquals(before.getStatus(), after.getStatus());
        assertEquals(before.getSatuan(), after.getSatuan());
        assertEquals(before.getCreatedAt(), after.getCreatedAt());
        assertEquals(before.getUpdatedAt(), after.getUpdatedAt());
        assertEquals(before.getUpdatedAtMbg1(), after.getUpdatedAtMbg1());

        for (String path : List.of(DAPUR, BAHAN)) {
            mockMvc.perform(get(path).contextPath("/api")).andExpect(status().isUnauthorized());
            mockMvc.perform(auth(get(path), "AHLI_GIZI", "DPR0001")).andExpect(status().isForbidden());
            mockMvc.perform(post(path + "/sinkron").contextPath("/api")).andExpect(status().isUnauthorized());
            mockMvc.perform(auth(post(path + "/sinkron"), "KEPALA_SPPG", "DPR0001"))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.message").value("Anda tidak memiliki akses ke resource ini."));
        }
        mockMvc.perform(put(BAHAN + "/BHN0001/stok-minimum").contextPath("/api"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Unauthorized. silakan login terlebih dahulu"));
        mockMvc.perform(minimum("PETUGAS_SPPG", before.getId(), "{}")).andExpect(status().isForbidden());
        assertTrue(REQUESTS.isEmpty());
    }
}
