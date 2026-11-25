package apap.ti._6.simbg_2406495911_be.controllers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import apap.ti._6.simbg_2406495911_be.dto.requests.batchpersediaan.KeluarkanPersediaanRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.pesananpembelian.CreatePesananRequest;
import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;
import apap.ti._6.simbg_2406495911_be.enums.pesananpembelian.StatusPesanan;
import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;
import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.models.DetailPesananPembelian;
import apap.ti._6.simbg_2406495911_be.models.PenerimaanBarang;
import apap.ti._6.simbg_2406495911_be.models.PesananPembelian;
import apap.ti._6.simbg_2406495911_be.support.SimbgIntegrationTestSupport;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;

import java.time.LocalDate;
import java.util.List;

@Tag("integration")
class HomeControllerIntegrationTests extends SimbgIntegrationTestSupport {
    @Test
    void homeEndpointReturnsRequiredStatisticsAndJakartaOffset() throws Exception {
        mockMvc.perform(get("/").header(HttpHeaders.AUTHORIZATION, adminAuthorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(
                        jsonPath("$.timestamp")
                                .value(org.hamcrest.Matchers.containsString("+07:00")))
                .andExpect(jsonPath("$.data[0].jumlahPemasokAktif").isNumber())
                .andExpect(jsonPath("$.data[0].jumlahPesananBerjalan").isNumber())
                .andExpect(jsonPath("$.data[0].jumlahPenerimaanHariIni").isNumber())
                .andExpect(jsonPath("$.data[0].jumlahBatchMendekatiKadaluarsa").isNumber())
                .andExpect(jsonPath("$.data[0].jumlahBatchKadaluarsa").isNumber());
    }

    @Test
    void berandaCountsOnlyRelevantRecordsAndRespectsKitchenScope() throws Exception {
        LocalDate today = LocalDate.now();
        Dapur dapurLain = dapurRepository.save(Dapur.builder()
                .id("DPR0002").nama("SPPG Lain").lokasi("Depok").status(Status.AKTIF).build());
        PesananPembelian pesanan = createPesanan(10, 10);
        createPesanan(10, 10);
        createPesanan(10, 10).setStatus(StatusPesanan.DITUTUP);
        createPesanan(10, 10).setStatus(StatusPesanan.SELESAI);
        CreatePesananRequest requestDapurLain = basePesananRequest(
                List.of(detail(beras.getId(), 10, 100), detail(telur.getId(), 10, 100)));
        requestDapurLain.setDapurId(dapurLain.getId());
        PesananPembelian pesananDapurLain = pesananPembelianService.createPesanan(requestDapurLain);

        DetailPesananPembelian detail = getDetails(pesanan).getFirst();
        receive(pesanan, today.atStartOfDay(),
                List.of(received(detail, 1, today.plusDays(7))));
        receive(pesanan, today.minusDays(1).atTime(23, 59),
                List.of(received(detail, 1, today)));
        BatchPersediaan habis = receiveStockBatch(pesanan, detail, 1, today);
        batchPersediaanService.keluarkanStokKadaluarsa(habis.getId(),
                KeluarkanPersediaanRequest.builder().jumlahKeluar(1).build());
        List<DetailPesananPembelian> detailDapurLain = getDetails(pesananDapurLain);
        receive(pesananDapurLain, today.atStartOfDay(), List.of(
                received(detailDapurLain.getFirst(), 1, today),
                received(detailDapurLain.getLast(), 1, today.plusDays(1))));
        penerimaanBarangRepository.save(PenerimaanBarang.builder()
                .id("RCV9999").pesanan(pesanan).tanggalTerima(today.plusDays(1).atStartOfDay()).build());

        savePemakaianForBeranda("PMK9001", dapur, StatusPemakaian.DRAFT);
        savePemakaianForBeranda("PMK9002", dapur, StatusPemakaian.DIKONFIRMASI);
        savePemakaianForBeranda("PMK9003", dapurLain, StatusPemakaian.DRAFT);
        savePemakaianForBeranda("PMK9004", dapurLain, StatusPemakaian.DRAFT);

        for (String role : List.of("ADMIN", "KOORDINATOR_BGN", "KEPALA_SPPG", "PETUGAS_SPPG")) {
            boolean scoped = role.equals("KEPALA_SPPG") || role.equals("PETUGAS_SPPG");
            mockMvc.perform(get("/api/beranda").contextPath("/api")
                            .header(HttpHeaders.AUTHORIZATION, authorization(role, dapur.getId()))
                            .param("dapurId", dapurLain.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value(200))
                    .andExpect(jsonPath("$.message").value("Success"))
                    .andExpect(jsonPath("$.data[0].jumlahPemasokAktif").value(1))
                    .andExpect(jsonPath("$.data[0].jumlahPesananBerjalan").value(scoped ? 2 : 3))
                    .andExpect(jsonPath("$.data[0].jumlahPenerimaanHariIni").value(scoped ? 1 : 2))
                    .andExpect(jsonPath("$.data[0].jumlahBatchMendekatiKedaluwarsa").value(scoped ? 1 : 2))
                    .andExpect(jsonPath("$.data[0].jumlahBatchKedaluwarsa").value(scoped ? 1 : 2))
                    .andExpect(jsonPath("$.data[0].jumlahPemakaianDraft").value(scoped ? 1 : 3));
        }
    }

    @Test
    void berandaReturnsZerosWhenNoDataMatches() throws Exception {
        pemasok.setStatus(Status.TIDAK_AKTIF);

        mockMvc.perform(get("/api/beranda").contextPath("/api")
                        .header(HttpHeaders.AUTHORIZATION, adminAuthorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].jumlahPemasokAktif").value(0))
                .andExpect(jsonPath("$.data[0].jumlahPesananBerjalan").value(0))
                .andExpect(jsonPath("$.data[0].jumlahPenerimaanHariIni").value(0))
                .andExpect(jsonPath("$.data[0].jumlahBatchMendekatiKedaluwarsa").value(0))
                .andExpect(jsonPath("$.data[0].jumlahBatchKedaluwarsa").value(0))
                .andExpect(jsonPath("$.data[0].jumlahPemakaianDraft").value(0));
    }

    @Test
    void berandaRejectsUnauthorizedAndForbiddenRequests() throws Exception {
        mockMvc.perform(get("/api/beranda").contextPath("/api"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Unauthorized. silakan login terlebih dahulu"));
        mockMvc.perform(get("/api/beranda").contextPath("/api")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer invalid"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Unauthorized. silakan login terlebih dahulu"));
        for (String token : List.of(
                authorization("AHLI_GIZI", dapur.getId()), authorization("OPERATOR_SEKOLAH", null),
                authorization("KEPALA_SPPG", null), authorization("PETUGAS_SPPG", null))) {
            mockMvc.perform(get("/api/beranda").contextPath("/api").header(HttpHeaders.AUTHORIZATION, token))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.message").value("Anda tidak memiliki akses ke resource ini."));
        }
    }
}
