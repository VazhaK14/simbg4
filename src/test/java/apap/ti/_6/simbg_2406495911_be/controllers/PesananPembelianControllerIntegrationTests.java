package apap.ti._6.simbg_2406495911_be.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import apap.ti._6.simbg_2406495911_be.dto.requests.pesananpembelian.CreateDetailPesananRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.pesananpembelian.CreatePesananRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.pesananpembelian.UpdatePesananRequest;
import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.exceptions.pesananpembelian.InvalidPesananStateException;
import apap.ti._6.simbg_2406495911_be.models.DetailPesananPembelian;
import apap.ti._6.simbg_2406495911_be.models.PesananPembelian;
import apap.ti._6.simbg_2406495911_be.support.SimbgIntegrationTestSupport;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import tools.jackson.databind.JsonNode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@Tag("integration")
class PesananPembelianControllerIntegrationTests extends SimbgIntegrationTestSupport {
    @Test
    void createPesananEndpointPersistsExactLongAmounts() throws Exception {
        String request = """
                {
                  "dapurId": "%s",
                  "pemasokId": "%s",
                  "tanggalPesanan": "2026-11-24",
                  "estimasiTanggalTiba": "2026-11-24",
                  "detail": [
                    {"bahanBakuId": "%s", "jumlahDipesan": 1, "hargaSatuan": 9007199254740993},
                    {"bahanBakuId": "%s", "jumlahDipesan": 2, "hargaSatuan": 5}
                  ]
                }
                """.formatted(dapur.getId(), pemasok.getId(), beras.getId(), telur.getId());

        MockHttpServletResponse response = mockMvc.perform(
                        post("/pesanan/create").header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                                .contentType("application/json").content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.data[0].status").value("DIPESAN"))
                .andReturn().getResponse();
        JsonNode order = objectMapper.readTree(response.getContentAsString()).path("data").get(0);
        String id = order.path("id").asText();
        assertTrue(id.matches("PO\\d{4}"));
        assertEquals(9_007_199_254_741_003L, order.path("totalPesanan").asLong());

        entityManager.flush();
        entityManager.clear();
        PesananPembelian savedOrder = pesananPembelianService.findById(id);
        assertEquals(9_007_199_254_741_003L, savedOrder.getTotalPesanan());
        List<Long> subtotals = getDetails(savedOrder).stream()
                .map(DetailPesananPembelian::getSubtotal).sorted().toList();
        assertEquals(List.of(10L, 9_007_199_254_741_003L - 10), subtotals);
    }

    @Test
    void createPesananEndpointRejectsInvalidDatesAndOverflow() throws Exception {
        CreatePesananRequest invalidDate = basePesananRequest(List.of(detail(beras.getId(), 1, 1)));
        invalidDate.setEstimasiTiba(invalidDate.getTanggalPesanan().minusDays(1));
        CreatePesananRequest subtotalOverflow = basePesananRequest(List.of(detail(beras.getId(), 2, Long.MAX_VALUE)));
        CreatePesananRequest totalOverflow = basePesananRequest(List.of(
                detail(beras.getId(), 1, Long.MAX_VALUE), detail(telur.getId(), 1, 1)));

        for (CreatePesananRequest request : List.of(invalidDate, subtotalOverflow, totalOverflow)) {
            mockMvc.perform(post("/pesanan/create")
                            .header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                            .contentType("application/json")
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400));
        }
        assertTrue(pesananPembelianService.findAll(null, null, null, null, null, null).isEmpty());
    }

    @Test
    void invalidNestedOrderRequestReturnsBadRequest() throws Exception {
        String request =
                """
                {
                  "dapurId": "DPR0001",
                  "pemasokId": "SUP0001",
                  "tanggalPesanan": "2026-10-22",
                  "estimasiTiba": "2026-10-23",
                  "createDetailPesananRequest": [
                    {"bahanBakuId": "BAH0001", "jumlahDipesan": 0, "hargaSatuan": 1000}
                  ]
                }
                """;
        mockMvc.perform(post("/pesanan/create").header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                        .contentType("application/json").content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void orderEndpointsRequireJwtAndUseTheBacklogRoleMatrix() throws Exception {
        String path = "/api/pesanan";
        String id = "PO-TIDAK-ADA";
        for (MockHttpServletRequestBuilder request : List.of(get(path), get(path + "/{id}", id), post(path + "/create"),
                put(path + "/{id}/update", id), delete(path + "/{id}/cancel", id),
                put(path + "/{id}/close", id))) {
            mockMvc.perform(request.contextPath("/api"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value("Unauthorized. silakan login terlebih dahulu"));
        }
        for (String role : List.of("KOORDINATOR_BGN", "AHLI_GIZI", "OPERATOR_SEKOLAH")) {
            String token = authorization(role, dapur.getId());
            for (MockHttpServletRequestBuilder request : List.of(post(path + "/create"), put(path + "/{id}/update", id),
                    delete(path + "/{id}/cancel", id), put(path + "/{id}/close", id))) {
                mockMvc.perform(request.contextPath("/api").header(HttpHeaders.AUTHORIZATION, token))
                        .andExpect(status().isForbidden())
                        .andExpect(jsonPath("$.message").value("Anda tidak memiliki akses ke resource ini."));
            }
        }
        for (String role : List.of("AHLI_GIZI", "OPERATOR_SEKOLAH")) {
            for (MockHttpServletRequestBuilder request : List.of(get(path), get(path + "/{id}", id),
                    get(path + "/pemasok/{id}", pemasok.getId()))) {
                mockMvc.perform(request.contextPath("/api")
                                .header(HttpHeaders.AUTHORIZATION, authorization(role, dapur.getId())))
                        .andExpect(status().isForbidden());
            }
        }
        String petugas = authorization("PETUGAS_SPPG", dapur.getId());
        mockMvc.perform(delete(path + "/{id}/cancel", id).contextPath("/api")
                        .header(HttpHeaders.AUTHORIZATION, petugas))
                .andExpect(status().isForbidden());
        mockMvc.perform(put(path + "/{id}/close", id).contextPath("/api")
                        .header(HttpHeaders.AUTHORIZATION, petugas))
                .andExpect(status().isForbidden());

        for (String role : List.of("ADMIN", "KEPALA_SPPG")) {
            String token = authorization(role, dapur.getId());
            for (MockHttpServletRequestBuilder request : List.of(get(path + "/{id}", id), delete(path + "/{id}/cancel", id),
                    put(path + "/{id}/close", id))) {
                mockMvc.perform(request.contextPath("/api").header(HttpHeaders.AUTHORIZATION, token))
                        .andExpect(status().isNotFound());
            }
        }

        CreatePesananRequest createRequest = basePesananRequest(List.of(detail(beras.getId(), 1, 10)));
        UpdatePesananRequest updateRequest = UpdatePesananRequest.builder()
                .pemasokId(pemasok.getId())
                .estimasiTiba(createRequest.getEstimasiTiba())
                .createDetailPesananRequest(createRequest.getCreateDetailPesananRequest())
                .build();
        for (String role : List.of("ADMIN", "KEPALA_SPPG", "PETUGAS_SPPG")) {
            String token = authorization(role, dapur.getId());
            MockHttpServletResponse result = mockMvc.perform(post(path + "/create").contextPath("/api")
                            .header(HttpHeaders.AUTHORIZATION, token).contentType("application/json")
                            .content(objectMapper.writeValueAsString(createRequest)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.data[0].status").value("DIPESAN"))
                    .andReturn().getResponse();
            String createdId = objectMapper.readTree(result.getContentAsString()).path("data").get(0).path("id").asText();
            mockMvc.perform(put(path + "/{id}/update", createdId).contextPath("/api")
                            .header(HttpHeaders.AUTHORIZATION, token).contentType("application/json")
                            .content(objectMapper.writeValueAsString(updateRequest)))
                    .andExpect(status().isOk());
        }
    }

    @Test
    void purchaseOrderListExposesBacklogFieldsAndValidatesFilters() throws Exception {
        CreatePesananRequest request = basePesananRequest(List.of(detail(beras.getId(), 3, 19)));
        PesananPembelian recent = pesananPembelianService.createPesanan(request);
        request.setTanggalPesanan(recent.getTanggalPesan().minusDays(1));
        PesananPembelian earlier = pesananPembelianService.createPesanan(request);
        pesananPembelianService.deletePesanan(earlier.getId());

        MockHttpServletRequestBuilder listing = get("/pesanan").header(HttpHeaders.AUTHORIZATION,
                authorization("KOORDINATOR_BGN", null));
        mockMvc.perform(listing)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(recent.getId()))
                .andExpect(jsonPath("$.data[0].namaDapur").value(dapur.getNama()))
                .andExpect(jsonPath("$.data[0].namaPemasok").value(pemasok.getNama()))
                .andExpect(jsonPath("$.data[0].tanggalPesanan").value(recent.getTanggalPesan().toString()))
                .andExpect(jsonPath("$.data[0].estimasiTanggalTiba").value(recent.getEstimasiTiba().toString()))
                .andExpect(jsonPath("$.data[0].totalPesanan").value(57))
                .andExpect(jsonPath("$.data[1].id").value(earlier.getId()));

        String date = recent.getTanggalPesan().toString();
        mockMvc.perform(get("/pesanan").header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                        .param("search", pemasok.getNama().toUpperCase(java.util.Locale.ROOT))
                        .param("status", "DIPESAN").param("dapurId", dapur.getId())
                        .param("pemasokId", pemasok.getId()).param("tanggalMulai", date).param("tanggalSelesai", date))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].id").value(recent.getId()));
        mockMvc.perform(get("/pesanan").header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                        .param("search", earlier.getId().toLowerCase(java.util.Locale.ROOT)))
                .andExpect(jsonPath("$.data[0].status").value("DIBATALKAN"));
        mockMvc.perform(get("/pesanan").header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                        .param("search", "tidak ada"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data").isEmpty());
        for (Map<String, String> params : List.of(Map.of("status", "INVALID"), Map.of("status", ""),
                Map.of("tanggalMulai", "bukan-tanggal"), Map.of("tanggalSelesai", ""),
                Map.of("tanggalMulai", "2026-11-24", "tanggalSelesai", "2026-11-23"),
                Map.of("dapurId", " "), Map.of("dapurId", "DPR-TIDAK-ADA"),
                Map.of("pemasokId", "SUP-TIDAK-ADA"))) {
            MockHttpServletRequestBuilder invalid = get("/pesanan").header(HttpHeaders.AUTHORIZATION, adminAuthorization);
            params.forEach(invalid::param);
            mockMvc.perform(invalid).andExpect(status().isBadRequest());
        }
    }

    @Test
    void orderCreationRejectsInactiveReferencesAndInvalidLineQuantities() throws Exception {
        CreatePesananRequest request = basePesananRequest(List.of(detail(beras.getId(), 1, 100)));
        String json = objectMapper.writeValueAsString(request);
        for (Consumer<Status> setStatus : List.<Consumer<Status>>of(dapur::setStatus, pemasok::setStatus, beras::setStatus)) {
            setStatus.accept(Status.TIDAK_AKTIF);
            mockMvc.perform(post("/pesanan/create").header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                            .contentType("application/json").content(json))
                    .andExpect(status().isBadRequest());
            setStatus.accept(Status.AKTIF);
        }
        for (List<CreateDetailPesananRequest> invalid : List.of(
                List.<CreateDetailPesananRequest>of(),
                List.of(detail(beras.getId(), 1, 0)),
                List.of(detail(beras.getId(), 9_007_199_254_740_993L, 1)),
                List.of(detail(beras.getId(), 1, 100), detail(beras.getId(), 2, 100)))) {
            request.setCreateDetailPesananRequest(invalid);
            mockMvc.perform(post("/pesanan/create").header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                            .contentType("application/json").content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }
        assertTrue(pesananPembelianService.findAll(null, null, null, null, null, null).isEmpty());
    }

    @Test
    void orderUpdateUsesBacklogPayloadAndSeparatesBadInputFromConflicts() throws Exception {
        PesananPembelian original = pesananPembelianService.createPesanan(
                basePesananRequest(List.of(detail(beras.getId(), 5, 100))));
        String id = original.getId();
        String date = original.getEstimasiTiba().plusDays(1).toString();
        Map<String, Object> detail = Map.of("bahanBakuId", telur.getId(), "jumlahDipesan", 4, "hargaSatuan", 19);
        Map<String, Object> request = Map.of("id", id, "pemasokId", pemasok.getId(),
                "estimasiTanggalTiba", date, "catatan", "Pesanan diperbarui", "detail", List.of(detail));
        String petugas = authorization("PETUGAS_SPPG", dapur.getId());
        mockMvc.perform(put("/pesanan/{id}/update", id).header(HttpHeaders.AUTHORIZATION, petugas)
                        .contentType("application/json").content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/pesanan/{id}", id).header(HttpHeaders.AUTHORIZATION, petugas))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].pesanan.estimasiTanggalTiba").value(date))
                .andExpect(jsonPath("$.data[0].pesanan.catatan").value("Pesanan diperbarui"))
                .andExpect(jsonPath("$.data[0].pesanan.totalPesanan").value(76))
                .andExpect(jsonPath("$.data[0].detailPesanan.length()").value(1))
                .andExpect(jsonPath("$.data[0].detailPesanan[0].bahanBaku.nama").value(telur.getNama()))
                .andExpect(jsonPath("$.data[0].detailPesanan[0].hargaSatuan").value(19))
                .andExpect(jsonPath("$.data[0].detailPesanan[0].subtotal").value(76))
                .andExpect(jsonPath("$.data[0].detailPesanan[0].jumlahDiterima").value(0.0))
                .andExpect(jsonPath("$.data[0].detailPesanan[0].sisaJumlah").value(4.0))
                .andExpect(jsonPath("$.data[0].penerimaan").isEmpty());

        for (Map<String, ?> change : List.of(Map.of("id", "PO-LAIN"), Map.of("dapurId", "DPR-LAIN"),
                Map.of("estimasiTanggalTiba", original.getTanggalPesan().minusDays(1).toString()),
                Map.of("pemasokId", "SUP-TIDAK-ADA"), Map.of("detail", List.of(detail, detail)),
                Map.of("detail", List.of(Map.of("bahanBakuId", telur.getId(),
                        "jumlahDipesan", 2.5, "hargaSatuan", 19))))) {
            Map<String, Object> invalidRequest = new java.util.HashMap<String, Object>(request);
            invalidRequest.putAll(change);
            mockMvc.perform(put("/pesanan/{id}/update", id).header(HttpHeaders.AUTHORIZATION, petugas)
                            .contentType("application/json").content(objectMapper.writeValueAsString(invalidRequest)))
                    .andExpect(status().isBadRequest());
        }
        telur.setStatus(Status.TIDAK_AKTIF);
        String valid = objectMapper.writeValueAsString(request);
        mockMvc.perform(put("/pesanan/{id}/update", id).header(HttpHeaders.AUTHORIZATION, petugas)
                        .contentType("application/json").content(valid))
                .andExpect(status().isBadRequest());
        telur.setStatus(Status.AKTIF);
        mockMvc.perform(put("/pesanan/{id}/update", "PO-TIDAK-ADA").header(HttpHeaders.AUTHORIZATION, petugas)
                        .contentType("application/json").content(valid))
                .andExpect(status().isNotFound());
        mockMvc.perform(put("/pesanan/{id}/update", id)
                        .header(HttpHeaders.AUTHORIZATION, authorization("KEPALA_SPPG", "DPR-LAIN"))
                        .contentType("application/json").content(valid))
                .andExpect(status().isForbidden());

        receive(original, LocalDateTime.now().minusSeconds(1), List.of(rejected(getDetails(original).getFirst(), 1)));
        mockMvc.perform(put("/pesanan/{id}/update", id).header(HttpHeaders.AUTHORIZATION, petugas)
                        .contentType("application/json").content(valid))
                .andExpect(status().isConflict());
        mockMvc.perform(delete("/pesanan/{id}/cancel", id).header(HttpHeaders.AUTHORIZATION, adminAuthorization))
                .andExpect(status().isConflict());
    }

    @Test
    void cancellationAndPartialClosureAreFinalAndPreserveHistory() throws Exception {
        PesananPembelian cancelled = createPesanan(10, 10);
        PesananPembelian closed = createPesanan(10, 10);
        DetailPesananPembelian receivedDetail = getDetails(closed).getFirst();
        String kepala = authorization("KEPALA_SPPG", dapur.getId());
        String otherKepala = authorization("KEPALA_SPPG", "DPR-LAIN");

        mockMvc.perform(delete("/pesanan/{id}/cancel", cancelled.getId()).header(HttpHeaders.AUTHORIZATION, otherKepala))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/pesanan/{id}/close", closed.getId()).header(HttpHeaders.AUTHORIZATION, otherKepala))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/pesanan/{id}/close", closed.getId()).header(HttpHeaders.AUTHORIZATION, kepala))
                .andExpect(status().isConflict());
        mockMvc.perform(delete("/pesanan/{id}/cancel", cancelled.getId()).header(HttpHeaders.AUTHORIZATION, kepala))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/pesanan/{id}/cancel", cancelled.getId()).header(HttpHeaders.AUTHORIZATION, kepala))
                .andExpect(status().isConflict());
        mockMvc.perform(get("/pesanan/{id}", cancelled.getId()).header(HttpHeaders.AUTHORIZATION, kepala))
                .andExpect(jsonPath("$.data[0].pesanan.status").value("DIBATALKAN"))
                .andExpect(jsonPath("$.data[0].detailPesanan.length()").value(2));

        receive(closed, LocalDateTime.now().minusSeconds(1),
                List.of(received(receivedDetail, 3, LocalDate.now().plusDays(2))));
        mockMvc.perform(put("/pesanan/{id}/close", closed.getId()).header(HttpHeaders.AUTHORIZATION, kepala))
                .andExpect(status().isOk());
        mockMvc.perform(put("/pesanan/{id}/close", closed.getId()).header(HttpHeaders.AUTHORIZATION, kepala))
                .andExpect(status().isConflict());
        mockMvc.perform(delete("/pesanan/{id}/cancel", closed.getId()).header(HttpHeaders.AUTHORIZATION, kepala))
                .andExpect(status().isConflict());
        mockMvc.perform(get("/pesanan/{id}", closed.getId()).header(HttpHeaders.AUTHORIZATION, kepala))
                .andExpect(jsonPath("$.data[0].pesanan.status").value("DITUTUP"))
                .andExpect(jsonPath("$.data[0].penerimaan.length()").value(1))
                .andExpect(jsonPath("$.data[0].detailPesanan[?(@.id == '%s')].sisaJumlah"
                        .formatted(receivedDetail.getId())).value(org.hamcrest.Matchers.contains(7.0)));
        assertThrows(InvalidPesananStateException.class,
                () -> receive(closed, LocalDateTime.now().minusSeconds(1),
                        List.of(received(receivedDetail, 1, LocalDate.now().plusDays(2)))));
        assertThrows(InvalidPesananStateException.class,
                () -> receive(cancelled, LocalDateTime.now().minusSeconds(1),
                        List.of(received(getDetails(cancelled).getFirst(), 1, LocalDate.now().plusDays(2)))));
    }
}
