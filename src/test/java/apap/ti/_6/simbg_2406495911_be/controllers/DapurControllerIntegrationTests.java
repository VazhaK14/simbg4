package apap.ti._6.simbg_2406495911_be.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.support.MasterDataSyncTestSupport;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

@Tag("integration")
class DapurControllerIntegrationTests extends MasterDataSyncTestSupport {
    @Test
    void dapurSyncPreservesLocalStatusAndListIsSortedAndScoped() throws Exception {
        dapurRepository.save(Dapur.builder().id("DPR0002").nama("Dapur Lama")
                .lokasi("Agam").status(Status.TIDAK_AKTIF).build());
        dapurRepository.save(Dapur.builder().id("DPR9999").nama("Dapur Contoh")
                .lokasi("Jakarta").status(Status.AKTIF).build());
        mockMvc.perform(auth(get(DAPUR), "ADMIN", null))
                .andExpect(status().isOk()).andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data").isEmpty());
        mockMvc.perform(auth(get(DAPUR), "KEPALA_SPPG", "DPR0002"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data").isEmpty());
        response = request -> ok(DAPUR_DATA);

        mockMvc.perform(auth(post(DAPUR + "/sinkron"), "ADMIN", null))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].jumlahDitambahkan").value(1))
                .andExpect(jsonPath("$.data[0].jumlahDiperbarui").value(1))
                .andExpect(jsonPath("$.data[0].waktuSinkron").isString());
        assertEquals(List.of("/api/internal/dapur"), REQUESTS);
        mockMvc.perform(auth(get(DAPUR), "KOORDINATOR_BGN", null))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].id").value("DPR0001"))
                .andExpect(jsonPath("$.data[0].status").value("AKTIF"))
                .andExpect(jsonPath("$.data[0].updatedAt").isString())
                .andExpect(jsonPath("$.data[1].id").value("DPR0002"))
                .andExpect(jsonPath("$.data[1].status").value("TIDAK_AKTIF"))
                .andExpect(jsonPath("$.data[1].nama").value("Dapur Baru"))
                .andExpect(jsonPath("$.data[1].lokasi").value("Bogor"));
        assertTrue(dapurRepository.existsById("DPR9999"));
        for (String role : List.of("KEPALA_SPPG", "PETUGAS_SPPG")) {
            mockMvc.perform(auth(get(DAPUR), role, "DPR0002").param("dapurId", "DPR0001"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(1))
                    .andExpect(jsonPath("$.data[0].id").value("DPR0002"));
        }
        mockMvc.perform(auth(post(DAPUR + "/sinkron"), "ADMIN", null))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].jumlahDitambahkan").value(0))
                .andExpect(jsonPath("$.data[0].jumlahDiperbarui").value(0));
    }

    @Test
    void paginatesOnlyVisibleRowsAndPreservesTheLegacyResponse() throws Exception {
        for (int i = 1; i <= 23; i++) {
            dapurRepository.save(Dapur.builder().id("PAGE%02d".formatted(i))
                    .nama("Dapur " + i).lokasi("Jakarta").direplikasiSimbg3(true)
                    .status(i <= 10 ? Status.AKTIF : Status.TIDAK_AKTIF).build());
        }

        for (int page = 1; page <= 3; page++) {
            mockMvc.perform(auth(get(DAPUR), "ADMIN", null).param("page", String.valueOf(page))
                            .param("size", "100"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.page").value(page))
                    .andExpect(jsonPath("$.data.pageSize").value(10))
                    .andExpect(jsonPath("$.data.totalItems").value(23))
                    .andExpect(jsonPath("$.data.totalPages").value(3))
                    .andExpect(jsonPath("$.data.items.length()").value(page == 3 ? 3 : 10))
                    .andExpect(jsonPath("$.data.items[0].id").value("PAGE%02d".formatted((page - 1) * 10 + 1)));
        }
        mockMvc.perform(auth(get(DAPUR), "ADMIN", null).param("page", "1").param("status", "AKTIF"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalPages").value(1))
                .andExpect(jsonPath("$.data.items.length()").value(10));
        mockMvc.perform(auth(get(DAPUR), "ADMIN", null).param("page", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalItems").value(23))
                .andExpect(jsonPath("$.data.items").isEmpty());
        mockMvc.perform(auth(get(DAPUR), "PETUGAS_SPPG", "PAGE23").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalItems").value(1))
                .andExpect(jsonPath("$.data.items[0].id").value("PAGE23"));
        mockMvc.perform(auth(get(DAPUR), "PETUGAS_SPPG", "PAGE23")
                        .param("page", "1").param("status", "AKTIF"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalPages").value(0))
                .andExpect(jsonPath("$.data.items").isEmpty());
        mockMvc.perform(auth(get(DAPUR), "ADMIN", null))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(23));
        for (String invalid : List.of("", "0", "-1", "1.5", "abc")) {
            mockMvc.perform(auth(get(DAPUR), "ADMIN", null).param("page", invalid))
                    .andExpect(status().isBadRequest());
        }
    }
}
