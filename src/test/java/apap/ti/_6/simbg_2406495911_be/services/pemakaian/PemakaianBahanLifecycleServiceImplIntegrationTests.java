package apap.ti._6.simbg_2406495911_be.services.pemakaian;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import apap.ti._6.simbg_2406495911_be.enums.batchpersediaan.StatusMasaSimpan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Alasan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Jenis;
import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;
import apap.ti._6.simbg_2406495911_be.models.PemakaianBahan;
import apap.ti._6.simbg_2406495911_be.support.PemakaianBahanIntegrationTestSupport;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;
import java.util.List;

@Tag("integration")
class PemakaianBahanLifecycleServiceImplIntegrationTests extends PemakaianBahanIntegrationTestSupport {
    @Test
    void detailUsesStoredDataAndRecalculatesStockWithKitchenScope() throws Exception {
        PemakaianBahan draft = savePemakaian("PMK9101", DAPUR, StatusPemakaian.DRAFT);
        saveDetail("DPM9101", draft, "BAH0001", 5);
        saveDetail("DPM9102", draft, "BAH0002", 12);
        mutasiStokService.createMutasiStok(
                "BAT0002", Jenis.KELUAR, 2, Alasan.PENYESUAIAN, null, "Uji stok terbaru");

        for (String role : List.of("ADMIN", "KOORDINATOR_BGN", "KEPALA_SPPG", "PETUGAS_SPPG", "AHLI_GIZI")) {
            mockMvc.perform(detailRequest(draft.getId(), role, DAPUR))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data[0].id").value(draft.getId()))
                    .andExpect(jsonPath("$.data[0].namaMenu").value("Menu Uji"))
                    .andExpect(jsonPath("$.data[0].namaPembuat").value("Pembuat"))
                    .andExpect(jsonPath("$.data[0].createdAt").exists())
                    .andExpect(jsonPath("$.data[0].detail[0].jumlahKebutuhan").value(5))
                    .andExpect(jsonPath("$.data[0].detail[0].jumlahDipakai").value(0))
                    .andExpect(jsonPath("$.data[0].detail[0].satuan").value("KG"))
                    .andExpect(jsonPath("$.data[0].detail[0].stokLayak").value(0))
                    .andExpect(jsonPath("$.data[0].detail[0].kekurangan").value(5))
                    .andExpect(jsonPath("$.data[0].detail[1].stokLayak").value(8))
                    .andExpect(jsonPath("$.data[0].detail[1].kekurangan").value(4))
                    .andExpect(jsonPath("$.data[0].mutasiStok").doesNotExist());
        }
        mockMvc.perform(detailRequest(draft.getId(), "AHLI_GIZI", DAPUR_LAIN))
                .andExpect(status().isForbidden());
        mockMvc.perform(detailRequest("PMK9999", "ADMIN", null)).andExpect(status().isNotFound());
    }

    @Test
    void confirmationUsesFefoAndPersistsEachMutationWithItsDetailReference() throws Exception {
        LocalDate today = LocalDate.now();
        saveBatch("BAT9102", today.plusDays(1), today.minusDays(2), 1.25);
        saveBatch("BAT9101", today.plusDays(1), today.minusDays(1), 2.5);
        saveBatch("BAT9103", today.plusDays(8), today.minusDays(3), 5);
        saveBatch("BAT9104", today.plusDays(1), today.minusDays(4), 0);
        PemakaianBahan draft = savePemakaian("PMK9101", DAPUR, StatusPemakaian.DRAFT);
        saveDetail("DPM9101", draft, "BAH0001", 3);
        saveDetail("DPM9102", draft, "BAH0002", 2);
        long originalMutasi = mutasiRepository.count();

        mockMvc.perform(konfirmasi(draft.getId(), "PETUGAS_SPPG", DAPUR)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"detail\":[{\"id\":\"DPM9101\",\"jumlahDipakai\":4}]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].status").value("DIKONFIRMASI"))
                .andExpect(jsonPath("$.data[0].namaPengonfirmasi").value("Pengguna Uji"))
                .andExpect(jsonPath("$.data[0].dikonfirmasiOleh").value("akun-uji"))
                .andExpect(jsonPath("$.data[0].dikonfirmasiAt").exists())
                .andExpect(jsonPath("$.data[0].detail[*].jumlahDipakai").value(contains(4.0, 2.0)))
                .andExpect(jsonPath("$.data[0].mutasiStok[*].batchId").value(contains(
                        "BAT9102", "BAT9101", "BAT9103", "BAT0002")))
                .andExpect(jsonPath("$.data[0].mutasiStok[*].referensiId").value(contains(
                        "DPM9101", "DPM9101", "DPM9101", "DPM9102")))
                .andExpect(jsonPath("$.data[0].mutasiStok[0].jumlah").value(1.25))
                .andExpect(jsonPath("$.data[0].mutasiStok[0].alasan").value("PEMAKAIAN"))
                .andExpect(jsonPath("$.data[0].mutasiStok[0].jenis").value("KELUAR"))
                .andExpect(jsonPath("$.data[0].mutasiStok[0].namaPelaku").value("Pengguna Uji"));

        entityManager.clear();
        assertEquals(10, batchRepository.findById("BAT0001").orElseThrow().getStokTersedia());
        assertEquals(0, batchRepository.findById("BAT9104").orElseThrow().getStokTersedia());
        assertEquals(StatusMasaSimpan.HABIS, batchRepository.findById("BAT9102").orElseThrow().getStatusMasaSimpan());
        assertEquals(4.75, batchRepository.findById("BAT9103").orElseThrow().getStokTersedia());
        assertEquals(originalMutasi + 4, mutasiRepository.count());

        mockMvc.perform(post("/api/mutasi/adjustment").contextPath("/api")
                        .header(HttpHeaders.AUTHORIZATION, authorization("PETUGAS_SPPG", DAPUR))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"dapurId":"DPR0001","bahanBakuId":"BAH0002","batchId":"BAT0002",
                                 "jenis":"MASUK","jumlah":1,"keterangan":"Koreksi stok setelah konfirmasi"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data[0].alasan").value("PENYESUAIAN"))
                .andExpect(jsonPath("$.data[0].stokSesudah").value(9));
        mockMvc.perform(detailRequest(draft.getId(), "ADMIN", null))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].status").value("DIKONFIRMASI"))
                .andExpect(jsonPath("$.data[0].detail[1].stokLayak").value(9))
                .andExpect(jsonPath("$.data[0].mutasiStok.length()").value(4))
                .andExpect(jsonPath("$.data[0].mutasiStok[0].kodeBatch").value("BAT9102"))
                .andExpect(jsonPath("$.data[0].mutasiStok[0].tanggalKedaluwarsa")
                        .value(today.plusDays(1).toString()));
        mockMvc.perform(konfirmasi(draft.getId(), "ADMIN", null)).andExpect(status().isConflict());
        mockMvc.perform(batalkan(draft.getId(), "Koreksi", "ADMIN", null)).andExpect(status().isConflict());
        mockMvc.perform(get("/api/mutasi").contextPath("/api")
                        .param("alasan", "PEMAKAIAN").header(HttpHeaders.AUTHORIZATION, authorization("PETUGAS_SPPG", DAPUR)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(4))
                .andExpect(jsonPath("$.data[0].pemakaianId").value(draft.getId()));
        mockMvc.perform(get("/api/mutasi").contextPath("/api")
                        .param("alasan", "PENYESUAIAN").header(HttpHeaders.AUTHORIZATION, authorization("PETUGAS_SPPG", DAPUR)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].pemakaianId").doesNotExist());
        mockMvc.perform(get("/api/mutasi").contextPath("/api")
                        .param("alasan", "PEMAKAIAN").header(HttpHeaders.AUTHORIZATION, authorization("PETUGAS_SPPG", DAPUR_LAIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isEmpty());
        mockMvc.perform(get("/api/persediaan/{dapur}/{bahan}", DAPUR, "BAH0001").contextPath("/api")
                        .header(HttpHeaders.AUTHORIZATION, authorization("AHLI_GIZI", DAPUR)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].historiMutasi[?(@.alasan == 'PEMAKAIAN')]").isNotEmpty())
                .andExpect(jsonPath("$.data[0].historiMutasi[?(@.alasan == 'PEMAKAIAN')].pemakaianId",
                        everyItem(is(draft.getId()))));

        assertEquals(originalMutasi + 5, mutasiRepository.count());
    }

    @Test
    void shortageReportsEveryDeficientIngredientAndLeavesAllStockAndUsageIntact() throws Exception {
        PemakaianBahan draft = savePemakaian("PMK9101", DAPUR, StatusPemakaian.DRAFT);
        saveDetail("DPM9101", draft, "BAH0003", 2);
        saveDetail("DPM9102", draft, "BAH0001", 5);
        saveDetail("DPM9103", draft, "BAH0002", 12);
        long originalMutasi = mutasiRepository.count();

        mockMvc.perform(konfirmasi(draft.getId(), "ADMIN", null))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.data[*].bahanBakuId").value(contains("BAH0001", "BAH0002")))
                .andExpect(jsonPath("$.data[0].dibutuhkan").value(5))
                .andExpect(jsonPath("$.data[0].stokLayak").value(0))
                .andExpect(jsonPath("$.data[0].kurang").value(5))
                .andExpect(jsonPath("$.data[1].dibutuhkan").value(12))
                .andExpect(jsonPath("$.data[1].stokLayak").value(10))
                .andExpect(jsonPath("$.data[1].kurang").value(2));

        assertEquals(originalMutasi, mutasiRepository.count());
        assertEquals(10, batchRepository.findById("BAT0003").orElseThrow().getStokTersedia());
        assertEquals(StatusPemakaian.DRAFT, pemakaianRepository.findById(draft.getId()).orElseThrow().getStatus());
        assertEquals(0, detailRepository.findById("DPM9101").orElseThrow().getJumlahDipakai());
    }

    @Test
    void validatesConfirmationPayloadAndDefaultsToRequirementWhenBodyIsOmitted() throws Exception {
        PemakaianBahan draft = savePemakaian("PMK9101", DAPUR, StatusPemakaian.DRAFT);
        saveDetail("DPM9101", draft, "BAH0002", 2);
        PemakaianBahan other = savePemakaian("PMK9102", DAPUR, StatusPemakaian.DRAFT);
        saveDetail("DPM9102", other, "BAH0002", 2);

        for (String detail : List.of(
                "{\"id\":\"DPM9102\",\"jumlahDipakai\":1}",
                "{\"id\":\"DPM9101\",\"jumlahDipakai\":0}",
                "{\"id\":\"DPM9101\"}",
                "null",
                "{\"id\":\"DPM9101\",\"jumlahDipakai\":1},{\"id\":\"DPM9101\",\"jumlahDipakai\":2}")) {
            mockMvc.perform(konfirmasi(draft.getId(), "ADMIN", null)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"detail\":[" + detail + "]}"))
                    .andExpect(status().isBadRequest());
        }
        mockMvc.perform(konfirmasi(draft.getId(), "ADMIN", null))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].detail[0].jumlahDipakai").value(2));
    }

    @Test
    void cancellationIsFinalAuditedAndDoesNotChangeStock() throws Exception {
        PemakaianBahan draft = savePemakaian("PMK9101", DAPUR, StatusPemakaian.DRAFT);
        saveDetail("DPM9101", draft, "BAH0002", 2);
        long originalMutasi = mutasiRepository.count();

        mockMvc.perform(batalkan(draft.getId(), "  ", "ADMIN", null)).andExpect(status().isBadRequest());
        mockMvc.perform(batalkan(draft.getId(), "Ubah menu", "PETUGAS_SPPG", DAPUR_LAIN))
                .andExpect(status().isForbidden());
        mockMvc.perform(batalkan("PMK9999", "Ubah menu", "ADMIN", null)).andExpect(status().isNotFound());
        mockMvc.perform(batalkan(draft.getId(), "Ubah menu", "PETUGAS_SPPG", DAPUR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].status").value("DIBATALKAN"))
                .andExpect(jsonPath("$.data[0].alasanPembatalan").value("Ubah menu"))
                .andExpect(jsonPath("$.data[0].dikonfirmasiOleh").value("akun-uji"))
                .andExpect(jsonPath("$.data[0].namaPengonfirmasi").value("Pengguna Uji"))
                .andExpect(jsonPath("$.data[0].dikonfirmasiAt").exists());
        entityManager.clear();
        mockMvc.perform(detailRequest(draft.getId(), "KEPALA_SPPG", DAPUR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].alasanPembatalan").value("Ubah menu"))
                .andExpect(jsonPath("$.data[0].mutasiStok").doesNotExist());
        mockMvc.perform(konfirmasi(draft.getId(), "ADMIN", null)).andExpect(status().isConflict());
        mockMvc.perform(batalkan(draft.getId(), "Ulang", "ADMIN", null)).andExpect(status().isConflict());
        assertEquals(originalMutasi, mutasiRepository.count());
        assertEquals(10, batchRepository.findById("BAT0002").orElseThrow().getStokTersedia());
    }

    @Test
    void endpointsRejectMissingJwtForbiddenRolesAndCrossKitchenWrites() throws Exception {
        PemakaianBahan draft = savePemakaian("PMK9101", DAPUR, StatusPemakaian.DRAFT);
        for (MockHttpServletRequestBuilder request : List.of(
                get(PEMAKAIAN + "/PMK9101"), put(PEMAKAIAN + "/PMK9101/konfirmasi"), put(PEMAKAIAN + "/batalkan"))) {
            mockMvc.perform(request.contextPath("/api"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value("Unauthorized. silakan login terlebih dahulu"));
            mockMvc.perform(request.header(HttpHeaders.AUTHORIZATION, "Bearer token-tidak-valid"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value("Unauthorized. silakan login terlebih dahulu"));
        }
        mockMvc.perform(detailRequest(draft.getId(), "OPERATOR_SEKOLAH", null))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Anda tidak memiliki akses ke resource ini."));
        for (String role : List.of("KEPALA_SPPG", "KOORDINATOR_BGN", "AHLI_GIZI", "OPERATOR_SEKOLAH")) {
            mockMvc.perform(konfirmasi(draft.getId(), role, DAPUR))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.message").value("Anda tidak memiliki akses ke resource ini."));
            mockMvc.perform(batalkan(draft.getId(), "", role, DAPUR))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.message").value("Anda tidak memiliki akses ke resource ini."));
        }
        mockMvc.perform(konfirmasi(draft.getId(), "PETUGAS_SPPG", DAPUR_LAIN)).andExpect(status().isForbidden());
        mockMvc.perform(konfirmasi("PMK9999", "ADMIN", null)).andExpect(status().isNotFound());
    }
}
