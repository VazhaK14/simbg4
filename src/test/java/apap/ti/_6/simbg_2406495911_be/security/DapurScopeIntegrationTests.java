package apap.ti._6.simbg_2406495911_be.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import apap.ti._6.simbg_2406495911_be.dto.requests.pesananpembelian.CreatePesananRequest;
import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.models.PesananPembelian;
import apap.ti._6.simbg_2406495911_be.support.SimbgIntegrationTestSupport;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletResponse;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Tag("integration")
class DapurScopeIntegrationTests extends SimbgIntegrationTestSupport {
    @Test
    void scopesOrdersAndRelatedDataToTheJwtKitchen() throws Exception {
        String kitchenTwo = "DPR0002";
        dapurRepository.save(Dapur.builder().id(kitchenTwo).nama("SPPG Lain")
                .lokasi("Depok").status(Status.AKTIF).build());
        String petugas = authorization("PETUGAS_SPPG", dapur.getId());
        String otherPetugas = authorization("PETUGAS_SPPG", kitchenTwo);
        CreatePesananRequest request = basePesananRequest(List.of(detail(beras.getId(), 10, 100)));
        request.setDapurId(null);
        mockMvc.perform(post("/pesanan/create").header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                        .contentType("application/json").content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/pesanan/create").header(HttpHeaders.AUTHORIZATION, petugas)
                        .contentType("application/json").content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data[0].dapur.id").value(dapur.getId()));
        request.setDapurId(kitchenTwo);
        mockMvc.perform(post("/pesanan/create").header(HttpHeaders.AUTHORIZATION, petugas)
                        .contentType("application/json").content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data[0].dapur.id").value(dapur.getId()));
        MockHttpServletResponse orderResponse = mockMvc.perform(post("/pesanan/create")
                        .header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                        .contentType("application/json").content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data[0].dapur.id").value(kitchenTwo))
                .andReturn().getResponse();
        String otherOrderId = objectMapper.readTree(orderResponse.getContentAsString())
                .path("data").get(0).path("id").asText();

        PesananPembelian otherOrder = pesananPembelianService.findById(otherOrderId);
        receive(otherOrder, LocalDateTime.now().minusSeconds(1),
                List.of(received(getDetails(otherOrder).getFirst(), 2, LocalDate.now().plusDays(1))));
        String otherReceiptId = penerimaanBarangService.findAllByPesananId(otherOrderId).getFirst().getId();
        String otherBatchId = batchPersediaanRepository.findAllByDapurId(kitchenTwo).getFirst().getId();

        mockMvc.perform(get("/pesanan").header(HttpHeaders.AUTHORIZATION, petugas))
                .andExpect(jsonPath("$.data.length()").value(2));
        for (String path : List.of("/pesanan?dapurId=" + kitchenTwo, "/penerimaan", "/persediaan",
                "/persediaan/masa-simpan", "/mutasi")) {
            mockMvc.perform(get(path).header(HttpHeaders.AUTHORIZATION, petugas))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data").isEmpty());
        }
        mockMvc.perform(get("/pesanan/pemasok/{id}", pemasok.getId())
                        .header(HttpHeaders.AUTHORIZATION, petugas))
                .andExpect(jsonPath("$.data.length()").value(2));
        for (String token : List.of(adminAuthorization, authorization("KOORDINATOR_BGN", null))) {
            mockMvc.perform(get("/pemasok/{id}", pemasok.getId()).header(HttpHeaders.AUTHORIZATION, token))
                    .andExpect(jsonPath("$.data[0].historiPesanan.length()").value(3));
        }
        for (String token : List.of(petugas, authorization("KEPALA_SPPG", dapur.getId()))) {
            mockMvc.perform(get("/pemasok/{id}", pemasok.getId()).header(HttpHeaders.AUTHORIZATION, token))
                    .andExpect(jsonPath("$.data[0].historiPesanan.length()").value(2))
                    .andExpect(jsonPath("$.data[0].historiPesanan[0].dapur.id").value(dapur.getId()));
        }
        mockMvc.perform(get("/pemasok/{id}", pemasok.getId()).header(HttpHeaders.AUTHORIZATION, otherPetugas))
                .andExpect(jsonPath("$.data[0].historiPesanan.length()").value(1))
                .andExpect(jsonPath("$.data[0].historiPesanan[0].id").value(otherOrderId))
                .andExpect(jsonPath("$.data[0].historiPesanan[0].dapur.nama").value("SPPG Lain"))
                .andExpect(jsonPath("$.data[0].historiPesanan[0].tanggalPesan").isString())
                .andExpect(jsonPath("$.data[0].historiPesanan[0].totalPesanan").value(1000))
                .andExpect(jsonPath("$.data[0].historiPesanan[0].status").value("SEBAGIAN_DITERIMA"));
        for (String path : List.of("/pesanan/" + otherOrderId, "/penerimaan/" + otherReceiptId,
                "/penerimaan/pesanan/" + otherOrderId, "/persediaan/" + kitchenTwo + "/" + beras.getId(),
                "/persediaan/batch/" + otherBatchId + "/expired")) {
            mockMvc.perform(get(path).header(HttpHeaders.AUTHORIZATION, petugas))
                    .andExpect(status().isForbidden());
        }
        mockMvc.perform(delete("/pesanan/{id}/cancel", otherOrderId)
                        .header(HttpHeaders.AUTHORIZATION, petugas))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/pesanan/{id}", otherOrderId).header(HttpHeaders.AUTHORIZATION, otherPetugas))
                .andExpect(status().isOk());
        mockMvc.perform(get("/").header(HttpHeaders.AUTHORIZATION, petugas))
                .andExpect(jsonPath("$.data[0].jumlahPesananBerjalan").value(2))
                .andExpect(jsonPath("$.data[0].jumlahPemasokAktif").value(1));
        mockMvc.perform(get("/").header(HttpHeaders.AUTHORIZATION, otherPetugas))
                .andExpect(jsonPath("$.data[0].jumlahPesananBerjalan").value(1))
                .andExpect(jsonPath("$.data[0].jumlahPemasokAktif").value(1));
    }
}
