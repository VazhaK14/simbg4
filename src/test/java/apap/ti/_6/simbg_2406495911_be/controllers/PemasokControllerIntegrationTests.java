package apap.ti._6.simbg_2406495911_be.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import apap.ti._6.simbg_2406495911_be.dto.requests.pemasok.CreatePemasokRequest;
import apap.ti._6.simbg_2406495911_be.enums.pesananpembelian.StatusPesanan;
import apap.ti._6.simbg_2406495911_be.models.Pemasok;
import apap.ti._6.simbg_2406495911_be.models.PesananPembelian;
import apap.ti._6.simbg_2406495911_be.support.SimbgIntegrationTestSupport;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Tag("integration")
class PemasokControllerIntegrationTests extends SimbgIntegrationTestSupport {
    @Test
    void createEndpointReturnsActualCreatedStatus() throws Exception {
        CreatePemasokRequest request =
                apap.ti._6.simbg_2406495911_be.dto.requests.pemasok.CreatePemasokRequest.builder()
                        .nama("Pemasok HTTP")
                        .alamat("Jakarta")
                        .telepon("081111111")
                        .email("http@example.com")
                        .build();
        mockMvc.perform(
                        post("/pemasok/create")
                                .header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                                .contentType("application/json")
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.data[0].status").value("AKTIF"));
    }

    @Test
    void supplierEndpointsRequireJwtAndEnforceTheBacklogRoleMatrix() throws Exception {
        String path = "/api/pemasok";
        String id = pemasok.getId();
        String json = """
                {"nama":"Pemasok HTTP","alamat":"Jakarta","telepon":"081111111"}
                """;
        List<MockHttpServletRequestBuilder> writes = List.of(
                post(path + "/create").contentType("application/json").content(json),
                put(path + "/{id}/update", id).contentType("application/json").content(json),
                delete(path + "/{id}/deactivate", id));
        List<MockHttpServletRequestBuilder> reads = List.of(get(path), get(path + "/{id}", id));

        for (MockHttpServletRequestBuilder request : List.of(reads.get(0), reads.get(1), writes.get(0), writes.get(1), writes.get(2))) {
            mockMvc.perform(request.contextPath("/api"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.status").value(401))
                    .andExpect(jsonPath("$.message").value("Unauthorized. silakan login terlebih dahulu"));
        }

        for (String role : List.of("ADMIN", "KOORDINATOR_BGN", "KEPALA_SPPG", "PETUGAS_SPPG",
                "AHLI_GIZI", "OPERATOR_SEKOLAH")) {
            String token = authorization(role, dapur.getId());
            boolean allowed = !List.of("AHLI_GIZI", "OPERATOR_SEKOLAH").contains(role);
            for (MockHttpServletRequestBuilder request : List.of(get(path), get(path + "/{id}", id))) {
                ResultActions result = mockMvc.perform(request.contextPath("/api").header(HttpHeaders.AUTHORIZATION, token))
                        .andExpect(status().is(allowed ? 200 : 403));
                if (!allowed) {
                    result.andExpect(jsonPath("$.message").value("Anda tidak memiliki akses ke resource ini."));
                }
            }
        }

        for (String role : List.of("KOORDINATOR_BGN", "PETUGAS_SPPG", "AHLI_GIZI", "OPERATOR_SEKOLAH")) {
            String token = authorization(role, dapur.getId());
            for (MockHttpServletRequestBuilder request : List.of(
                    post(path + "/create").contentType("application/json").content(json),
                    put(path + "/{id}/update", id).contentType("application/json").content(json),
                    delete(path + "/{id}/deactivate", id))) {
                mockMvc.perform(request.contextPath("/api").header(HttpHeaders.AUTHORIZATION, token))
                        .andExpect(status().isForbidden())
                        .andExpect(jsonPath("$.status").value(403))
                        .andExpect(jsonPath("$.message").value("Anda tidak memiliki akses ke resource ini."));
            }
        }

        String petugas = authorization("PETUGAS_SPPG", dapur.getId());
        mockMvc.perform(post(path + "/create").contextPath("/api").header(HttpHeaders.AUTHORIZATION, petugas))
                .andExpect(status().isForbidden());
        mockMvc.perform(put(path + "/{id}/update", id).contextPath("/api")
                        .header(HttpHeaders.AUTHORIZATION, petugas)
                        .contentType("application/json").content("{"))
                .andExpect(status().isForbidden());
    }

    @Test
    void supplierListSortsAndFiltersWithoutApplyingKitchenScope() throws Exception {
        Pemasok other = pemasokService.addPemasok(CreatePemasokRequest.builder()
                .nama("Koperasi Nusantara").telepon("021123456").alamat("Jakarta").build());
        pemasokService.deactivatePemasok(other.getId());
        String petugas = authorization("PETUGAS_SPPG", dapur.getId());
        mockMvc.perform(get("/pemasok").header(HttpHeaders.AUTHORIZATION, petugas))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].id").value(pemasok.getId()))
                .andExpect(jsonPath("$.data[1].id").value(other.getId()));
        mockMvc.perform(get("/pemasok").header(HttpHeaders.AUTHORIZATION, petugas)
                        .param("search", " NUSANTARA ").param("status", "TIDAK_AKTIF"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].nama").value(other.getNama()))
                .andExpect(jsonPath("$.data[0].alamat").value(other.getAlamat()))
                .andExpect(jsonPath("$.data[0].telepon").value(other.getTelepon()))
                .andExpect(jsonPath("$.data[0].email").value(org.hamcrest.Matchers.nullValue()))
                .andExpect(jsonPath("$.data[0].status").value("TIDAK_AKTIF"));
        mockMvc.perform(get("/pemasok").header(HttpHeaders.AUTHORIZATION, petugas)
                        .param("search", "Nusantara").param("status", "AKTIF"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    void supplierWritesValidateThePayloadAndProtectInactiveSupplierHistory() throws Exception {
        for (String role : List.of("ADMIN", "KEPALA_SPPG")) {
            String token = authorization(role, dapur.getId());
            Map<String, String> valid = Map.of("nama", "Pemasok HTTP", "alamat", "Jakarta", "telepon", "081111111");
            MockHttpServletResponse createResponse = mockMvc.perform(post("/pemasok/create").header(HttpHeaders.AUTHORIZATION, token)
                            .contentType("application/json").content(objectMapper.writeValueAsString(valid)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.data[0].id").value(org.hamcrest.Matchers.matchesPattern("SUP\\d{4}")))
                    .andExpect(jsonPath("$.data[0].status").value("AKTIF"))
                    .andReturn().getResponse();
            String id = objectMapper.readTree(createResponse.getContentAsString()).path("data").get(0).path("id").asText();

            for (Map<String, String> invalid : List.of(
                    Map.of("nama", " ", "alamat", "Jakarta", "telepon", "081111111"),
                    Map.of("nama", "Pemasok HTTP", "alamat", "", "telepon", "081111111"),
                    Map.of("nama", "Pemasok HTTP", "alamat", "Jakarta", "telepon", ""),
                    Map.of("nama", "Pemasok HTTP", "alamat", "Jakarta", "telepon", "081111111", "email", "invalid"))) {
                String json = objectMapper.writeValueAsString(invalid);
                mockMvc.perform(post("/pemasok/create").header(HttpHeaders.AUTHORIZATION, token)
                                .contentType("application/json").content(json))
                        .andExpect(status().isBadRequest());
                mockMvc.perform(put("/pemasok/{id}/update", id).header(HttpHeaders.AUTHORIZATION, token)
                                .contentType("application/json").content(json))
                        .andExpect(status().isBadRequest());
            }

            mockMvc.perform(delete("/pemasok/{id}/deactivate", id).header(HttpHeaders.AUTHORIZATION, token))
                    .andExpect(status().isOk());
            mockMvc.perform(delete("/pemasok/{id}/deactivate", id).header(HttpHeaders.AUTHORIZATION, token))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.status").value(409));
            Map<String, String> update = Map.of("id", id, "nama", "Pemasok Diperbarui",
                    "alamat", "Depok", "telepon", "021123456", "email", "pemasok@example.com");
            mockMvc.perform(put("/pemasok/{id}/update", id).header(HttpHeaders.AUTHORIZATION, token)
                            .contentType("application/json").content(objectMapper.writeValueAsString(update)))
                    .andExpect(status().isOk());
            mockMvc.perform(get("/pemasok/{id}", id).header(HttpHeaders.AUTHORIZATION, token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data[0].pemasok.nama").value("Pemasok Diperbarui"))
                    .andExpect(jsonPath("$.data[0].pemasok.email").value("pemasok@example.com"))
                    .andExpect(jsonPath("$.data[0].pemasok.status").value("TIDAK_AKTIF"));

            String missing = "SUP-TIDAK-ADA";
            mockMvc.perform(get("/pemasok/{id}", missing).header(HttpHeaders.AUTHORIZATION, token))
                    .andExpect(status().isNotFound());
            mockMvc.perform(put("/pemasok/{id}/update", missing).header(HttpHeaders.AUTHORIZATION, token)
                            .contentType("application/json").content(objectMapper.writeValueAsString(valid)))
                    .andExpect(status().isNotFound());
            mockMvc.perform(delete("/pemasok/{id}/deactivate", missing).header(HttpHeaders.AUTHORIZATION, token))
                    .andExpect(status().isNotFound());
            mockMvc.perform(put("/pemasok/{id}/update", missing).header(HttpHeaders.AUTHORIZATION, token)
                            .contentType("application/json").content(objectMapper.writeValueAsString(update)))
                    .andExpect(status().isBadRequest());
        }

        PesananPembelian activeOrder = pesananPembelianService.createPesanan(
                basePesananRequest(List.of(detail(beras.getId(), 10, 100))));
        PesananPembelian partialOrder = pesananPembelianService.createPesanan(
                basePesananRequest(List.of(detail(beras.getId(), 10, 100))));
        mockMvc.perform(delete("/pemasok/{id}/deactivate", pemasok.getId())
                        .header(HttpHeaders.AUTHORIZATION, adminAuthorization))
                .andExpect(status().isOk());
        mockMvc.perform(post("/pesanan/create").header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(basePesananRequest(List.of(detail(beras.getId(), 1, 1))))))
                .andExpect(status().isBadRequest());

        receive(activeOrder, LocalDateTime.now().minusSeconds(1),
                List.of(received(getDetails(activeOrder).getFirst(), 10, LocalDate.now().plusDays(2))));
        receive(partialOrder, LocalDateTime.now().minusSeconds(1),
                List.of(received(getDetails(partialOrder).getFirst(), 5, LocalDate.now().plusDays(2))));
        pesananPembelianService.closePesanan(partialOrder.getId());
        assertEquals(StatusPesanan.SELESAI, activeOrder.getStatus());
        assertEquals(StatusPesanan.DITUTUP, partialOrder.getStatus());
        assertEquals(1, penerimaanBarangService.findAllByPesananId(activeOrder.getId()).size());
        assertEquals(1, penerimaanBarangService.findAllByPesananId(partialOrder.getId()).size());
        mockMvc.perform(get("/pemasok/{id}", pemasok.getId()).header(HttpHeaders.AUTHORIZATION, adminAuthorization))
                .andExpect(jsonPath("$.data[0].historiPesanan.length()").value(2));
    }
}
