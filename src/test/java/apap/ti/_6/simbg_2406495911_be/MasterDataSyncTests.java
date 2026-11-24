package apap.ti._6.simbg_2406495911_be;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.enums.bahanbaku.Satuan;
import apap.ti._6.simbg_2406495911_be.models.BahanBaku;
import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.repositories.BahanBakuRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DapurRepository;
import apap.ti._6.simbg_2406495911_be.services.BahanBakuService;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:master-sync;MODE=PostgreSQL;DB_CLOSE_DELAY=-1")
@ActiveProfiles("test")
@AutoConfigureMockMvc
class MasterDataSyncTests {
    private static final String DAPUR = "/api/dapur";
    private static final String BAHAN = "/api/bahan";
    private static final String KEY = "master-sync-test-key";
    private static final String WAKTU_AWAL = "2026-11-24T09:00:00+07:00";
    private static final String DAPUR_DATA = """
            [
                {"id":"DPR0002","namaDapur":"Dapur Baru","alamat":"Bogor","status":"AKTIF"},
                {"id":"DPR0001","namaDapur":"Dapur Pertama","alamat":"Depok","status":"NONAKTIF"}
            ]
            """;
    private static final List<String> REQUESTS = new CopyOnWriteArrayList<>();
    private static volatile Function<HttpExchange, UpstreamResponse> response = request -> ok("[]");
    private static final HttpServer SERVER = createServer();

    @Autowired private MockMvc mockMvc;
    @Autowired private BahanBakuRepository bahanRepository;
    @Autowired private DapurRepository dapurRepository;
    @Autowired private BahanBakuService bahanService;
    @Value("${app.jwt.secret}") private String secret;
    @Value("${app.jwt.issuer}") private String issuer;

    @DynamicPropertySource
    static void configureUpstream(DynamicPropertyRegistry registry) {
        String baseUrl = "http://127.0.0.1:" + SERVER.getAddress().getPort();
        registry.add("app.integration.simbg1.url", () -> baseUrl + "/api");
        registry.add("app.integration.simbg3.url", () -> baseUrl);
        registry.add("app.integration.simbg1.api-key", () -> KEY);
        registry.add("app.integration.simbg3.api-key", () -> KEY);
        registry.add("app.integration.read-timeout", () -> "10s");
    }

    @BeforeEach
    void reset() {
        bahanRepository.deleteAll();
        dapurRepository.deleteAll();
        response = request -> ok("[]");
        REQUESTS.clear();
    }

    @AfterAll
    static void stopUpstream() {
        SERVER.stop(0);
    }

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
    void bahanSyncPreservesMinimumAndAppliesOnlyChangesAfterCursor() throws Exception {
        bahanRepository.save(BahanBaku.builder().id("BAH0001").nama("Beras Contoh")
                .kategori("Karbohidrat").satuan(Satuan.KG).status(Status.TIDAK_AKTIF).build());
        mockMvc.perform(auth(get(BAHAN), "ADMIN", null))
                .andExpect(status().isOk()).andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data").isEmpty());
        String beras = bahan("BHN0001", "Beras", "Karbohidrat", "GRAM", "TERSEDIA", WAKTU_AWAL);
        String telur = bahan("BHN0002", "Telur", "Protein", "BUTIR", "AKTIF", "2026-11-24T08:00:00+07:00");
        response = request -> ok("[" + telur + "," + beras + "]");
        mockMvc.perform(auth(post(BAHAN + "/sinkron"), "ADMIN", null))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data[0].jumlahDitambahkan").value(2));
        assertEquals(List.of("/api/internal/bahan-baku"), REQUESTS);
        mockMvc.perform(auth(get(BAHAN), "PETUGAS_SPPG", "DPR0001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].id").value("BHN0001"))
                .andExpect(jsonPath("$.data[0].satuan").value("GRAM"))
                .andExpect(jsonPath("$.data[0].stokMinimum").value(0))
                .andExpect(jsonPath("$.data[0].status").value("AKTIF"))
                .andExpect(jsonPath("$.data[1].id").value("BHN0002"));
        mockMvc.perform(minimum("KEPALA_SPPG", "BHN0001", "{\"stokMinimum\":12.5}"))
                .andExpect(status().isOk());

        response = request -> ok("[" + telur + "," +
                bahan("BHN0001", "Beras Baru", "Karbohidrat", "GRAM", "NONAKTIF", "2026-11-24T10:00:00+07:00")
                + "]");
        assertEquals(1, bahanService.sinkronisasi(false).getJumlahDiperbarui());
        assertEquals("/api/internal/bahan-baku?updatedSince=2026-11-24T02:00:00Z", REQUESTS.getLast());
        BahanBaku saved = bahanRepository.findById("BHN0001").orElseThrow();
        assertEquals(12.5, saved.getStokMinimum());
        assertEquals(Instant.parse("2026-11-24T03:00:00Z"), saved.getUpdatedAtMbg1());
        mockMvc.perform(auth(get(BAHAN), "ADMIN", null)
                        .param("kategori", "karbohidrat").param("status", "NONAKTIF"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].nama").value("Beras Baru"))
                .andExpect(jsonPath("$.data[0].status").value("NONAKTIF"));
        mockMvc.perform(auth(get(BAHAN), "ADMIN", null).param("kategori", "Protein").param("status", "NONAKTIF"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data").isEmpty());

        response = request -> request.getRequestURI().getQuery() == null
                ? ok("[" + beras + "," + telur + "]") : new UpstreamResponse(400, "[]");
        assertEquals(0, bahanService.sinkronisasi(false).getJumlahDiperbarui());
        assertEquals("/api/internal/bahan-baku?updatedSince=2026-11-24T03:00:00Z", REQUESTS.get(2));
        assertEquals("/api/internal/bahan-baku", REQUESTS.getLast());
        assertEquals(3, bahanRepository.count());
        assertTrue(bahanRepository.existsById("BAH0001"));
    }

    @Test
    void cursorRetainsChangesWithinTheSamePostgresqlMicrosecond() throws Exception {
        String firstTimestamp = "2026-11-24T02:00:00.000000900Z";
        String latestTimestamp = "2026-11-24T02:00:00.000000950Z";
        String first = bahan("BHN0001", "Beras", "Karbohidrat", "GRAM", "AKTIF", firstTimestamp);
        response = request -> ok("[" + first + "]");
        mockMvc.perform(auth(post(BAHAN + "/sinkron"), "ADMIN", null)).andExpect(status().isOk());
        assertEquals(Instant.parse(firstTimestamp), bahanRepository.findById("BHN0001").orElseThrow().getUpdatedAtMbg1());

        String latest = bahan("BHN0002", "Telur", "Protein", "BUTIR", "AKTIF", latestTimestamp);
        response = request -> ok("[" + first + "," + latest + "]");
        assertEquals(1, bahanService.sinkronisasi(false).getJumlahDitambahkan());
        assertEquals("/api/internal/bahan-baku?updatedSince=" + firstTimestamp, REQUESTS.getLast());
        assertEquals(Instant.parse(latestTimestamp), bahanRepository.findById("BHN0002").orElseThrow().getUpdatedAtMbg1());

        assertEquals(0, bahanService.sinkronisasi(false).getJumlahDitambahkan());
        assertEquals("/api/internal/bahan-baku?updatedSince=" + latestTimestamp, REQUESTS.getLast());
    }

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

    @Test
    void minimumOnlyChangesItsColumnAndValidatesPayloadAndAccess() throws Exception {
        bahanRepository.save(BahanBaku.builder()
                .id("BHN0001").nama("Beras").kategori("Karbohidrat").satuan(Satuan.GRAM)
                .status(Status.TIDAK_AKTIF).updatedAtMbg1(Instant.parse("2026-11-24T02:00:00Z")).build());
        BahanBaku before = bahanRepository.findById("BHN0001").orElseThrow();
        for (String invalid : List.of("{}", "{\"stokMinimum\":null}", "{\"stokMinimum\":-0.01}",
                "{\"stokMinimum\":1e400}")) {
            mockMvc.perform(minimum("ADMIN", before.getId(), invalid)).andExpect(status().isBadRequest());
        }
        mockMvc.perform(minimum("ADMIN", "BHN9999", "{\"stokMinimum\":12}")).andExpect(status().isNotFound());
        mockMvc.perform(minimum("ADMIN", before.getId(), "{\"stokMinimum\":7,\"nama\":\"Nama Lain\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data[0].stokMinimum").value(7));
        BahanBaku after = bahanRepository.findById(before.getId()).orElseThrow();
        assertEquals(before.getNama(), after.getNama());
        assertEquals(before.getKategori(), after.getKategori());
        assertEquals(before.getStatus(), after.getStatus());
        assertEquals(before.getSatuan(), after.getSatuan());
        assertEquals(before.getCreatedAt(), after.getCreatedAt());
        assertEquals(before.getUpdatedAt(), after.getUpdatedAt());
        assertEquals(before.getUpdatedAtMbg1(), after.getUpdatedAtMbg1());

        for (String path : List.of(DAPUR, BAHAN)) {
            mockMvc.perform(get(path).contextPath("/api")).andExpect(status().isUnauthorized());
            mockMvc.perform(auth(get(path), "AHLI_GIZI", "DPR0001")).andExpect(status().isForbidden());
            mockMvc.perform(post(path + "/sinkron").contextPath("/api")).andExpect(status().isUnauthorized());
            mockMvc.perform(auth(post(path + "/sinkron"), "KEPALA_SPPG", "DPR0001"))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.message").value("Anda tidak memiliki akses ke resource ini."));
        }
        mockMvc.perform(put(BAHAN + "/BHN0001/stok-minimum").contextPath("/api"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Unauthorized. silakan login terlebih dahulu"));
        mockMvc.perform(minimum("PETUGAS_SPPG", before.getId(), "{}")).andExpect(status().isForbidden());
        assertTrue(REQUESTS.isEmpty());
    }

    private MockHttpServletRequestBuilder minimum(String role, String id, String body) {
        return auth(put(BAHAN + "/{id}/stok-minimum", id), role, "DPR0001")
                .contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private MockHttpServletRequestBuilder auth(MockHttpServletRequestBuilder request, String role, String dapurId) {
        Instant now = Instant.now();
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder().subject("akun-uji").issuer(issuer)
                .issuedAt(now).expiresAt(now.plusSeconds(300)).claim("role", role).claim("nama", "Pengguna Uji");
        if (dapurId != null) {
            claims.claim("dapurId", dapurId);
        }
        NimbusJwtEncoder encoder = new NimbusJwtEncoder(new ImmutableSecret<>(secret.getBytes(StandardCharsets.UTF_8)));
        return request.contextPath("/api").header(HttpHeaders.AUTHORIZATION, "Bearer " + encoder.encode(
                JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims.build())).getTokenValue());
    }

    private static String bahan(String id, String nama, String kategori, String satuan, String status, String waktu) {
        return """
                {"id":"%s","nama":"%s","kategori":"%s","satuan":"%s","status":"%s","updatedAt":"%s"}
                """.formatted(id, nama, kategori, satuan, status, waktu);
    }

    private static UpstreamResponse ok(String data) {
        return new UpstreamResponse(200, data);
    }

    private static HttpServer createServer() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/api/internal/", request -> {
                try (HttpExchange exchange = request) {
                    String query = exchange.getRequestURI().getQuery();
                    REQUESTS.add(exchange.getRequestURI().getPath() + (query == null ? "" : "?" + query));
                    UpstreamResponse result = KEY.equals(exchange.getRequestHeaders().getFirst("X-API-KEY"))
                            && "GET".equals(exchange.getRequestMethod())
                            ? response.apply(exchange) : new UpstreamResponse(401, "[]");
                    byte[] data = ("{\"status\":" + result.status() + ",\"data\":" + result.data() + "}")
                            .getBytes(StandardCharsets.UTF_8);
                    exchange.getResponseHeaders().set("Content-Type", "application/json");
                    exchange.sendResponseHeaders(result.status(), data.length);
                    exchange.getResponseBody().write(data);
                }
            });
            server.start();
            return server;
        } catch (IOException exception) {
            throw new IllegalStateException("Gagal menjalankan server uji", exception);
        }
    }

    private record UpstreamResponse(int status, String data) {}
}
