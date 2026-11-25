package apap.ti._6.simbg_2406495911_be.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.support.MasterDataSyncTestSupport;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

@Tag("integration")
class ReplicaSyncServiceImplIntegrationTests extends MasterDataSyncTestSupport {
    @Test
    void unavailableOrMalformedUpstreamNeverChangesEitherReplica() throws Exception {
        response = request -> ok(DAPUR_DATA);
        mockMvc.perform(auth(post(DAPUR + "/sinkron"), "ADMIN", null)).andExpect(status().isOk());
        response = request -> ok("[" + bahan("BHN0001", "Beras", "Karbohidrat", "GRAM", "AKTIF", WAKTU_AWAL) + "]");
        mockMvc.perform(auth(post(BAHAN + "/sinkron"), "ADMIN", null)).andExpect(status().isOk());

        response = request -> new UpstreamResponse(503, "[]");
        for (String path : List.of(DAPUR, BAHAN)) {
            mockMvc.perform(auth(post(path + "/sinkron"), "ADMIN", null)).andExpect(status().isServiceUnavailable());
        }
        response = request -> ok("""
                [{"id":"DPR0001","namaDapur":"Perubahan","alamat":"Baru"},{"id":"DPR0003","alamat":"Tidak valid"}]
                """);
        mockMvc.perform(auth(post(DAPUR + "/sinkron"), "ADMIN", null)).andExpect(status().isServiceUnavailable());
        assertEquals("Dapur Pertama", dapurRepository.findById("DPR0001").orElseThrow().getNama());
        assertEquals(2, dapurRepository.count());
        assertEquals("Beras", bahanRepository.findById("BHN0001").orElseThrow().getNama());
        assertEquals(1, bahanRepository.count());
    }

    @Test
    void manualSyncReturnsConflictWhileTheSameReplicaIsSyncing() throws Exception {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (String path : List.of(DAPUR, BAHAN)) {
                CountDownLatch entered = new CountDownLatch(1);
                CountDownLatch release = new CountDownLatch(1);
                response = request -> {
                    entered.countDown();
                    try {
                        return release.await(5, TimeUnit.SECONDS) ? ok("[]") : new UpstreamResponse(503, "[]");
                    } catch (InterruptedException exception) {
                        Thread.currentThread().interrupt();
                        return new UpstreamResponse(503, "[]");
                    }
                };
                Future<Integer> first = executor.submit(() -> mockMvc.perform(auth(post(path + "/sinkron"),
                        "ADMIN", null)).andReturn().getResponse().getStatus());
                try {
                    assertTrue(entered.await(5, TimeUnit.SECONDS));
                    mockMvc.perform(auth(post(path + "/sinkron"), "ADMIN", null))
                            .andExpect(status().isConflict());
                } finally {
                    release.countDown();
                }
                assertEquals(200, first.get(5, TimeUnit.SECONDS));
            }
        }
        assertEquals(2, REQUESTS.size());
    }
}
