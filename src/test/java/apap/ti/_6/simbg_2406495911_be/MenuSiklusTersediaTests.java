package apap.ti._6.simbg_2406495911_be;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;
import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.models.PemakaianBahan;
import apap.ti._6.simbg_2406495911_be.repositories.DapurRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PemakaianBahanRepository;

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
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:menu-tersedia;MODE=PostgreSQL;DB_CLOSE_DELAY=-1")
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class MenuSiklusTersediaTests {
    private static final String TANGGAL = "2026-11-24";
    private static final String PATH = "/api/pemakaian/menu-tersedia";
    private static final String SIMBG1_KEY = "simbg1-test-key";
    private static final Upstream SIMBG1 = new Upstream();
    private static final Upstream SIMBG3 = new Upstream();

    @Autowired private MockMvc mockMvc;
    @Autowired private DapurRepository dapurRepository;
    @Autowired private PemakaianBahanRepository pemakaianBahanRepository;
    @Value("${app.jwt.secret}") private String jwtSecret;
    @Value("${app.jwt.issuer}") private String jwtIssuer;
    @Value("${app.internal-api-key}") private String sharedApiKey;

    @DynamicPropertySource
    static void integrationProperties(DynamicPropertyRegistry registry) {
        registry.add("app.integration.simbg1.url", SIMBG1::url);
        registry.add("app.integration.simbg3.url", SIMBG3::url);
        registry.add("app.integration.simbg1.api-key", () -> SIMBG1_KEY);
        registry.add("app.integration.simbg3.api-key", () -> "");
        registry.add("app.integration.read-timeout", () -> "1s");
    }

    @BeforeEach
    void prepareUpstreams() {
        SIMBG1.reset();
        SIMBG3.reset();
    }

    @AfterAll
    static void stopUpstreams() {
        SIMBG1.close();
        SIMBG3.close();
    }

    @Test
    void adminReceivesApprovedMenusAcrossSchoolsFilteredByUsageInSelectedKitchen() throws Exception {
        SIMBG3.reply = request -> ok("""
                [{"sekolahId":"SKL0001","namaSekolah":"SD Agam","dapurId":"DPR0001"},
                 {"sekolahId":"SKL0002","namaSekolah":"SMP Agam","dapurId":"DPR0001"}]
                """);
        SIMBG1.reply = request -> request.query().contains("SKL0001")
                ? ok("[" + menu("MSK0001", "SKL0001") + "," + menu("MSK0002", "SKL0001") + "]")
                : ok("[" + menu("MSK0003", "SKL0002") + "," + menu("MSK0004", "SKL0002") + "]");
        Dapur selected = createDapur("DPR0001");
        Dapur another = createDapur("DPR0002");
        savePemakaian("PMK0001", selected, "MSK0001", StatusPemakaian.DRAFT);
        savePemakaian("PMK0002", selected, "MSK0002", StatusPemakaian.DIBATALKAN);
        savePemakaian("PMK0003", selected, "MSK0003", StatusPemakaian.DIKONFIRMASI);
        savePemakaian("PMK0004", another, "MSK0004", StatusPemakaian.DRAFT);

        mockMvc.perform(menuRequest("ADMIN", null).param("dapurId", selected.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].menuSiklusId").value("MSK0002"))
                .andExpect(jsonPath("$.data[0].namaMenu").value("Menu MSK0002"))
                .andExpect(jsonPath("$.data[0].tanggal").value(TANGGAL))
                .andExpect(jsonPath("$.data[0].sekolahId").value("SKL0001"))
                .andExpect(jsonPath("$.data[0].namaSekolah").value("SD Agam"))
                .andExpect(jsonPath("$.data[0].targetPenerima").value(350))
                .andExpect(jsonPath("$.data[1].menuSiklusId").value("MSK0004"))
                .andExpect(jsonPath("$.data[1].namaSekolah").value("SMP Agam"));

        assertEquals(List.of(new Request("/api/internal/pemetaan-sekolah", "dapurId=DPR0001",
                "GET", sharedApiKey, null)), SIMBG3.requests);
        assertEquals(List.of(
                new Request("/api/internal/menu-siklus", "sekolahId=SKL0001&tanggal=" + TANGGAL + "&status=DISETUJUI",
                        "GET", SIMBG1_KEY, null),
                new Request("/api/internal/menu-siklus", "sekolahId=SKL0002&tanggal=" + TANGGAL + "&status=DISETUJUI",
                        "GET", SIMBG1_KEY, null)), SIMBG1.requests);
    }

    @Test
    void petugasUsesOnlyJwtKitchenAndEmptyResultsAreSuccessful() throws Exception {
        mockMvc.perform(menuRequest("PETUGAS_SPPG", "DPR0001").param("dapurId", "DPR0002"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data").isEmpty());
        assertEquals("dapurId=DPR0001", SIMBG3.requests.getFirst().query());
        assertTrue(SIMBG1.requests.isEmpty());

        SIMBG3.reply = request -> ok("[{\"sekolahId\":\"SKL0001\",\"namaSekolah\":\"SD Agam\"}]");
        mockMvc.perform(menuRequest("PETUGAS_SPPG", "DPR0001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data").isEmpty());
        assertEquals(1, SIMBG1.requests.size());
    }

    @Test
    void authorizationAndParameterValidationHappenBeforeUpstreamRequests() throws Exception {
        for (String invalid : List.of("", "Bearer token-tidak-valid")) {
            mockMvc.perform(get(PATH).contextPath("/api").header(HttpHeaders.AUTHORIZATION, invalid))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value("Unauthorized. silakan login terlebih dahulu"));
        }
        for (String role : List.of("KOORDINATOR_BGN", "KEPALA_SPPG", "AHLI_GIZI", "OPERATOR_SEKOLAH")) {
            mockMvc.perform(get(PATH).contextPath("/api")
                            .header(HttpHeaders.AUTHORIZATION, authorization(role, "DPR0001")))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.message").value("Anda tidak memiliki akses ke resource ini."));
        }
        mockMvc.perform(menuRequest("PETUGAS_SPPG", null))
                .andExpect(status().isForbidden());
        for (String dapurId : List.of("", " ")) {
            mockMvc.perform(menuRequest("ADMIN", null).param("dapurId", dapurId))
                    .andExpect(status().isBadRequest());
        }
        mockMvc.perform(menuRequest("ADMIN", null)).andExpect(status().isBadRequest());
        mockMvc.perform(get(PATH).contextPath("/api").param("dapurId", "DPR0001")
                        .header(HttpHeaders.AUTHORIZATION, authorization("ADMIN", null)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get(PATH).contextPath("/api").param("tanggal", "24-11-2026").param("dapurId", "DPR0001")
                        .header(HttpHeaders.AUTHORIZATION, authorization("ADMIN", null)))
                .andExpect(status().isBadRequest());
        assertTrue(SIMBG1.requests.isEmpty());
        assertTrue(SIMBG3.requests.isEmpty());
    }

    @Test
    void upstreamHttpFailuresAndTimeoutsReturn503WithoutPartialResults() throws Exception {
        SIMBG3.reply = request -> new Reply(503, "[]", 0);
        assertUnavailable("SIMBG3");
        SIMBG3.reply = request -> new Reply(200, "[]", 2_000);
        assertUnavailable("SIMBG3");
        assertTrue(SIMBG1.requests.isEmpty());

        SIMBG3.reply = request -> ok("[{\"sekolahId\":\"SKL0001\",\"namaSekolah\":\"SD Agam\"},"
                + "{\"sekolahId\":\"SKL0002\",\"namaSekolah\":\"SMP Agam\"}]");
        SIMBG1.reply = request -> request.query().contains("SKL0001")
                ? ok("[" + menu("MSK0001", "SKL0001") + "]")
                : new Reply(500, "[]", 0);
        assertUnavailable("SIMBG1");
        SIMBG1.reply = request -> new Reply(200, "[]", 2_000);
        assertUnavailable("SIMBG1");
    }

    private void assertUnavailable(String service) throws Exception {
        mockMvc.perform(menuRequest("ADMIN", null).param("dapurId", "DPR0001"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503))
                .andExpect(jsonPath("$.message").value(service + " tidak dapat dihubungi"))
                .andExpect(jsonPath("$.data").isEmpty());
    }

    private MockHttpServletRequestBuilder menuRequest(String role, String dapurId) {
        return get(PATH).contextPath("/api").param("tanggal", TANGGAL)
                .header(HttpHeaders.AUTHORIZATION, authorization(role, dapurId));
    }

    private String authorization(String role, String dapurId) {
        Instant now = Instant.now();
        var claims = JwtClaimsSet.builder().issuer(jwtIssuer).subject("akun-uji").issuedAt(now)
                .expiresAt(now.plusSeconds(300)).claim("role", role).claim("nama", "Pengguna Uji");
        if (dapurId != null) {
            claims.claim("dapurId", dapurId);
        }
        var key = new SecretKeySpec(jwtSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        return "Bearer " + new NimbusJwtEncoder(new ImmutableSecret<>(key)).encode(
                JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims.build())).getTokenValue();
    }

    private Dapur createDapur(String id) {
        return dapurRepository.save(Dapur.builder().id(id).nama("Dapur " + id)
                .lokasi("Agam").status(Status.AKTIF).build());
    }

    private void savePemakaian(String id, Dapur dapur, String menuId, StatusPemakaian status) {
        pemakaianBahanRepository.save(PemakaianBahan.builder()
                .id(id).dapur(dapur).menuSiklusId(menuId).status(status).build());
    }

    private static Reply ok(String data) {
        return new Reply(200, data, 0);
    }

    private static String menu(String id, String sekolahId) {
        return """
                {"menuSiklusId":"%s","resepId":"RSP0001","namaMenu":"Menu %s","tanggal":"%s",
                "sekolahId":"%s","targetPenerima":350,"status":"DISETUJUI"}
                """.formatted(id, id, TANGGAL, sekolahId);
    }

    private record Request(String path, String query, String method, String apiKey, String authorization) {}

    private record Reply(int status, String data, long delayMs) {}

    private static class Upstream implements AutoCloseable {
        final List<Request> requests = new CopyOnWriteArrayList<>();
        private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
        private final HttpServer server;
        volatile Function<Request, Reply> reply;

        Upstream() {
            try {
                server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
                server.setExecutor(executor);
                server.createContext("/", this::handle);
                server.start();
            } catch (IOException exception) {
                throw new IllegalStateException(exception);
            }
        }

        String url() {
            return "http://127.0.0.1:" + server.getAddress().getPort();
        }

        void reset() {
            requests.clear();
            reply = request -> ok("[]");
        }

        private void handle(HttpExchange exchange) throws IOException {
            try (exchange) {
                var request = new Request(exchange.getRequestURI().getPath(), exchange.getRequestURI().getQuery(),
                        exchange.getRequestMethod(), exchange.getRequestHeaders().getFirst("X-API-KEY"),
                        exchange.getRequestHeaders().getFirst(HttpHeaders.AUTHORIZATION));
                requests.add(request);
                Reply response = reply.apply(request);
                Thread.sleep(response.delayMs());
                byte[] body = """
                        {"status":%d,"message":"Upstream response","data":%s}
                        """.formatted(response.status(), response.data()).getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(response.status(), body.length);
                exchange.getResponseBody().write(body);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
        }

        @Override
        public void close() {
            server.stop(0);
            executor.shutdownNow();
        }
    }
}
