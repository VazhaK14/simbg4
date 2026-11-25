package apap.ti._6.simbg_2406495911_be.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import apap.ti._6.simbg_2406495911_be.dto.requests.penerimaanbarang.CatatDetailPenerimaanRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.penerimaanbarang.CatatPenerimaanRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.pesananpembelian.CreatePesananRequest;
import apap.ti._6.simbg_2406495911_be.dto.responses.penerimaanbarang.PenerimaanBarangResponse;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Alasan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Jenis;
import apap.ti._6.simbg_2406495911_be.enums.pesananpembelian.StatusPesanan;
import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;
import apap.ti._6.simbg_2406495911_be.models.DetailPesananPembelian;
import apap.ti._6.simbg_2406495911_be.models.MutasiStok;
import apap.ti._6.simbg_2406495911_be.models.PesananPembelian;
import apap.ti._6.simbg_2406495911_be.support.SimbgIntegrationTestSupport;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Tag("integration")
class PenerimaanBarangControllerIntegrationTests extends SimbgIntegrationTestSupport {
    @Test
    void receiptReadEndpointsEnforceRolesAndReturnSortedFilteredDocuments() throws Exception {
        CreatePesananRequest orderRequest = basePesananRequest(List.of(detail(beras.getId(), 10, 100)));
        LocalDate today = LocalDate.now();
        orderRequest.setTanggalPesanan(today.minusDays(3));
        PesananPembelian order = pesananPembelianService.createPesanan(orderRequest);
        DetailPesananPembelian detail = getDetails(order).getFirst();
        LocalDateTime earlier = today.minusDays(2).atTime(10, 30);
        LocalDateTime recent = today.minusDays(1).atTime(15, 30);
        receive(order, earlier, List.of(rejected(detail, 2)));
        receive(order, recent, List.of(received(detail, 3, today.plusDays(2))));
        List<PenerimaanBarangResponse> receipts = penerimaanBarangService.findAllByPesananId(order.getId());
        String id = receipts.getFirst().getId();
        String path = "/api/penerimaan";

        for (MockHttpServletRequestBuilder request : List.of(get(path), get(path + "/{id}", id), post(path + "/create"))) {
            mockMvc.perform(request.contextPath("/api"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value("Unauthorized. silakan login terlebih dahulu"));
        }
        for (String role : List.of("ADMIN", "KOORDINATOR_BGN", "KEPALA_SPPG", "PETUGAS_SPPG")) {
            String token = authorization(role, dapur.getId());
            mockMvc.perform(get(path).contextPath("/api").header(HttpHeaders.AUTHORIZATION, token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data[0].id").value(id))
                    .andExpect(jsonPath("$.data[0].pesananId").value(order.getId()))
                    .andExpect(jsonPath("$.data[0].namaPemasok").value(pemasok.getNama()))
                    .andExpect(jsonPath("$.data[0].namaDapur").value(dapur.getNama()))
                    .andExpect(jsonPath("$.data[0].tanggalPenerimaan").value(recent.toString() + ":00"))
                    .andExpect(jsonPath("$.data[0].nomorDokumen").value("SJ-TEST"))
                    .andExpect(jsonPath("$.data[0].jumlahJenisDiterima").value(1))
                    .andExpect(jsonPath("$.data[1].id").value(receipts.getLast().getId()))
                    .andExpect(jsonPath("$.data[1].jumlahJenisDiterima").value(0));
            mockMvc.perform(get(path + "/{id}", id).contextPath("/api").header(HttpHeaders.AUTHORIZATION, token))
                    .andExpect(status().isOk());
        }
        for (String role : List.of("AHLI_GIZI", "OPERATOR_SEKOLAH")) {
            String token = authorization(role, dapur.getId());
            for (MockHttpServletRequestBuilder request : List.of(get(path), get(path + "/{id}", id),
                    get(path + "/pesanan/{id}", order.getId()))) {
                mockMvc.perform(request.contextPath("/api").header(HttpHeaders.AUTHORIZATION, token))
                        .andExpect(status().isForbidden())
                        .andExpect(jsonPath("$.message").value("Anda tidak memiliki akses ke resource ini."));
            }
        }
        for (String role : List.of("KEPALA_SPPG", "KOORDINATOR_BGN", "AHLI_GIZI", "OPERATOR_SEKOLAH")) {
            mockMvc.perform(post(path + "/create").contextPath("/api")
                            .header(HttpHeaders.AUTHORIZATION, authorization(role, dapur.getId())))
                    .andExpect(status().isForbidden());
        }
        mockMvc.perform(get(path).contextPath("/api").header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                        .param("pemasokId", pemasok.getId()).param("dapurId", dapur.getId())
                        .param("tanggalMulai", recent.toLocalDate().toString())
                        .param("tanggalSelesai", recent.toLocalDate().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].id").value(id));
        String otherPetugas = authorization("PETUGAS_SPPG", "DPR-LAIN");
        mockMvc.perform(get(path).contextPath("/api").header(HttpHeaders.AUTHORIZATION, otherPetugas)
                        .param("dapurId", dapur.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data").isEmpty());
        mockMvc.perform(get(path + "/{id}", id).contextPath("/api").header(HttpHeaders.AUTHORIZATION, otherPetugas))
                .andExpect(status().isForbidden());
        mockMvc.perform(get(path + "/{id}", "RCV-TIDAK-ADA").contextPath("/api")
                        .header(HttpHeaders.AUTHORIZATION, adminAuthorization))
                .andExpect(status().isNotFound());
    }

    @Test
    void receiptPostingCreatesAuditedStockAndCompletesTheOrder() throws Exception {
        PesananPembelian order = pesananPembelianService.createPesanan(
                basePesananRequest(List.of(detail(beras.getId(), 1, 100))));
        DetailPesananPembelian detail = getDetails(order).getFirst();
        LocalDateTime tanggalPenerimaan = order.getTanggalPesan().atTime(12, 0);
        LocalDate tanggalKedaluwarsa = LocalDate.now().plusDays(2);
        String petugas = authorization("PETUGAS_SPPG", dapur.getId());
        String otherPetugas = authorization("PETUGAS_SPPG", "DPR-LAIN");
        String payload = """
                {
                  "pesananId": "%s",
                  "tanggalPenerimaan": "%s",
                  "nomorDokumen": "SJ-UJI",
                  "catatan": "Penerimaan sebagian",
                  "detail": [{"detailPesananId": "%s", "jumlahDiterima": 0.25,
                    "jumlahDitolak": 1, "alasanPenolakan": "Kemasan rusak",
                    "kodeBatch": "LOT-UJI", "tanggalKedaluwarsa": "%s"}]
                }
                """.formatted(order.getId(), tanggalPenerimaan, detail.getId(), tanggalKedaluwarsa);
        mockMvc.perform(post("/penerimaan/create").header(HttpHeaders.AUTHORIZATION, otherPetugas)
                        .contentType("application/json").content(payload))
                .andExpect(status().isForbidden());
        MockHttpServletResponse response = mockMvc.perform(post("/penerimaan/create").header(HttpHeaders.AUTHORIZATION, petugas)
                        .contentType("application/json").content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data[0].jumlahJenisDiterima").value(1))
                .andReturn().getResponse();
        String id = objectMapper.readTree(response.getContentAsString()).path("data").get(0).path("id").asText();
        assertEquals(StatusPesanan.SEBAGIAN_DITERIMA, order.getStatus());

        BatchPersediaan batch = batchPersediaanRepository.findAll().getFirst();
        mockMvc.perform(get("/penerimaan/{id}", id).header(HttpHeaders.AUTHORIZATION, petugas))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].penerimaan.catatan").value("Penerimaan sebagian"))
                .andExpect(jsonPath("$.data[0].detailPenerimaan[0].namaBahan").value(beras.getNama()))
                .andExpect(jsonPath("$.data[0].detailPenerimaan[0].jumlahDiterima").value(0.25))
                .andExpect(jsonPath("$.data[0].detailPenerimaan[0].jumlahDitolak").value(1.0))
                .andExpect(jsonPath("$.data[0].detailPenerimaan[0].alasanPenolakan").value("Kemasan rusak"))
                .andExpect(jsonPath("$.data[0].detailPenerimaan[0].kodeBatch").value("LOT-UJI"))
                .andExpect(jsonPath("$.data[0].detailPenerimaan[0].tanggalKedaluwarsa").value(tanggalKedaluwarsa.toString()))
                .andExpect(jsonPath("$.data[0].detailPenerimaan[0].batchId").value(batch.getId()));
        assertEquals(0.25, batch.getStokAwal());
        assertEquals(0.25, batch.getStokTersedia());
        MutasiStok mutasi = mutasiStokRepository.findAll().getFirst();
        assertEquals(Jenis.MASUK, mutasi.getJenis());
        assertEquals(Alasan.PENERIMAAN, mutasi.getAlasan());
        assertEquals(0, mutasi.getStokSebelum());
        assertEquals(0.25, mutasi.getStokSesudah());
        assertEquals(batch.getDetailPenerimaanBarang().getId(), mutasi.getReferensiId());
        assertEquals("akun-uji", mutasi.getDilakukanOleh());
        assertEquals("Pengguna Uji", mutasi.getNamaPelaku());

        mockMvc.perform(post("/penerimaan/create").header(HttpHeaders.AUTHORIZATION, petugas)
                        .contentType("application/json").content(payload.replace("0.25", "0.8")))
                .andExpect(status().isBadRequest());
        assertEquals(1, batchPersediaanRepository.count());
        assertEquals(1, mutasiStokRepository.count());
        mockMvc.perform(post("/penerimaan/create").header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                        .contentType("application/json").content(payload.replace("0.25", "0.75")))
                .andExpect(status().isCreated());
        assertEquals(StatusPesanan.SELESAI, order.getStatus());
        mockMvc.perform(post("/penerimaan/create").header(HttpHeaders.AUTHORIZATION, petugas)
                        .contentType("application/json").content(payload))
                .andExpect(status().isConflict());
        assertEquals(2, penerimaanBarangService.findAllByPesananId(order.getId()).size());
    }

    @Test
    void invalidReceiptPayloadsReturn400WithoutCreatingDocumentsOrStock() throws Exception {
        PesananPembelian order = createPesanan(10, 10);
        DetailPesananPembelian detail = getDetails(order).getFirst();
        PesananPembelian otherOrder = createPesanan(10, 10);
        DetailPesananPembelian otherDetail = getDetails(otherOrder).getFirst();
        LocalDateTime tanggal = order.getTanggalPesan().atTime(12, 0);
        CatatDetailPenerimaanRequest valid = received(detail, 1, tanggal.toLocalDate());
        List<List<CatatDetailPenerimaanRequest>> invalidDetails = List.of(
                List.<CatatDetailPenerimaanRequest>of(),
                List.of(received(detail, 0, tanggal.toLocalDate())),
                List.of(received(detail, -1, tanggal.toLocalDate())),
                List.of(received(detail, 11, tanggal.toLocalDate())),
                List.of(received(detail, 1, tanggal.toLocalDate().minusDays(1))),
                List.of(CatatDetailPenerimaanRequest.builder().detailPesananId(detail.getId()).jumlahDitolak(1).build()),
                List.of(CatatDetailPenerimaanRequest.builder().detailPesananId(detail.getId())
                        .jumlahDiterima(1).tanggalKadaluarsa(tanggal.toLocalDate()).build()),
                List.of(CatatDetailPenerimaanRequest.builder().detailPesananId(detail.getId())
                        .jumlahDiterima(1).kodeBatch("LOT").build()),
                List.of(valid, valid),
                List.of(received(otherDetail, 1, tanggal.toLocalDate())));
        for (List<CatatDetailPenerimaanRequest> details : invalidDetails) {
            CatatPenerimaanRequest request = CatatPenerimaanRequest.builder()
                    .pesananId(order.getId()).tanggalPenerimaan(tanggal).detailPenerimaan(details).build();
            mockMvc.perform(post("/penerimaan/create").header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                            .contentType("application/json").content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400));
        }
        for (LocalDateTime invalidDate : List.of(tanggal.minusDays(1), LocalDateTime.now().plusDays(1))) {
            CatatPenerimaanRequest request = CatatPenerimaanRequest.builder()
                    .pesananId(order.getId()).tanggalPenerimaan(invalidDate).detailPenerimaan(List.of(valid)).build();
            mockMvc.perform(post("/penerimaan/create").header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                            .contentType("application/json").content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }
        assertTrue(penerimaanBarangService.findAllByPesananId(order.getId()).isEmpty());
        assertEquals(0, batchPersediaanRepository.count());
        assertEquals(0, mutasiStokRepository.count());
        assertEquals(StatusPesanan.DIPESAN, order.getStatus());
    }
}
