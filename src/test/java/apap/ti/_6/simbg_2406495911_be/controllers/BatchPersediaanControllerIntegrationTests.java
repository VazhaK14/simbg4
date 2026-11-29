package apap.ti._6.simbg_2406495911_be.controllers;

import static apap.ti._6.simbg_2406495911_be.support.InventoryTestRequests.adjustment;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import apap.ti._6.simbg_2406495911_be.enums.batchpersediaan.StatusMasaSimpan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Alasan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Jenis;
import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;
import apap.ti._6.simbg_2406495911_be.models.DetailPesananPembelian;
import apap.ti._6.simbg_2406495911_be.models.MutasiStok;
import apap.ti._6.simbg_2406495911_be.models.PesananPembelian;
import apap.ti._6.simbg_2406495911_be.support.SimbgIntegrationTestSupport;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;
import java.util.List;

@Tag("integration")
class BatchPersediaanControllerIntegrationTests extends SimbgIntegrationTestSupport {
    @Test
    void inventoryShowsFefoExactUsableStockAndTheBacklogRoleMatrix() throws Exception {
        LocalDate today = LocalDate.now();
        PesananPembelian order = pesananPembelianService.createPesanan(
                basePesananRequest(List.of(detail(beras.getId(), 10, 100))));
        DetailPesananPembelian detail = getDetails(order).getFirst();
        BatchPersediaan safe = receiveStockBatch(order, detail, 0.2, today.plusDays(8));
        BatchPersediaan near = receiveStockBatch(order, detail, 0.1, today.plusDays(7));
        BatchPersediaan expired = receiveStockBatch(order, detail, 2, today);
        BatchPersediaan earlierExpired = receiveStockBatch(order, detail, 1, today.minusDays(1));
        BatchPersediaan empty = receiveStockBatch(order, detail, 0.5, today.plusDays(3));
        mutasiStokService.createPenyesuaianStok(
                adjustment(empty, Jenis.KELUAR, 0.5, "Koreksi stok fisik"));
        beras.setStokMinimum(0.3);

        String path = "/api/persediaan";
        String detailPath = path + "/" + dapur.getId() + "/" + beras.getId();
        List<MockHttpServletRequestBuilder> endpoints = List.of(get(path), get(detailPath), get(path + "/masa-simpan"),
                get("/api/mutasi"), post("/api/mutasi/adjustment"), put(path + "/batch/{id}/expired", expired.getId()));
        for (MockHttpServletRequestBuilder request : endpoints) {
            mockMvc.perform(request.contextPath("/api"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value("Unauthorized. silakan login terlebih dahulu"));
        }

        for (String role : List.of("ADMIN", "KOORDINATOR_BGN", "KEPALA_SPPG", "PETUGAS_SPPG", "AHLI_GIZI")) {
            String token = authorization(role, dapur.getId());
            mockMvc.perform(get(path).contextPath("/api").header(HttpHeaders.AUTHORIZATION, token)
                            .param("dapurId", dapur.getId()).param("kategori", beras.getKategori())
                            .param("kondisi", "STOK_RENDAH"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data[0].namaBahan").value(beras.getNama()))
                    .andExpect(jsonPath("$.data[0].namaDapur").value(dapur.getNama()))
                    .andExpect(jsonPath("$.data[0].satuan").value(beras.getSatuan().name()))
                    .andExpect(jsonPath("$.data[0].stokMinimum").value(0.3))
                    .andExpect(jsonPath("$.data[0].totalStokTersedia").value(0.3))
                    .andExpect(jsonPath("$.data[0].kondisiStok").value("STOK_RENDAH"));
            mockMvc.perform(get(detailPath).contextPath("/api").header(HttpHeaders.AUTHORIZATION, token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data[0].persediaan.totalStokTersedia").value(0.3))
                    .andExpect(jsonPath("$.data[0].batch[*].id").value(org.hamcrest.Matchers.contains(
                            earlierExpired.getId(), expired.getId(), empty.getId(), near.getId(), safe.getId())))
                    .andExpect(jsonPath("$.data[0].batch[1].tanggalKedaluwarsa").value(today.toString()))
                    .andExpect(jsonPath("$.data[0].batch[1].statusMasaSimpan").value("KEDALUWARSA"))
                    .andExpect(jsonPath("$.data[0].batch[1].stokAwal").value(2))
                    .andExpect(jsonPath("$.data[0].batch[1].stokTersedia").value(2))
                    .andExpect(jsonPath("$.data[0].batch[2].statusMasaSimpan").value("HABIS"))
                    .andExpect(jsonPath("$.data[0].historiMutasi[0].alasan").value("PENYESUAIAN"))
                    .andExpect(jsonPath("$.data[0].historiMutasi[0].namaPelaku").value("SISTEM"));
            if ("AHLI_GIZI".equals(role)) {
                for (String deniedPath : List.of(path + "/masa-simpan", "/api/mutasi")) {
                    mockMvc.perform(get(deniedPath).contextPath("/api").header(HttpHeaders.AUTHORIZATION, token))
                            .andExpect(status().isForbidden())
                            .andExpect(jsonPath("$.message").value("Anda tidak memiliki akses ke resource ini."));
                }
            } else {
                mockMvc.perform(get(path + "/masa-simpan").contextPath("/api").header(HttpHeaders.AUTHORIZATION, token))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.data[*].batchId").value(org.hamcrest.Matchers.contains(
                                earlierExpired.getId(), expired.getId(), near.getId(), safe.getId())))
                        .andExpect(jsonPath("$.data[*].statusMasaSimpan").value(org.hamcrest.Matchers.contains(
                                "KEDALUWARSA", "KEDALUWARSA", "MENDEKATI_KEDALUWARSA", "AMAN")))
                        .andExpect(jsonPath("$.data[1].sisaHari").value(0))
                        .andExpect(jsonPath("$.data[2].tanggalKedaluwarsa").value(today.plusDays(7).toString()))
                        .andExpect(jsonPath("$.data[2].sisaHari").value(7));
            }
        }
        String outside = authorization("PETUGAS_SPPG", "DPR-LAIN");
        mockMvc.perform(get(path).contextPath("/api").header(HttpHeaders.AUTHORIZATION, outside)
                        .param("dapurId", dapur.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data").isEmpty());
        mockMvc.perform(get(path + "/masa-simpan").contextPath("/api").header(HttpHeaders.AUTHORIZATION, outside))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data").isEmpty());
        mockMvc.perform(get(detailPath).contextPath("/api").header(HttpHeaders.AUTHORIZATION, outside))
                .andExpect(status().isForbidden());
        mockMvc.perform(get(path + "/{dapurId}/{bahanId}", dapur.getId(), telur.getId())
                        .contextPath("/api").header(HttpHeaders.AUTHORIZATION, adminAuthorization))
                .andExpect(status().isNotFound());

        entityManager.flush();
        mockMvc.perform(get(path).contextPath("/api").header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                        .param("page", "1").param("kondisi", "STOK_RENDAH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalItems").value(1))
                .andExpect(jsonPath("$.data.items[0].totalStokTersedia").value(0.3))
                .andExpect(jsonPath("$.data.items[0].kondisiStok").value("STOK_RENDAH"));
        mockMvc.perform(get(path).contextPath("/api").header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                        .param("page", "2").param("kondisi", "STOK_RENDAH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalItems").value(1))
                .andExpect(jsonPath("$.data.items").isEmpty());
        mockMvc.perform(get(path + "/filter-options").contextPath("/api")
                        .header(HttpHeaders.AUTHORIZATION, adminAuthorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].dapur[0].id").value(dapur.getId()))
                .andExpect(jsonPath("$.data[0].kategori[0]").value(beras.getKategori()));
        mockMvc.perform(get(path + "/filter-options").contextPath("/api").header(HttpHeaders.AUTHORIZATION, outside))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].dapur").isEmpty())
                .andExpect(jsonPath("$.data[0].kategori").isEmpty());
        mockMvc.perform(get(path + "/masa-simpan").contextPath("/api")
                        .header(HttpHeaders.AUTHORIZATION, adminAuthorization).param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalItems").value(4))
                .andExpect(jsonPath("$.data.items[0].batchId").value(earlierExpired.getId()));

        for (String resource : List.of("bahan", "pemasok", "pesanan", "penerimaan", "mutasi", "pemakaian")) {
            mockMvc.perform(get("/api/" + resource).contextPath("/api")
                            .header(HttpHeaders.AUTHORIZATION, adminAuthorization).param("page", "1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.pageSize").value(10))
                    .andExpect(jsonPath("$.data.items").isArray());
        }

        expired.setStatusMasaSimpan(StatusMasaSimpan.AMAN);
        entityManager.flush();
        String expiredId = expired.getId();
        batchPersediaanRepository.updateStatusMasaSimpan(today, today.plusDays(7),
                StatusMasaSimpan.HABIS, StatusMasaSimpan.KADALUWARSA,
                StatusMasaSimpan.MENDEKATI_KADALUWARSA, StatusMasaSimpan.AMAN);
        entityManager.clear();
        BatchPersediaan refreshed = batchPersediaanRepository.findById(expiredId).orElseThrow();
        assertEquals(StatusMasaSimpan.KADALUWARSA, refreshed.getStatusMasaSimpan());
        assertEquals(2, refreshed.getStokTersedia());
    }

    @Test
    void expiredStockRemovalDistinguishesValidationConflictAndScope() throws Exception {
        PesananPembelian order = createPesanan(10, 10);
        DetailPesananPembelian detail = getDetails(order).getFirst();
        BatchPersediaan expired = receiveStockBatch(order, detail, 2, LocalDate.now());
        BatchPersediaan safe = receiveStockBatch(order, detail, 1, LocalDate.now().plusDays(8));
        List<String> originalMutationIds = mutasiStokRepository.findAll().stream().map(MutasiStok::getId).toList();
        String path = "/persediaan/batch/{id}/expired";
        String petugas = authorization("PETUGAS_SPPG", dapur.getId());
        String json = "{\"jumlah\":1}";
        mockMvc.perform(put(path, expired.getId())
                        .header(HttpHeaders.AUTHORIZATION, authorization("KEPALA_SPPG", dapur.getId())))
                .andExpect(status().isForbidden());
        mockMvc.perform(put(path, expired.getId()).header(HttpHeaders.AUTHORIZATION, authorization("PETUGAS_SPPG", "DPR-LAIN"))
                        .contentType("application/json").content(json))
                .andExpect(status().isForbidden());
        mockMvc.perform(put(path, "BAT-TIDAK-ADA").header(HttpHeaders.AUTHORIZATION, petugas)
                        .contentType("application/json").content(json))
                .andExpect(status().isNotFound());
        mockMvc.perform(put(path, safe.getId()).header(HttpHeaders.AUTHORIZATION, petugas)
                        .contentType("application/json").content(json))
                .andExpect(status().isConflict());
        for (String invalid : List.of("{\"jumlah\":0}", "{\"jumlah\":3}")) {
            mockMvc.perform(put(path, expired.getId()).header(HttpHeaders.AUTHORIZATION, petugas)
                            .contentType("application/json").content(invalid))
                    .andExpect(status().isBadRequest());
        }

        mockMvc.perform(put(path, expired.getId()).header(HttpHeaders.AUTHORIZATION, petugas)
                        .contentType("application/json").content(json))
                .andExpect(status().isOk());
        mockMvc.perform(get(path, expired.getId()).header(HttpHeaders.AUTHORIZATION, petugas))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].stokTersedia").value(1))
                .andExpect(jsonPath("$.data[0].statusMasaSimpan").value("KEDALUWARSA"));
        mockMvc.perform(put(path, expired.getId()).header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                        .contentType("application/json").content("{\"jumlahKeluar\":1}"))
                .andExpect(status().isOk());
        assertEquals(0, expired.getStokTersedia());
        assertEquals(StatusMasaSimpan.HABIS, expired.getStatusMasaSimpan());
        assertEquals(4, mutasiStokRepository.count());
        for (String originalMutationId : originalMutationIds) {
            assertEquals(Alasan.PENERIMAAN,
                    mutasiStokRepository.findById(originalMutationId).orElseThrow().getAlasan());
        }
        mockMvc.perform(put(path, expired.getId()).header(HttpHeaders.AUTHORIZATION, petugas)
                        .contentType("application/json").content(json))
                .andExpect(status().isConflict());
        mockMvc.perform(get("/mutasi").header(HttpHeaders.AUTHORIZATION, petugas)
                        .param("alasan", "KEDALUWARSA").param("jenis", "KELUAR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].alasan").value("KEDALUWARSA"))
                .andExpect(jsonPath("$.data[0].dilakukanOleh").value("akun-uji"))
                .andExpect(jsonPath("$.data[0].namaPelaku").value("Pengguna Uji"));
    }
}
