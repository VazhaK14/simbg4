package apap.ti._6.simbg_2406495911_be.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.enums.bahanbaku.Satuan;
import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;
import apap.ti._6.simbg_2406495911_be.models.BahanBaku;
import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.models.DetailPemakaianBahan;
import apap.ti._6.simbg_2406495911_be.models.PemakaianBahan;
import apap.ti._6.simbg_2406495911_be.repositories.BahanBakuRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DapurRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PemakaianBahanRepository;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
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
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.spec.SecretKeySpec;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;

@Tag("integration")
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:menu-tersedia;MODE=PostgreSQL;DB_CLOSE_DELAY=-1")
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class PemakaianBahanControllerIntegrationTests {
    private static final String TANGGAL = "2026-11-24";
    private static final String PATH = "/api/pemakaian/menu-tersedia";
    private static final String LIST_PATH = "/api/pemakaian";
    private static final String CREATE_PATH = "/api/pemakaian/create";
    private static final String MAPPING = "[{\"sekolahId\":\"SKL0001\",\"namaSekolah\":\"SD Agam\"}]";
    private static final String MENU_BODY = "{\"menuSiklusId\":\"MSK0001\"}";
    private static final String SIMBG1_KEY = "simbg1-test-key";
    private static final Upstream SIMBG1 = new Upstream();
    private static final Upstream SIMBG3 = new Upstream();

    @Autowired private MockMvc mockMvc;
    @Autowired private DapurRepository dapurRepository;
    @Autowired private PemakaianBahanRepository pemakaianBahanRepository;
    @Autowired private BahanBakuRepository bahanBakuRepository;
    @Autowired private EntityManager entityManager;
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
                ? ok("[" + menu("MSK0001", "SKL0001", "DISETUJUI") + ","
                        + upstreamWithId(menu("MSK0002", "SKL0001", "Disetujui")) + "]")
                : ok("[" + menu("MSK0003", "SKL0002", "DISETUJUI") + ","
                        + menu("MSK0004", "SKL0002", "DISETUJUI") + "]");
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
                .andExpect(jsonPath("$.data[0].id").doesNotExist())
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
                ? ok("[" + menu("MSK0001", "SKL0001", "DISETUJUI") + "]")
                : new Reply(500, "[]", 0);
        assertUnavailable("SIMBG1");
        SIMBG1.reply = request -> new Reply(200, "[]", 2_000);
        assertUnavailable("SIMBG1");
    }

    @Test
    void petugasCreatesDraftWithDefaultPortionsAndPersistsActorAndDetails() throws Exception {
        LocalDate today = jakartaToday();
        createDapur("DPR0001");
        createBahan("BHN0001", Satuan.GRAM);
        createBahan("BHN0002", Satuan.MILILITER);
        SIMBG3.reply = request -> ok(MAPPING);
        SIMBG1.reply = request -> ok(request.path().equals("/api/menu/MSK0001")
                ? detailMenu(today, "Disetujui")
                : resep("GRAM", 15, "MILILITER", 20));

        String body = "{\"menuSiklusId\":\"MSK0001\",\"dapurId\":\"DPR0002\"}";
        String authorization = mockMvc.perform(createRequest("PETUGAS_SPPG", "DPR0001", body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.data[0].id").value(org.hamcrest.Matchers.matchesPattern("PMK[0-9]{4,}")))
                .andExpect(jsonPath("$.data[0].dapurId").value("DPR0001"))
                .andExpect(jsonPath("$.data[0].menuSiklusId").value("MSK0001"))
                .andExpect(jsonPath("$.data[0].namaMenu").value("Menu Produksi"))
                .andExpect(jsonPath("$.data[0].tanggalProduksi").value(today.toString()))
                .andExpect(jsonPath("$.data[0].status").value("DRAFT"))
                .andExpect(jsonPath("$.data[0].jumlahPorsi").value(50))
                .andExpect(jsonPath("$.data[0].dibuatOleh").value("akun-uji"))
                .andExpect(jsonPath("$.data[0].namaPembuat").value("Pengguna Uji"))
                .andExpect(jsonPath("$.data[0].detail.length()").value(2))
                .andExpect(jsonPath("$.data[0].detail[0].id").value(org.hamcrest.Matchers.matchesPattern("DPM[0-9]{4,}")))
                .andExpect(jsonPath("$.data[0].detail[0].jumlahKebutuhan").value(7.5))
                .andExpect(jsonPath("$.data[0].detail[0].jumlahDipakai").value(0))
                .andExpect(jsonPath("$.data[0].detail[0].stokLayak").value(0))
                .andExpect(jsonPath("$.data[0].detail[0].kekurangan").value(7.5))
                .andExpect(jsonPath("$.data[0].detail[1].jumlahKebutuhan").value(10.0))
                .andExpect(jsonPath("$.data[0].detail[1].satuan").value("MILILITER"))
                .andReturn().getRequest().getHeader(HttpHeaders.AUTHORIZATION);

        assertEquals(List.of(
                new Request("/api/menu/MSK0001", null, "GET", null, authorization),
                new Request("/api/internal/menu-siklus/MSK0001/kebutuhan-bahan",
                        null, "GET", SIMBG1_KEY, null)), SIMBG1.requests);
        assertEquals("dapurId=DPR0001", SIMBG3.requests.getFirst().query());
        entityManager.flush();
        entityManager.clear();
        PemakaianBahan saved = pemakaianBahanRepository.findAll().getFirst();
        assertEquals(today, saved.getTanggalProduksi());
        assertEquals("akun-uji", saved.getDibuatOleh());
        assertEquals(StatusPemakaian.DRAFT, saved.getStatus());
        assertEquals(2, countDetails());
    }

    @Test
    void usesAdminKitchenFromBodyAndRoundsDiscreteIngredientsBeforeRejectingDuplicates() throws Exception {
        Dapur dapur = createDapur("DPR0001");
        createDapur("DPR0002");
        createBahan("BHN0001", Satuan.BUTIR);
        createBahan("BHN0002", Satuan.BUNGKUS);
        savePemakaian("PMK9001", dapur, "MSK0001", StatusPemakaian.DIBATALKAN);
        SIMBG3.reply = request -> ok("dapurId=DPR0001".equals(request.query()) ? MAPPING : "[]");
        SIMBG1.reply = request -> ok(request.path().equals("/api/menu/MSK0001")
                ? detailMenu(jakartaToday(), "DISETUJUI")
                : resep("BUTIR", 17, "BUNGKUS", 21));

        String body = "{\"menuSiklusId\":\"MSK0001\",\"jumlahPorsi\":40,\"dapurId\":\"DPR0001\"}";
        mockMvc.perform(createRequest("ADMIN", null, body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data[0].jumlahPorsi").value(40))
                .andExpect(jsonPath("$.data[0].dapurId").value("DPR0001"))
                .andExpect(jsonPath("$.data[0].detail[0].jumlahKebutuhan").value(7.0))
                .andExpect(jsonPath("$.data[0].detail[1].jumlahKebutuhan").value(9.0));
        mockMvc.perform(createRequest("ADMIN", null, body)).andExpect(status().isConflict());
        assertEquals(2, pemakaianBahanRepository.count());
        assertEquals(2, countDetails());
    }

    @Test
    void rejectsUnauthenticatedUnauthorizedAndInvalidCreateRequestsBeforeCallingUpstream() throws Exception {
        mockMvc.perform(post(CREATE_PATH).contextPath("/api"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Unauthorized. silakan login terlebih dahulu"));
        for (String role : List.of("KEPALA_SPPG", "AHLI_GIZI", "KOORDINATOR_BGN", "OPERATOR_SEKOLAH")) {
            mockMvc.perform(createRequest(role, "DPR0001", "{"))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.message").value("Anda tidak memiliki akses ke resource ini."));
        }
        for (String invalid : List.of("{}", "{\"menuSiklusId\":\"MSK0001\",\"jumlahPorsi\":0}",
                "{\"menuSiklusId\":\"MSK0001\",\"jumlahPorsi\":-1}")) {
            mockMvc.perform(createRequest("PETUGAS_SPPG", "DPR0001", invalid))
                    .andExpect(status().isBadRequest());
        }
        mockMvc.perform(createRequest("ADMIN", null, MENU_BODY).param("dapurId", "DPR0001"))
                .andExpect(status().isBadRequest());
        assertTrue(SIMBG1.requests.isEmpty());
        assertTrue(SIMBG3.requests.isEmpty());
    }

    @Test
    void rejectsMissingUnapprovedPastAndOutOfScopeMenusAndUpstreamTimeoutsWithoutWriting() throws Exception {
        LocalDate today = jakartaToday();
        createDapur("DPR0001");
        SIMBG1.reply = request -> new Reply(404, "[]", 0);
        mockMvc.perform(createRequest("PETUGAS_SPPG", "DPR0001", MENU_BODY)).andExpect(status().isNotFound());
        SIMBG1.reply = request -> ok(detailMenu(today, "REVIEW"));
        mockMvc.perform(createRequest("PETUGAS_SPPG", "DPR0001", MENU_BODY)).andExpect(status().isConflict());
        SIMBG1.reply = request -> ok(detailMenu(today.minusDays(1), "DISETUJUI"));
        mockMvc.perform(createRequest("PETUGAS_SPPG", "DPR0001", MENU_BODY)).andExpect(status().isBadRequest());
        SIMBG1.reply = request -> ok(detailMenu(today, "DISETUJUI"));
        mockMvc.perform(createRequest("PETUGAS_SPPG", "DPR0001", MENU_BODY)).andExpect(status().isConflict());
        SIMBG1.reply = request -> new Reply(403, "null", 0);
        mockMvc.perform(createRequest("PETUGAS_SPPG", "DPR0001", MENU_BODY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Menu siklus berada di luar cakupan dapur petugas"));
        SIMBG1.reply = request -> new Reply(500, "[]", 0);
        mockMvc.perform(createRequest("PETUGAS_SPPG", "DPR0001", MENU_BODY))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("SIMBG1 tidak dapat dihubungi"));
        SIMBG1.reply = request -> new Reply(200, "[]", 2_000);
        mockMvc.perform(createRequest("PETUGAS_SPPG", "DPR0001", MENU_BODY))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("SIMBG1 tidak dapat dihubungi"));
        SIMBG3.reply = request -> ok(MAPPING);
        SIMBG1.reply = request -> request.path().equals("/api/menu/MSK0001")
                ? ok(detailMenu(today, "Disetujui"))
                : new Reply(200, "[]", 2_000);
        mockMvc.perform(createRequest("PETUGAS_SPPG", "DPR0001", MENU_BODY))
                .andExpect(status().isServiceUnavailable());
        assertEquals(0, pemakaianBahanRepository.count());
        assertEquals(0, countDetails());
    }

    @Test
    void listsUsageByProductionDateWithFiltersAndKitchenScope() throws Exception {
        Dapur first = createDapur("DPR0001");
        Dapur second = createDapur("DPR0002");
        saveDaftarPemakaian("PMK0002", first, "2026-11-10", StatusPemakaian.DRAFT);
        saveDaftarPemakaian("PMK0001", first, "2026-11-30", StatusPemakaian.DIKONFIRMASI);
        saveDaftarPemakaian("PMK0003", second, "2026-11-20", StatusPemakaian.DIBATALKAN);
        savePemakaian("PMK0004", first, "MSK0004", StatusPemakaian.DRAFT);

        for (String role : List.of("ADMIN", "KOORDINATOR_BGN")) {
            mockMvc.perform(listRequest(role, null))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value(200))
                    .andExpect(jsonPath("$.message").value("Success"))
                    .andExpect(jsonPath("$.data[*].id").value(org.hamcrest.Matchers.contains(
                            "PMK0001", "PMK0003", "PMK0002", "PMK0004")))
                    .andExpect(jsonPath("$.data[0].namaDapur").value(first.getNama()))
                    .andExpect(jsonPath("$.data[0].namaMenu").value("Menu PMK0001"))
                    .andExpect(jsonPath("$.data[0].tanggalProduksi").value("2026-11-30"))
                    .andExpect(jsonPath("$.data[0].jumlahPorsi").value(120))
                    .andExpect(jsonPath("$.data[0].status").value("DIKONFIRMASI"))
                    .andExpect(jsonPath("$.data[0].namaPembuat").value("Pengguna Uji"));
        }

        for (String role : List.of("KEPALA_SPPG", "PETUGAS_SPPG", "AHLI_GIZI")) {
            mockMvc.perform(listRequest(role, "DPR0001").param("dapurId", "DPR0002"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data[*].id").value(org.hamcrest.Matchers.contains(
                            "PMK0001", "PMK0002", "PMK0004")));
        }
        mockMvc.perform(listRequest("ADMIN", null).param("status", "DRAFT")
                        .param("tanggalMulai", "2026-11-10").param("tanggalSelesai", "2026-11-10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].id").value(org.hamcrest.Matchers.contains("PMK0002")));
        mockMvc.perform(listRequest("ADMIN", null).param("tanggalMulai", "2026-11-20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].id").value(org.hamcrest.Matchers.contains("PMK0001", "PMK0003")));
        mockMvc.perform(listRequest("ADMIN", null).param("tanggalSelesai", "2026-11-20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].id").value(org.hamcrest.Matchers.contains("PMK0003", "PMK0002")));
        mockMvc.perform(listRequest("AHLI_GIZI", "DPR0001").param("status", "DIBATALKAN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data").isEmpty());
        assertTrue(SIMBG1.requests.isEmpty());
        assertTrue(SIMBG3.requests.isEmpty());
    }

    @Test
    void usageListRejectsInvalidFiltersAndUsesTheStandardAuthorizationErrors() throws Exception {
        mockMvc.perform(get(LIST_PATH).contextPath("/api"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Unauthorized. silakan login terlebih dahulu"));
        mockMvc.perform(get(LIST_PATH).contextPath("/api")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token-tidak-valid"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(listRequest("OPERATOR_SEKOLAH", null))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Anda tidak memiliki akses ke resource ini."));
        mockMvc.perform(listRequest("KEPALA_SPPG", null))
                .andExpect(status().isForbidden());

        for (Map<String, String> filter : List.of(
                Map.of("status", "AKTIF"), Map.of("status", ""), Map.of("tanggalMulai", ""),
                Map.of("tanggalMulai", "2026-02-30"), Map.of("tanggalSelesai", "2026-11-30T00:00:00"),
                Map.of("tanggalMulai", "2026-11-30", "tanggalSelesai", "2026-11-01"))) {
            MockHttpServletRequestBuilder request = listRequest("ADMIN", null);
            filter.forEach(request::param);
            mockMvc.perform(request).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400));
        }
    }

    private MockHttpServletRequestBuilder listRequest(String role, String dapurId) {
        return get(LIST_PATH).contextPath("/api")
                .header(HttpHeaders.AUTHORIZATION, authorization(role, dapurId));
    }

    private void saveDaftarPemakaian(String id, Dapur dapur, String tanggal, StatusPemakaian status) {
        pemakaianBahanRepository.save(PemakaianBahan.builder()
                .id(id).dapur(dapur).menuSiklusId("MSK-" + id).namaMenu("Menu " + id)
                .tanggalProduksi(LocalDate.parse(tanggal)).jumlahPorsi(120).status(status)
                .dibuatOleh("akun-uji").namaPembuat("Pengguna Uji").build());
    }

    private MockHttpServletRequestBuilder createRequest(String role, String dapurId, String body) {
        return post(CREATE_PATH).contextPath("/api").contentType(MediaType.APPLICATION_JSON).content(body)
                .header(HttpHeaders.AUTHORIZATION, authorization(role, dapurId));
    }

    private long countDetails() {
        return entityManager.createQuery("SELECT COUNT(detail) FROM DetailPemakaianBahan detail", Long.class)
                .getSingleResult();
    }

    private void createBahan(String id, Satuan satuan) {
        bahanBakuRepository.save(BahanBaku.builder().id(id).nama(id).kategori("Bahan Uji")
                .satuan(satuan).stokMinimum(0).status(Status.AKTIF).build());
    }

    private static LocalDate jakartaToday() {
        return LocalDate.now(ZoneId.of("Asia/Jakarta"));
    }

    private static String detailMenu(LocalDate tanggal, String status) {
        return """
                {"id":"MSK0001","resepNamaMenu":"Menu Produksi","tanggal":"%s","sekolahId":"SKL0001",
                 "status":"%s","targetPenerima":50}
                """.formatted(tanggal, status);
    }

    private static String resep(String satuanPertama, int jumlahPertama, String satuanKedua, int jumlahKedua) {
        return """
                {"id":"MSK0001","resepId":"RSP0001","namaMenu":"Menu Produksi",
                 "targetPenerima":50,"targetPorsiResep":100,
                 "bahan":[{"bahanBakuId":"BHN0001","jumlahUntukTargetPorsi":%d,"satuan":"%s"},
                          {"bahanBakuId":"BHN0002","jumlahUntukTargetPorsi":%d,"satuan":"%s"}]}
                """.formatted(jumlahPertama, satuanPertama, jumlahKedua, satuanKedua);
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
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder().issuer(jwtIssuer).subject("akun-uji").issuedAt(now)
                .expiresAt(now.plusSeconds(300)).claim("role", role).claim("nama", "Pengguna Uji");
        if (dapurId != null) {
            claims.claim("dapurId", dapurId);
        }
        SecretKeySpec key = new SecretKeySpec(jwtSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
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

    private static String upstreamWithId(String data) {
        return data.replace("\"menuSiklusId\":", "\"id\":");
    }

    private static String menu(String id, String sekolahId, String status) {
        return """
                {"menuSiklusId":"%s","resepId":"RSP0001","namaMenu":"Menu %s","tanggal":"%s",
                "sekolahId":"%s","targetPenerima":350,"status":"%s"}
                """.formatted(id, id, TANGGAL, sekolahId, status);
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
                Request request = new Request(exchange.getRequestURI().getPath(), exchange.getRequestURI().getQuery(),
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
