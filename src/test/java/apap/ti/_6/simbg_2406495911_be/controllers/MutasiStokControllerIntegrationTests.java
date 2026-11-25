package apap.ti._6.simbg_2406495911_be.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import apap.ti._6.simbg_2406495911_be.enums.batchpersediaan.StatusMasaSimpan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Alasan;
import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;
import apap.ti._6.simbg_2406495911_be.models.DetailPesananPembelian;
import apap.ti._6.simbg_2406495911_be.models.PesananPembelian;
import apap.ti._6.simbg_2406495911_be.support.SimbgIntegrationTestSupport;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Tag("integration")
class MutasiStokControllerIntegrationTests extends SimbgIntegrationTestSupport {
    @Test
    void stockAdjustmentValidatesInputAndFiltersActorHistory() throws Exception {
        PesananPembelian order = createPesanan(10, 10);
        DetailPesananPembelian detail = getDetails(order).getFirst();
        BatchPersediaan batch = receiveStockBatch(order, detail, 0.3, LocalDate.now().plusDays(10));
        String originalMutationId = mutasiStokRepository.findAll().getFirst().getId();
        String petugas = authorization("PETUGAS_SPPG", dapur.getId());
        String path = "/mutasi/adjustment";
        Map<String, Object> adjustment = Map.of("dapurId", dapur.getId(), "bahanBakuId", batch.getBahanBaku().getId(),
                "batchId", batch.getId(), "jenis", "KELUAR", "jumlah", 0.1, "keterangan", "Koreksi fisik");
        String payload = objectMapper.writeValueAsString(adjustment);

        for (String role : List.of("KEPALA_SPPG", "KOORDINATOR_BGN", "AHLI_GIZI", "OPERATOR_SEKOLAH")) {
            mockMvc.perform(post(path).header(HttpHeaders.AUTHORIZATION, authorization(role, dapur.getId())))
                    .andExpect(status().isForbidden());
        }
        mockMvc.perform(post(path).header(HttpHeaders.AUTHORIZATION, authorization("PETUGAS_SPPG", "DPR-LAIN"))
                        .contentType("application/json").content(payload))
                .andExpect(status().isForbidden());
        for (Map<String, ?> change : List.of(Map.of("jumlah", 0), Map.of("keterangan", " "),
                Map.of("bahanBakuId", "BAH-LAIN"), Map.of("batchId", "BAT-TIDAK-ADA"))) {
            Map<String, Object> invalid = new java.util.HashMap<String, Object>(adjustment);
            invalid.putAll(change);
            mockMvc.perform(post(path).header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                            .contentType("application/json").content(objectMapper.writeValueAsString(invalid)))
                    .andExpect(status().isBadRequest());
        }
        Map<String, Object> excessive = new java.util.HashMap<String, Object>(adjustment);
        excessive.put("jumlah", 0.31);
        mockMvc.perform(post(path).header(HttpHeaders.AUTHORIZATION, petugas)
                        .contentType("application/json").content(objectMapper.writeValueAsString(excessive)))
                .andExpect(status().isConflict());

        mockMvc.perform(post(path).header(HttpHeaders.AUTHORIZATION, petugas)
                        .contentType("application/json").content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data[0].alasan").value("PENYESUAIAN"))
                .andExpect(jsonPath("$.data[0].stokSesudah").value(0.2))
                .andExpect(jsonPath("$.data[0].dilakukanOleh").value("akun-uji"))
                .andExpect(jsonPath("$.data[0].namaPelaku").value("Pengguna Uji"));
        Map<String, Object> remaining = new java.util.HashMap<String, Object>(adjustment);
        remaining.put("jumlah", 0.2);
        mockMvc.perform(post(path).header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                        .contentType("application/json").content(objectMapper.writeValueAsString(remaining)))
                .andExpect(status().isCreated());
        assertEquals(0, batch.getStokTersedia());
        assertEquals(StatusMasaSimpan.HABIS, batch.getStatusMasaSimpan());
        assertEquals(3, mutasiStokRepository.count());
        assertEquals(Alasan.PENERIMAAN,
                mutasiStokRepository.findById(originalMutationId).orElseThrow().getAlasan());

        mockMvc.perform(get("/mutasi").header(HttpHeaders.AUTHORIZATION, petugas)
                        .param("dapurId", dapur.getId()).param("bahanBakuId", batch.getBahanBaku().getId())
                        .param("jenis", "KELUAR").param("alasan", "PENYESUAIAN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].batchId").value(batch.getId()))
                .andExpect(jsonPath("$.data[0].namaDapur").value(dapur.getNama()))
                .andExpect(jsonPath("$.data[0].namaBahan").value(batch.getBahanBaku().getNama()))
                .andExpect(jsonPath("$.data[0].tanggalMutasi").isString())
                .andExpect(jsonPath("$.data[0].jumlah").value(0.2))
                .andExpect(jsonPath("$.data[1].jumlah").value(0.1));
        mockMvc.perform(get("/mutasi").header(HttpHeaders.AUTHORIZATION, petugas).param("dapurId", "DPR-LAIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    void mutationHistoryHasNoUpdateOrDeleteEndpoint() throws Exception {
        PesananPembelian order = createPesanan(10, 10);
        DetailPesananPembelian detail = getDetails(order).getFirst();
        BatchPersediaan batch = receiveStockBatch(order, detail, 2, LocalDate.now().plusDays(10));
        String mutationId = mutasiStokRepository.findAll().getFirst().getId();

        mockMvc.perform(put("/mutasi/{id}", mutationId)
                        .header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                        .contentType("application/json").content("{\"jumlah\":1}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/mutasi/{id}", mutationId)
                        .header(HttpHeaders.AUTHORIZATION, adminAuthorization))
                .andExpect(status().isNotFound());

        assertEquals(1, mutasiStokRepository.count());
        assertEquals(2, mutasiStokRepository.findById(mutationId).orElseThrow().getJumlah());
        assertEquals(2, batch.getStokTersedia());
    }
}
