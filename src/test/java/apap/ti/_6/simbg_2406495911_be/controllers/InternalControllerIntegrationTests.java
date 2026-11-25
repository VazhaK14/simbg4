package apap.ti._6.simbg_2406495911_be.controllers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import apap.ti._6.simbg_2406495911_be.dto.requests.penerimaanbarang.CatatDetailPenerimaanRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.pesananpembelian.CreatePesananRequest;
import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Alasan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Jenis;
import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;
import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.models.DetailPesananPembelian;
import apap.ti._6.simbg_2406495911_be.models.PesananPembelian;
import apap.ti._6.simbg_2406495911_be.support.SimbgIntegrationTestSupport;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Tag("integration")
class InternalControllerIntegrationTests extends SimbgIntegrationTestSupport {
    @Test
    void internalEndpointsUseAnApiKeyAndExcludeExpiredStock() throws Exception {
        String path = "/api/internal/persediaan";
        for (MockHttpServletRequestBuilder request : List.of(
                get(path), get(path).header("X-API-KEY", "invalid"),
                get(path).header(HttpHeaders.AUTHORIZATION, adminAuthorization))) {
            mockMvc.perform(request.contextPath("/api"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.status").value(401))
                    .andExpect(jsonPath("$.message").value("Unauthorized"))
                    .andExpect(jsonPath("$.timestamp").isString())
                    .andExpect(jsonPath("$.data").isEmpty());
        }
        mockMvc.perform(get(path).contextPath("/api").header("X-API-KEY", internalApiKey))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Parameter dapurId wajib diisi"));
        mockMvc.perform(get(path).contextPath("/api").header("X-API-KEY", internalApiKey)
                        .param("dapurId", " "))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/persediaan").contextPath("/api")
                        .header("X-API-KEY", internalApiKey))
                .andExpect(status().isUnauthorized());

        PesananPembelian pesanan = createPesanan(10, 10);
        DetailPesananPembelian berasDetail = getDetails(pesanan).stream()
                .filter(detail -> detail.getBahanBaku().getId().equals(beras.getId()))
                .findFirst().orElseThrow();
        LocalDate today = LocalDate.now();
        for (CatatDetailPenerimaanRequest detail : List.of(received(berasDetail, 4, today),
                received(berasDetail, 3, today.plusDays(5)),
                received(berasDetail, 2, today.plusDays(10)))) {
            receive(pesanan, LocalDateTime.now().minusSeconds(1), List.of(detail));
        }
        BatchPersediaan habis = receiveStockBatch(pesanan, berasDetail, 1, today.plusDays(9));
        mutasiStokService.createMutasiStok(
                habis.getId(), Jenis.KELUAR, 1, Alasan.PENYESUAIAN, null, "Koreksi stok");

        Dapur dapurLain = dapurRepository.save(Dapur.builder().id("DPR0002").nama("Dapur Lain")
                .lokasi("Depok").status(Status.AKTIF).build());
        CreatePesananRequest requestDapurLain = basePesananRequest(List.of(detail(beras.getId(), 10, 100)));
        requestDapurLain.setDapurId(dapurLain.getId());
        PesananPembelian pesananDapurLain = pesananPembelianService.createPesanan(requestDapurLain);
        receiveStockBatch(pesananDapurLain, getDetails(pesananDapurLain).getFirst(), 7, today.plusDays(10));

        mockMvc.perform(get(path).contextPath("/api")
                        .header("X-API-KEY", internalApiKey)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer invalid")
                        .param("dapurId", dapur.getId()).param("bahanBakuId", beras.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data[0].bahanBakuId").value(beras.getId()))
                .andExpect(jsonPath("$.data[0].namaBahan").value(beras.getNama()))
                .andExpect(jsonPath("$.data[0].satuan").value(beras.getSatuan().name()))
                .andExpect(jsonPath("$.data[0].stokLayak").value(5.0))
                .andExpect(jsonPath("$.data[0].stokMinimum").value(beras.getStokMinimum()))
                .andExpect(jsonPath("$.data[0].kondisiStok").value("AMAN"));
        mockMvc.perform(get(path).contextPath("/api").header("X-API-KEY", internalApiKey)
                        .param("dapurId", dapur.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].stokLayak").value(5.0));
        mockMvc.perform(get(path).contextPath("/api").header("X-API-KEY", internalApiKey)
                        .param("dapurId", dapurLain.getId()).param("bahanBakuId", beras.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].stokLayak").value(7.0));
        mockMvc.perform(get(path).contextPath("/api").header("X-API-KEY", internalApiKey)
                        .param("dapurId", dapur.getId()).param("bahanBakuId", telur.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data").isEmpty());
        mockMvc.perform(get(path).contextPath("/api").header("X-API-KEY", internalApiKey)
                        .param("dapurId", "DPR-LAIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    void internalOrderEndpointsReturnOnlyFinalOrdersAndValueActualReceipts() throws Exception {
        PesananPembelian order = pesananPembelianService.createPesanan(
                basePesananRequest(List.of(detail(beras.getId(), 10, 101), detail(telur.getId(), 2, 20))));
        List<DetailPesananPembelian> orderDetails = getDetails(order);
        DetailPesananPembelian detail = orderDetails.getFirst();
        receive(order, LocalDateTime.now().minusSeconds(1), List.of(rejected(detail, 4)));
        for (double receivedQuantity : List.of(2.25, 3.25)) {
            receive(order, LocalDateTime.now().minusSeconds(1),
                    List.of(received(detail, receivedQuantity, LocalDate.now().plusDays(10))));
        }
        receive(order, LocalDateTime.now().minusSeconds(1), List.of(
                received(orderDetails.getLast(), 1, LocalDate.now().plusDays(10))));
        pesananPembelianService.closePesanan(order.getId());
        long hargaSatuan = 9_007_199_254_740_993L;
        PesananPembelian complete = pesananPembelianService.createPesanan(
                basePesananRequest(List.of(detail(telur.getId(), 1, hargaSatuan))));
        receive(complete, LocalDateTime.now().minusSeconds(1),
                List.of(received(getDetails(complete).getFirst(), 1, LocalDate.now().plusDays(10))));
        PesananPembelian open = createPesanan(10, 10);
        PesananPembelian partial = createPesanan(10, 10);
        receive(partial, LocalDateTime.now().minusSeconds(1), List.of(
                received(getDetails(partial).getFirst(), 1, LocalDate.now().plusDays(10))));
        PesananPembelian cancelled = createPesanan(10, 10);
        pesananPembelianService.deletePesanan(cancelled.getId());
        String path = "/api/internal/pesanan";

        Dapur dapurLain = dapurRepository.save(Dapur.builder().id("DPR0002").nama("Dapur Lain")
                .lokasi("Depok").status(Status.AKTIF).build());
        CreatePesananRequest requestDapurLain = basePesananRequest(List.of(detail(telur.getId(), 1, 30)));
        requestDapurLain.setDapurId(dapurLain.getId());
        requestDapurLain.setTanggalPesanan(order.getTanggalPesan().minusDays(1));
        PesananPembelian selesaiDapurLain = pesananPembelianService.createPesanan(requestDapurLain);
        receive(selesaiDapurLain, LocalDateTime.now().minusSeconds(1), List.of(
                received(getDetails(selesaiDapurLain).getFirst(), 1, LocalDate.now().plusDays(10))));

        for (MockHttpServletRequestBuilder request : List.of(
                get(path),
                get(path + "/{id}", order.getId()).header("X-API-KEY", "invalid"),
                get(path).header("X-API-KEY", internalApiKey, internalApiKey),
                get(path + "/{id}", order.getId()).header(HttpHeaders.AUTHORIZATION, adminAuthorization))) {
            mockMvc.perform(request.contextPath("/api"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.status").value(401))
                    .andExpect(jsonPath("$.message").value("Unauthorized"));
        }
        mockMvc.perform(get(path).contextPath("/api").header("X-API-KEY", internalApiKey))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(3));
        mockMvc.perform(get(path).contextPath("/api").header("X-API-KEY", internalApiKey)
                        .param("dapurId", dapur.getId()).param("tanggalMulai", order.getTanggalPesan().toString())
                        .param("tanggalSelesai", order.getTanggalPesan().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2));
        mockMvc.perform(get(path).contextPath("/api").header("X-API-KEY", internalApiKey)
                        .param("dapurId", dapurLain.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].id").value(selesaiDapurLain.getId()));
        mockMvc.perform(get(path).contextPath("/api").header("X-API-KEY", internalApiKey)
                        .param("tanggalSelesai", selesaiDapurLain.getTanggalPesan().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].totalNilaiDiterima").value(30));
        mockMvc.perform(get(path + "/{id}", order.getId()).contextPath("/api")
                        .header("X-API-KEY", internalApiKey))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(order.getId()))
                .andExpect(jsonPath("$.data[0].dapurId").value(dapur.getId()))
                .andExpect(jsonPath("$.data[0].pemasok.id").value(pemasok.getId()))
                .andExpect(jsonPath("$.data[0].tanggalPesanan").value(order.getTanggalPesan().toString()))
                .andExpect(jsonPath("$.data[0].status").value("DITUTUP"))
                .andExpect(jsonPath("$.data[0].detail[0].jumlahDiterima").value(5.5))
                .andExpect(jsonPath("$.data[0].detail[0].nilaiDiterima").value(556))
                .andExpect(jsonPath("$.data[0].detail[1].nilaiDiterima").value(20))
                .andExpect(jsonPath("$.data[0].totalNilaiDiterima").value(576));
        mockMvc.perform(get(path + "/{id}", complete.getId()).contextPath("/api")
                        .header("X-API-KEY", internalApiKey))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].status").value("SELESAI"))
                .andExpect(jsonPath("$.data[0].detail[0].nilaiDiterima").value(hargaSatuan))
                .andExpect(jsonPath("$.data[0].totalNilaiDiterima").value(hargaSatuan));
        for (String id : List.of(open.getId(), partial.getId(), cancelled.getId(), "PO-TIDAK-ADA")) {
            mockMvc.perform(get(path + "/{id}", id).contextPath("/api").header("X-API-KEY", internalApiKey))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404));
        }
        mockMvc.perform(get(path).contextPath("/api").header("X-API-KEY", internalApiKey)
                        .param("tanggalMulai", order.getTanggalPesan().plusDays(1).toString())
                        .param("tanggalSelesai", order.getTanggalPesan().toString()))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get(path).contextPath("/api").header("X-API-KEY", internalApiKey)
                        .param("tanggalMulai", order.getTanggalPesan().plusDays(1).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data").isEmpty());
    }
}
