package apap.ti._6.simbg_2406495911_be.support;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.repositories.BahanBakuRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DapurRepository;
import apap.ti._6.simbg_2406495911_be.services.BahanBakuService;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;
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
import java.util.function.Function;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:master-sync;MODE=PostgreSQL;DB_CLOSE_DELAY=-1")
@ActiveProfiles("test")
@AutoConfigureMockMvc
public abstract class MasterDataSyncTestSupport {
    protected static final String DAPUR = "/api/dapur";
    protected static final String BAHAN = "/api/bahan";
    protected static final String KEY = "master-sync-test-key";
    protected static final String WAKTU_AWAL = "2026-11-24T09:00:00+07:00";
    protected static final String DAPUR_DATA = """
            [
                {"id":"DPR0002","namaDapur":"Dapur Baru","alamat":"Bogor","status":"AKTIF"},
                {"id":"DPR0001","namaDapur":"Dapur Pertama","alamat":"Depok","status":"NONAKTIF"}
            ]
            """;
    protected static final List<String> REQUESTS = new CopyOnWriteArrayList<>();
    protected static volatile Function<HttpExchange, UpstreamResponse> response = request -> ok("[]");
    protected static final HttpServer SERVER = createServer();

    @Autowired protected MockMvc mockMvc;
    @Autowired protected BahanBakuRepository bahanRepository;
    @Autowired protected DapurRepository dapurRepository;
    @Autowired protected BahanBakuService bahanService;
    @Value("${app.jwt.secret}") protected String secret;
    @Value("${app.jwt.issuer}") protected String issuer;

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

    @RegisterExtension
    static final BeforeAllCallback upstreamLifecycle = context ->
            context.getRoot().getStore(ExtensionContext.Namespace.create(MasterDataSyncTestSupport.class))
                    .computeIfAbsent("server", key -> (AutoCloseable) () -> SERVER.stop(0), AutoCloseable.class);

    protected MockHttpServletRequestBuilder minimum(String role, String id, String body) {
        return auth(put(BAHAN + "/{id}/stok-minimum", id), role, "DPR0001")
                .contentType(MediaType.APPLICATION_JSON).content(body);
    }

    protected MockHttpServletRequestBuilder auth(MockHttpServletRequestBuilder request, String role, String dapurId) {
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

    protected static String bahan(String id, String nama, String kategori, String satuan, String status, String waktu) {
        return """
                {"id":"%s","nama":"%s","kategori":"%s","satuan":"%s","status":"%s","updatedAt":"%s"}
                """.formatted(id, nama, kategori, satuan, status, waktu);
    }

    protected static UpstreamResponse ok(String data) {
        return new UpstreamResponse(200, data);
    }

    protected static HttpServer createServer() {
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

    public record UpstreamResponse(int status, String data) {}
}
