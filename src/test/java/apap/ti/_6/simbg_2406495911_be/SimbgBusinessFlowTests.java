package apap.ti._6.simbg_2406495911_be;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import apap.ti._6.simbg_2406495911_be.dto.requests.batchpersediaan.KeluarkanPersediaanRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.mutasistok.CreatePenyesuaianStokRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.pemasok.CreatePemasokRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.penerimaanbarang.CatatDetailPenerimaanRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.penerimaanbarang.CatatPenerimaanRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.pesananpembelian.CreateDetailPesananRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.pesananpembelian.CreatePesananRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.pesananpembelian.UpdatePesananRequest;
import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.enums.bahanbaku.Satuan;
import apap.ti._6.simbg_2406495911_be.enums.batchpersediaan.StatusMasaSimpan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Alasan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Jenis;
import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;
import apap.ti._6.simbg_2406495911_be.enums.pesananpembelian.StatusPesanan;
import apap.ti._6.simbg_2406495911_be.exceptions.pemasok.InvalidPemasokStateException;
import apap.ti._6.simbg_2406495911_be.exceptions.penerimaanbarang.InvalidPenerimaanRequestException;
import apap.ti._6.simbg_2406495911_be.exceptions.pesananpembelian.InvalidPesananRequestException;
import apap.ti._6.simbg_2406495911_be.exceptions.pesananpembelian.InvalidPesananStateException;
import apap.ti._6.simbg_2406495911_be.models.BahanBaku;
import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;
import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.models.DetailPesananPembelian;
import apap.ti._6.simbg_2406495911_be.models.MutasiStok;
import apap.ti._6.simbg_2406495911_be.models.Pemasok;
import apap.ti._6.simbg_2406495911_be.models.PemakaianBahan;
import apap.ti._6.simbg_2406495911_be.models.PenerimaanBarang;
import apap.ti._6.simbg_2406495911_be.models.PesananPembelian;
import apap.ti._6.simbg_2406495911_be.repositories.BahanBakuRepository;
import apap.ti._6.simbg_2406495911_be.repositories.BatchPersediaanRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DapurRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DetailPesananPembelianRepository;
import apap.ti._6.simbg_2406495911_be.repositories.MutasiStokRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PemakaianBahanRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PenerimaanBarangRepository;
import apap.ti._6.simbg_2406495911_be.services.BatchPersediaanService;
import apap.ti._6.simbg_2406495911_be.services.PemasokService;
import apap.ti._6.simbg_2406495911_be.services.PenerimaanBarangService;
import apap.ti._6.simbg_2406495911_be.services.mutasistok.MutasiStokService;
import apap.ti._6.simbg_2406495911_be.services.pesananpembelian.PesananPembelianService;
import apap.ti._6.simbg_2406495911_be.utils.MasaSimpanUtil;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import tools.jackson.databind.ObjectMapper;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@AutoConfigureMockMvc
@Import(SimbgBusinessFlowTests.MethodSecurityTestConfig.class)
class SimbgBusinessFlowTests {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private EntityManager entityManager;
    @Autowired private DapurRepository dapurRepository;
    @Autowired private BahanBakuRepository bahanBakuRepository;
    @Autowired private DetailPesananPembelianRepository detailPesananPembelianRepository;
    @Autowired private BatchPersediaanRepository batchPersediaanRepository;
    @Autowired private MutasiStokRepository mutasiStokRepository;
    @Autowired private PemakaianBahanRepository pemakaianBahanRepository;
    @Autowired private PenerimaanBarangRepository penerimaanBarangRepository;
    @Autowired private PemasokService pemasokService;
    @Autowired private PesananPembelianService pesananPembelianService;
    @Autowired private PenerimaanBarangService penerimaanBarangService;
    @Autowired private BatchPersediaanService batchPersediaanService;
    @Autowired private MutasiStokService mutasiStokService;
    @Value("${app.jwt.secret}") private String jwtSecret;
    @Value("${app.jwt.issuer}") private String jwtIssuer;
    @Value("${app.internal-api-key}") private String internalApiKey;

    private Dapur dapur;
    private Pemasok pemasok;
    private BahanBaku beras;
    private BahanBaku telur;
    private String adminAuthorization;

    @BeforeEach
    void setUp() {
        adminAuthorization = authorization("ADMIN", null);
        dapur =
                dapurRepository.save(
                        Dapur.builder()
                                .id("DPR0001")
                                .nama("SPPG Test")
                                .lokasi("Depok")
                                .status(Status.AKTIF)
                                .direplikasiSimbg3(true)
                                .build());
        pemasok =
                pemasokService.addPemasok(
                        apap.ti._6.simbg_2406495911_be.dto.requests.pemasok.CreatePemasokRequest
                                .builder()
                                .nama("Pemasok Test")
                                .alamat("Depok")
                                .telepon("08123456789")
                                .email("test@example.com")
                                .build());
        beras = saveBahan("BAH0001", "Beras", Satuan.KG, Status.AKTIF);
        telur = saveBahan("BAH0002", "Telur", Satuan.PCS, Status.AKTIF);
    }

    @Test
    void createPesananCalculatesTotalAndRejectsDuplicateOrInactiveReferences() {
        PesananPembelian pesanan = createPesanan(10, 10);
        assertEquals(StatusPesanan.DIPESAN, pesanan.getStatus());
        assertEquals(350_000, pesanan.getTotalPesanan());
        assertEquals(
                2, detailPesananPembelianRepository.findAllByPesananId(pesanan.getId()).size());

        CreatePesananRequest duplicateRequest =
                basePesananRequest(
                        List.of(detail(beras.getId(), 1, 1), detail(beras.getId(), 2, 2)));
        assertThrows(
                InvalidPesananRequestException.class,
                () -> pesananPembelianService.createPesanan(duplicateRequest));

        telur.setStatus(Status.TIDAK_AKTIF);
        assertThrows(
                InvalidPesananRequestException.class,
                () ->
                        pesananPembelianService.createPesanan(
                                basePesananRequest(List.of(detail(telur.getId(), 1, 1)))));
    }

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

        var response = mockMvc.perform(
                        post("/pesanan/create").header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                                .contentType("application/json").content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.data[0].status").value("DIPESAN"))
                .andReturn().getResponse();
        var order = objectMapper.readTree(response.getContentAsString()).path("data").get(0);
        String id = order.path("id").asText();
        assertTrue(id.matches("PO\\d{4}"));
        assertEquals(9_007_199_254_741_003L, order.path("totalPesanan").asLong());

        entityManager.flush();
        entityManager.clear();
        PesananPembelian savedOrder = pesananPembelianService.findById(id);
        assertEquals(9_007_199_254_741_003L, savedOrder.getTotalPesanan());
        var subtotals = getDetails(savedOrder).stream()
                .map(DetailPesananPembelian::getSubtotal).sorted().toList();
        assertEquals(List.of(10L, 9_007_199_254_741_003L - 10), subtotals);
    }

    @Test
    void createPesananEndpointRejectsInvalidDatesAndOverflow() throws Exception {
        var invalidDate = basePesananRequest(List.of(detail(beras.getId(), 1, 1)));
        invalidDate.setEstimasiTiba(invalidDate.getTanggalPesanan().minusDays(1));
        var subtotalOverflow = basePesananRequest(List.of(detail(beras.getId(), 2, Long.MAX_VALUE)));
        var totalOverflow = basePesananRequest(List.of(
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
    void legacyOrderRemainsReadableWithoutStoredAmounts() {
        String id = createPesanan(10, 10).getId();
        entityManager.flush();
        entityManager.createNativeQuery("UPDATE pesanan_pembelian SET total_pesanan = NULL")
                .executeUpdate();
        entityManager.createNativeQuery("UPDATE detail_pesanan_pembelian SET subtotal = NULL")
                .executeUpdate();
        entityManager.clear();

        var response = pesananPembelianService.getDetailPesanan(id);
        assertEquals(350_000L, response.getPesanan().getTotalPesanan());
        assertEquals(List.of(100_000L, 250_000L), response.getDetailPesanan().stream()
                .map(detail -> detail.getSubtotal()).sorted().toList());
    }

    @Test
    void updateAndCancelAreBlockedAfterReceiving() {
        PesananPembelian pesanan = createPesanan(10, 10);
        List<DetailPesananPembelian> details = getDetails(pesanan);
        receive(
                pesanan,
                LocalDateTime.now().minusMinutes(1),
                List.of(received(details.getFirst(), 2, LocalDate.now().plusDays(10))));

        UpdatePesananRequest update =
                UpdatePesananRequest.builder()
                        .pemasokId(pemasok.getId())
                        .estimasiTiba(LocalDate.now().plusDays(2))
                        .createDetailPesananRequest(List.of(detail(beras.getId(), 5, 20_000)))
                        .build();
        assertThrows(
                InvalidPesananStateException.class,
                () -> pesananPembelianService.updatePesanan(update, pesanan.getId()));
        assertThrows(
                InvalidPesananStateException.class,
                () -> pesananPembelianService.deletePesanan(pesanan.getId()));
    }

    @Test
    void partialReceivingCreatesBatchesMutationsAndCompletesOrder() {
        PesananPembelian pesanan = createPesanan(10, 10);
        List<DetailPesananPembelian> details = getDetails(pesanan);
        receive(
                pesanan,
                LocalDateTime.now().minusMinutes(2),
                List.of(
                        received(details.get(0), 5, LocalDate.now().plusDays(3)),
                        rejected(details.get(1), 2)));

        assertEquals(StatusPesanan.SEBAGIAN_DITERIMA, pesanan.getStatus());
        assertEquals(1, batchPersediaanRepository.count());
        assertEquals(1, mutasiStokRepository.count());

        receive(
                pesanan,
                LocalDateTime.now().minusMinutes(1),
                List.of(
                        received(details.get(0), 5, LocalDate.now().plusDays(4)),
                        received(details.get(1), 10, LocalDate.now().plusDays(8))));

        assertEquals(StatusPesanan.SELESAI, pesanan.getStatus());
        assertEquals(3, batchPersediaanRepository.count());
        assertEquals(3, mutasiStokRepository.count());
        assertTrue(
                pesananPembelianService
                        .getDetailPesanan(pesanan.getId())
                        .getDetailPesanan()
                        .stream()
                        .allMatch(detail -> detail.getSisaJumlah() == 0));
    }

    @Test
    void rejectedOnlyReceivingDoesNotCreateStock() {
        PesananPembelian pesanan = createPesanan(10, 10);
        DetailPesananPembelian detail = getDetails(pesanan).getFirst();
        receive(pesanan, LocalDateTime.now().minusMinutes(1), List.of(rejected(detail, 3)));

        assertEquals(StatusPesanan.SEBAGIAN_DITERIMA, pesanan.getStatus());
        assertEquals(0, batchPersediaanRepository.count());
        assertEquals(0, mutasiStokRepository.count());
    }

    @Test
    void receivingRejectsOverReceiveWrongExpiryAndFutureDate() {
        PesananPembelian pesanan = createPesanan(10, 10);
        DetailPesananPembelian detail = getDetails(pesanan).getFirst();
        assertThrows(
                InvalidPenerimaanRequestException.class,
                () ->
                        receive(
                                pesanan,
                                LocalDateTime.now().minusMinutes(1),
                                List.of(received(detail, 11, LocalDate.now().plusDays(2)))));
        assertThrows(
                InvalidPenerimaanRequestException.class,
                () ->
                        receive(
                                pesanan,
                                LocalDateTime.now().minusMinutes(1),
                                List.of(received(detail, 1, LocalDate.now().minusDays(1)))));
        assertThrows(
                InvalidPenerimaanRequestException.class,
                () ->
                        receive(
                                pesanan,
                                LocalDateTime.now().plusDays(1),
                                List.of(received(detail, 1, LocalDate.now().plusDays(2)))));
    }

    @Test
    void adjustmentMaintainsAuditTrailAndRecomputesStatus() {
        PesananPembelian pesanan = createPesanan(10, 10);
        DetailPesananPembelian detail = getDetails(pesanan).getFirst();
        receive(
                pesanan,
                LocalDateTime.now().minusMinutes(1),
                List.of(received(detail, 5, LocalDate.now().plusDays(10))));
        BatchPersediaan batch = batchPersediaanRepository.findAll().getFirst();

        MutasiStok keluar =
                mutasiStokService.createPenyesuaianStok(
                        adjustment(batch, Jenis.KELUAR, 5, "Koreksi stok fisik"));
        assertEquals(0, batch.getStokTersedia());
        assertEquals(StatusMasaSimpan.HABIS, batch.getStatusMasaSimpan());
        assertNull(keluar.getReferensiId());
        assertEquals(Alasan.PENYESUAIAN, keluar.getAlasan());

        mutasiStokService.createPenyesuaianStok(
                adjustment(batch, Jenis.MASUK, 2, "Stok ditemukan kembali"));
        assertEquals(2, batch.getStokTersedia());
        assertEquals(StatusMasaSimpan.AMAN, batch.getStatusMasaSimpan());
    }

    @Test
    void expiredStockCanBeRemovedAndIsExcludedFromSummary() {
        PesananPembelian pesanan = createPesanan(10, 10);
        DetailPesananPembelian detail = getDetails(pesanan).getFirst();
        receive(
                pesanan,
                LocalDateTime.now().minusDays(1),
                List.of(received(detail, 5, LocalDate.now().minusDays(1))));
        BatchPersediaan batch = batchPersediaanRepository.findAll().getFirst();

        assertEquals(
                0,
                batchPersediaanService
                        .findAll(dapur.getId(), null, null)
                        .getFirst()
                        .getTotalStokTersedia());
        batchPersediaanService.keluarkanStokKadaluarsa(
                batch.getId(),
                KeluarkanPersediaanRequest.builder()
                        .jumlahKeluar(5)
                        .keterangan("Dimusnahkan")
                        .build());

        assertEquals(0, batch.getStokTersedia());
        assertEquals(StatusMasaSimpan.HABIS, batch.getStatusMasaSimpan());
        MutasiStok lastMutation = mutasiStokRepository.findAll().getLast();
        assertEquals(Alasan.KADALUWARSA, lastMutation.getAlasan());
        assertEquals(Jenis.KELUAR, lastMutation.getJenis());
    }

    @Test
    void closeRequiresPartialOrderWithRemainingQuantity() {
        PesananPembelian pesanan = createPesanan(10, 10);
        assertThrows(
                InvalidPesananStateException.class,
                () -> pesananPembelianService.closePesanan(pesanan.getId()));
        receive(
                pesanan,
                LocalDateTime.now().minusMinutes(1),
                List.of(received(getDetails(pesanan).getFirst(), 5, LocalDate.now().plusDays(10))));
        pesananPembelianService.closePesanan(pesanan.getId());
        assertEquals(StatusPesanan.DITUTUP, pesanan.getStatus());
    }

    @Test
    void supplierCannotBeDeactivatedTwice() {
        pemasokService.deactivatePemasok(pemasok.getId());
        assertEquals(Status.TIDAK_AKTIF, pemasok.getStatus());
        assertThrows(
                InvalidPemasokStateException.class,
                () -> pemasokService.deactivatePemasok(pemasok.getId()));
    }

    @Test
    void masaSimpanBoundaryMatchesSpecification() {
        LocalDate today = LocalDate.of(2026, 10, 22);
        assertEquals(
                StatusMasaSimpan.HABIS,
                MasaSimpanUtil.determineStatus(0, today.plusDays(10), today));
        assertEquals(StatusMasaSimpan.KADALUWARSA, MasaSimpanUtil.determineStatus(1, today, today));
        assertEquals(
                StatusMasaSimpan.MENDEKATI_KADALUWARSA,
                MasaSimpanUtil.determineStatus(1, today.plusDays(1), today));
        assertEquals(
                StatusMasaSimpan.MENDEKATI_KADALUWARSA,
                MasaSimpanUtil.determineStatus(1, today.plusDays(7), today));
        assertEquals(
                StatusMasaSimpan.AMAN, MasaSimpanUtil.determineStatus(1, today.plusDays(8), today));
    }

    @Test
    void createEndpointReturnsActualCreatedStatus() throws Exception {
        var request =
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
        var writes = List.of(
                post(path + "/create").contentType("application/json").content(json),
                put(path + "/{id}/update", id).contentType("application/json").content(json),
                delete(path + "/{id}/deactivate", id));
        var reads = List.of(get(path), get(path + "/{id}", id));

        for (var request : List.of(reads.get(0), reads.get(1), writes.get(0), writes.get(1), writes.get(2))) {
            mockMvc.perform(request.contextPath("/api"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.status").value(401))
                    .andExpect(jsonPath("$.message").value("Unauthorized. silakan login terlebih dahulu"));
        }

        for (String role : List.of("ADMIN", "KOORDINATOR_BGN", "KEPALA_SPPG", "PETUGAS_SPPG",
                "AHLI_GIZI", "OPERATOR_SEKOLAH")) {
            String token = authorization(role, dapur.getId());
            boolean allowed = !List.of("AHLI_GIZI", "OPERATOR_SEKOLAH").contains(role);
            for (var request : List.of(get(path), get(path + "/{id}", id))) {
                var result = mockMvc.perform(request.contextPath("/api").header(HttpHeaders.AUTHORIZATION, token))
                        .andExpect(status().is(allowed ? 200 : 403));
                if (!allowed) {
                    result.andExpect(jsonPath("$.message").value("Anda tidak memiliki akses ke resource ini."));
                }
            }
        }

        for (String role : List.of("KOORDINATOR_BGN", "PETUGAS_SPPG", "AHLI_GIZI", "OPERATOR_SEKOLAH")) {
            String token = authorization(role, dapur.getId());
            for (var request : List.of(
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
            var valid = Map.of("nama", "Pemasok HTTP", "alamat", "Jakarta", "telepon", "081111111");
            var createResponse = mockMvc.perform(post("/pemasok/create").header(HttpHeaders.AUTHORIZATION, token)
                            .contentType("application/json").content(objectMapper.writeValueAsString(valid)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.data[0].id").value(org.hamcrest.Matchers.matchesPattern("SUP\\d{4}")))
                    .andExpect(jsonPath("$.data[0].status").value("AKTIF"))
                    .andReturn().getResponse();
            String id = objectMapper.readTree(createResponse.getContentAsString()).path("data").get(0).path("id").asText();

            for (var invalid : List.of(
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
            var update = Map.of("id", id, "nama", "Pemasok Diperbarui",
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

        var activeOrder = pesananPembelianService.createPesanan(
                basePesananRequest(List.of(detail(beras.getId(), 10, 100))));
        var partialOrder = pesananPembelianService.createPesanan(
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
    void homeEndpointReturnsRequiredStatisticsAndJakartaOffset() throws Exception {
        mockMvc.perform(get("/").header(HttpHeaders.AUTHORIZATION, adminAuthorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(
                        jsonPath("$.timestamp")
                                .value(org.hamcrest.Matchers.containsString("+07:00")))
                .andExpect(jsonPath("$.data[0].jumlahPemasokAktif").isNumber())
                .andExpect(jsonPath("$.data[0].jumlahPesananBerjalan").isNumber())
                .andExpect(jsonPath("$.data[0].jumlahPenerimaanHariIni").isNumber())
                .andExpect(jsonPath("$.data[0].jumlahBatchMendekatiKadaluarsa").isNumber())
                .andExpect(jsonPath("$.data[0].jumlahBatchKadaluarsa").isNumber());
    }

    @Test
    void berandaCountsOnlyRelevantRecordsAndRespectsKitchenScope() throws Exception {
        LocalDate today = LocalDate.now();
        Dapur dapurLain = dapurRepository.save(Dapur.builder()
                .id("DPR0002").nama("SPPG Lain").lokasi("Depok").status(Status.AKTIF).build());
        PesananPembelian pesanan = createPesanan(10, 10);
        createPesanan(10, 10);
        createPesanan(10, 10).setStatus(StatusPesanan.DITUTUP);
        createPesanan(10, 10).setStatus(StatusPesanan.SELESAI);
        CreatePesananRequest requestDapurLain = basePesananRequest(
                List.of(detail(beras.getId(), 10, 100), detail(telur.getId(), 10, 100)));
        requestDapurLain.setDapurId(dapurLain.getId());
        PesananPembelian pesananDapurLain = pesananPembelianService.createPesanan(requestDapurLain);

        DetailPesananPembelian detail = getDetails(pesanan).getFirst();
        receive(pesanan, today.atStartOfDay(),
                List.of(received(detail, 1, today.plusDays(7))));
        receive(pesanan, today.minusDays(1).atTime(23, 59),
                List.of(received(detail, 1, today)));
        BatchPersediaan habis = receiveStockBatch(pesanan, detail, 1, today);
        batchPersediaanService.keluarkanStokKadaluarsa(habis.getId(),
                KeluarkanPersediaanRequest.builder().jumlahKeluar(1).build());
        List<DetailPesananPembelian> detailDapurLain = getDetails(pesananDapurLain);
        receive(pesananDapurLain, today.atStartOfDay(), List.of(
                received(detailDapurLain.getFirst(), 1, today),
                received(detailDapurLain.getLast(), 1, today.plusDays(1))));
        penerimaanBarangRepository.save(PenerimaanBarang.builder()
                .id("RCV9999").pesanan(pesanan).tanggalTerima(today.plusDays(1).atStartOfDay()).build());

        savePemakaianForBeranda("PMK9001", dapur, StatusPemakaian.DRAFT);
        savePemakaianForBeranda("PMK9002", dapur, StatusPemakaian.DIKONFIRMASI);
        savePemakaianForBeranda("PMK9003", dapurLain, StatusPemakaian.DRAFT);
        savePemakaianForBeranda("PMK9004", dapurLain, StatusPemakaian.DRAFT);

        for (String role : List.of("ADMIN", "KOORDINATOR_BGN", "KEPALA_SPPG", "PETUGAS_SPPG")) {
            boolean scoped = role.equals("KEPALA_SPPG") || role.equals("PETUGAS_SPPG");
            mockMvc.perform(get("/api/beranda").contextPath("/api")
                            .header(HttpHeaders.AUTHORIZATION, authorization(role, dapur.getId()))
                            .param("dapurId", dapurLain.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value(200))
                    .andExpect(jsonPath("$.message").value("Success"))
                    .andExpect(jsonPath("$.data[0].jumlahPemasokAktif").value(1))
                    .andExpect(jsonPath("$.data[0].jumlahPesananBerjalan").value(scoped ? 2 : 3))
                    .andExpect(jsonPath("$.data[0].jumlahPenerimaanHariIni").value(scoped ? 1 : 2))
                    .andExpect(jsonPath("$.data[0].jumlahBatchMendekatiKedaluwarsa").value(scoped ? 1 : 2))
                    .andExpect(jsonPath("$.data[0].jumlahBatchKedaluwarsa").value(scoped ? 1 : 2))
                    .andExpect(jsonPath("$.data[0].jumlahPemakaianDraft").value(scoped ? 1 : 3));
        }
    }

    @Test
    void berandaReturnsZerosWhenNoDataMatches() throws Exception {
        pemasok.setStatus(Status.TIDAK_AKTIF);

        mockMvc.perform(get("/api/beranda").contextPath("/api")
                        .header(HttpHeaders.AUTHORIZATION, adminAuthorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].jumlahPemasokAktif").value(0))
                .andExpect(jsonPath("$.data[0].jumlahPesananBerjalan").value(0))
                .andExpect(jsonPath("$.data[0].jumlahPenerimaanHariIni").value(0))
                .andExpect(jsonPath("$.data[0].jumlahBatchMendekatiKedaluwarsa").value(0))
                .andExpect(jsonPath("$.data[0].jumlahBatchKedaluwarsa").value(0))
                .andExpect(jsonPath("$.data[0].jumlahPemakaianDraft").value(0));
    }

    @Test
    void berandaRejectsUnauthorizedAndForbiddenRequests() throws Exception {
        mockMvc.perform(get("/api/beranda").contextPath("/api"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Unauthorized. silakan login terlebih dahulu"));
        mockMvc.perform(get("/api/beranda").contextPath("/api")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer invalid"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Unauthorized. silakan login terlebih dahulu"));
        for (String token : List.of(
                authorization("AHLI_GIZI", dapur.getId()), authorization("OPERATOR_SEKOLAH", null),
                authorization("KEPALA_SPPG", null), authorization("PETUGAS_SPPG", null))) {
            mockMvc.perform(get("/api/beranda").contextPath("/api").header(HttpHeaders.AUTHORIZATION, token))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.message").value("Anda tidak memiliki akses ke resource ini."));
        }
    }

    private void savePemakaianForBeranda(String id, Dapur dapur, StatusPemakaian status) {
        pemakaianBahanRepository.save(PemakaianBahan.builder()
                .id(id).dapur(dapur).menuSiklusId("MENU-" + id).status(status).build());
    }

    @Test
    void rejectsMissingExpiredAndUntrustedJwt() throws Exception {
        mockMvc.perform(get("/api/dapur").contextPath("/api"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Unauthorized. silakan login terlebih dahulu"))
                .andExpect(jsonPath("$.timestamp").isString())
                .andExpect(jsonPath("$.data").isEmpty());

        Instant now = Instant.now();
        for (String header : List.of(
                "Bearer invalid",
                authorization("ADMIN", null, jwtIssuer, jwtSecret, now.minusSeconds(10)),
                authorization("ADMIN", null, "http://localhost:8081", jwtSecret, now.plusSeconds(60)),
                authorization("ADMIN", null, jwtIssuer, jwtSecret + "-wrong", now.plusSeconds(60)))) {
            mockMvc.perform(get("/dapur").header(HttpHeaders.AUTHORIZATION, header))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.status").value(401));
        }
        mockMvc.perform(options("/dapur")
                        .header(HttpHeaders.ORIGIN, "http://localhost:5173")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "Authorization"))
                .andExpect(status().isOk());
        mockMvc.perform(options("/dapur")
                        .header(HttpHeaders.ORIGIN, "http://invalid.example")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.timestamp").isString())
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    void globalAndMethodSecurityEnforceTheirOwnAccessRules() throws Exception {
        String petugas = authorization("PETUGAS_SPPG", dapur.getId());
        mockMvc.perform(get("/dapur").header(HttpHeaders.AUTHORIZATION, petugas))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(dapur.getId()));

        for (String header : List.of(
                authorization("OPERATOR_SEKOLAH", null),
                authorization("PETUGAS_SPPG", null),
                authorization("UNRECOGNIZED", null))) {
            mockMvc.perform(get("/dapur").header(HttpHeaders.AUTHORIZATION, header))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.status").value(403));
        }
        mockMvc.perform(get("/test-admin").header(HttpHeaders.AUTHORIZATION, petugas))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Anda tidak memiliki akses ke resource ini."))
                .andExpect(jsonPath("$.timestamp").isString())
                .andExpect(jsonPath("$.data").isEmpty());
        mockMvc.perform(get("/test-admin").header(HttpHeaders.AUTHORIZATION, adminAuthorization))
                .andExpect(status().isOk());
    }

    @Test
    void globalReaderRolesCannotPerformWrites() throws Exception {
        String coordinator = authorization("KOORDINATOR_BGN", null);
        String ahliGizi = authorization("AHLI_GIZI", dapur.getId());
        mockMvc.perform(get("/pesanan").header(HttpHeaders.AUTHORIZATION, coordinator))
                .andExpect(status().isOk());
        for (String reader : List.of(coordinator, ahliGizi)) {
            mockMvc.perform(post("/pemasok/create").header(HttpHeaders.AUTHORIZATION, reader))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.status").value(403))
                    .andExpect(jsonPath("$.message").value("Anda tidak memiliki akses ke resource ini."));
        }
        mockMvc.perform(get("/persediaan").header(HttpHeaders.AUTHORIZATION, ahliGizi))
                .andExpect(status().isOk());
        mockMvc.perform(get("/pesanan").header(HttpHeaders.AUTHORIZATION, ahliGizi))
                .andExpect(status().isForbidden());
    }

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

    @Test
    void scopesOrdersAndRelatedDataToTheJwtKitchen() throws Exception {
        String kitchenTwo = "DPR0002";
        dapurRepository.save(Dapur.builder().id(kitchenTwo).nama("SPPG Lain")
                .lokasi("Depok").status(Status.AKTIF).build());
        String petugas = authorization("PETUGAS_SPPG", dapur.getId());
        String otherPetugas = authorization("PETUGAS_SPPG", kitchenTwo);
        var request = basePesananRequest(List.of(detail(beras.getId(), 10, 100)));
        request.setDapurId(null);
        mockMvc.perform(post("/pesanan/create").header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                        .contentType("application/json").content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/pesanan/create").header(HttpHeaders.AUTHORIZATION, petugas)
                        .contentType("application/json").content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data[0].dapur.id").value(dapur.getId()));
        request.setDapurId(kitchenTwo);
        mockMvc.perform(post("/pesanan/create").header(HttpHeaders.AUTHORIZATION, petugas)
                        .contentType("application/json").content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data[0].dapur.id").value(dapur.getId()));
        var orderResponse = mockMvc.perform(post("/pesanan/create")
                        .header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                        .contentType("application/json").content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data[0].dapur.id").value(kitchenTwo))
                .andReturn().getResponse();
        String otherOrderId = objectMapper.readTree(orderResponse.getContentAsString())
                .path("data").get(0).path("id").asText();

        PesananPembelian otherOrder = pesananPembelianService.findById(otherOrderId);
        receive(otherOrder, LocalDateTime.now().minusSeconds(1),
                List.of(received(getDetails(otherOrder).getFirst(), 2, LocalDate.now().plusDays(1))));
        String otherReceiptId = penerimaanBarangService.findAllByPesananId(otherOrderId).getFirst().getId();
        String otherBatchId = batchPersediaanRepository.findAllByDapurId(kitchenTwo).getFirst().getId();

        mockMvc.perform(get("/pesanan").header(HttpHeaders.AUTHORIZATION, petugas))
                .andExpect(jsonPath("$.data.length()").value(2));
        for (String path : List.of("/pesanan?dapurId=" + kitchenTwo, "/penerimaan", "/persediaan",
                "/persediaan/masa-simpan", "/mutasi")) {
            mockMvc.perform(get(path).header(HttpHeaders.AUTHORIZATION, petugas))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data").isEmpty());
        }
        mockMvc.perform(get("/pesanan/pemasok/{id}", pemasok.getId())
                        .header(HttpHeaders.AUTHORIZATION, petugas))
                .andExpect(jsonPath("$.data.length()").value(2));
        for (String token : List.of(adminAuthorization, authorization("KOORDINATOR_BGN", null))) {
            mockMvc.perform(get("/pemasok/{id}", pemasok.getId()).header(HttpHeaders.AUTHORIZATION, token))
                    .andExpect(jsonPath("$.data[0].historiPesanan.length()").value(3));
        }
        for (String token : List.of(petugas, authorization("KEPALA_SPPG", dapur.getId()))) {
            mockMvc.perform(get("/pemasok/{id}", pemasok.getId()).header(HttpHeaders.AUTHORIZATION, token))
                    .andExpect(jsonPath("$.data[0].historiPesanan.length()").value(2))
                    .andExpect(jsonPath("$.data[0].historiPesanan[0].dapur.id").value(dapur.getId()));
        }
        mockMvc.perform(get("/pemasok/{id}", pemasok.getId()).header(HttpHeaders.AUTHORIZATION, otherPetugas))
                .andExpect(jsonPath("$.data[0].historiPesanan.length()").value(1))
                .andExpect(jsonPath("$.data[0].historiPesanan[0].id").value(otherOrderId))
                .andExpect(jsonPath("$.data[0].historiPesanan[0].dapur.nama").value("SPPG Lain"))
                .andExpect(jsonPath("$.data[0].historiPesanan[0].tanggalPesan").isString())
                .andExpect(jsonPath("$.data[0].historiPesanan[0].totalPesanan").value(1000))
                .andExpect(jsonPath("$.data[0].historiPesanan[0].status").value("SEBAGIAN_DITERIMA"));
        for (String path : List.of("/pesanan/" + otherOrderId, "/penerimaan/" + otherReceiptId,
                "/penerimaan/pesanan/" + otherOrderId, "/persediaan/" + kitchenTwo + "/" + beras.getId(),
                "/persediaan/batch/" + otherBatchId + "/expired")) {
            mockMvc.perform(get(path).header(HttpHeaders.AUTHORIZATION, petugas))
                    .andExpect(status().isForbidden());
        }
        mockMvc.perform(delete("/pesanan/{id}/cancel", otherOrderId)
                        .header(HttpHeaders.AUTHORIZATION, petugas))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/pesanan/{id}", otherOrderId).header(HttpHeaders.AUTHORIZATION, otherPetugas))
                .andExpect(status().isOk());
        mockMvc.perform(get("/").header(HttpHeaders.AUTHORIZATION, petugas))
                .andExpect(jsonPath("$.data[0].jumlahPesananBerjalan").value(2))
                .andExpect(jsonPath("$.data[0].jumlahPemasokAktif").value(1));
        mockMvc.perform(get("/").header(HttpHeaders.AUTHORIZATION, otherPetugas))
                .andExpect(jsonPath("$.data[0].jumlahPesananBerjalan").value(1))
                .andExpect(jsonPath("$.data[0].jumlahPemasokAktif").value(1));
    }

    @Test
    void orderEndpointsRequireJwtAndUseTheBacklogRoleMatrix() throws Exception {
        String path = "/api/pesanan";
        String id = "PO-TIDAK-ADA";
        for (var request : List.of(get(path), get(path + "/{id}", id), post(path + "/create"),
                put(path + "/{id}/update", id), delete(path + "/{id}/cancel", id),
                put(path + "/{id}/close", id))) {
            mockMvc.perform(request.contextPath("/api"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value("Unauthorized. silakan login terlebih dahulu"));
        }
        for (String role : List.of("KOORDINATOR_BGN", "AHLI_GIZI", "OPERATOR_SEKOLAH")) {
            String token = authorization(role, dapur.getId());
            for (var request : List.of(post(path + "/create"), put(path + "/{id}/update", id),
                    delete(path + "/{id}/cancel", id), put(path + "/{id}/close", id))) {
                mockMvc.perform(request.contextPath("/api").header(HttpHeaders.AUTHORIZATION, token))
                        .andExpect(status().isForbidden())
                        .andExpect(jsonPath("$.message").value("Anda tidak memiliki akses ke resource ini."));
            }
        }
        for (String role : List.of("AHLI_GIZI", "OPERATOR_SEKOLAH")) {
            for (var request : List.of(get(path), get(path + "/{id}", id),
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
            for (var request : List.of(get(path + "/{id}", id), delete(path + "/{id}/cancel", id),
                    put(path + "/{id}/close", id))) {
                mockMvc.perform(request.contextPath("/api").header(HttpHeaders.AUTHORIZATION, token))
                        .andExpect(status().isNotFound());
            }
        }

        var createRequest = basePesananRequest(List.of(detail(beras.getId(), 1, 10)));
        var updateRequest = UpdatePesananRequest.builder()
                .pemasokId(pemasok.getId())
                .estimasiTiba(createRequest.getEstimasiTiba())
                .createDetailPesananRequest(createRequest.getCreateDetailPesananRequest())
                .build();
        for (String role : List.of("ADMIN", "KEPALA_SPPG", "PETUGAS_SPPG")) {
            String token = authorization(role, dapur.getId());
            var result = mockMvc.perform(post(path + "/create").contextPath("/api")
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
        var request = basePesananRequest(List.of(detail(beras.getId(), 3, 19)));
        var recent = pesananPembelianService.createPesanan(request);
        request.setTanggalPesanan(recent.getTanggalPesan().minusDays(1));
        var earlier = pesananPembelianService.createPesanan(request);
        pesananPembelianService.deletePesanan(earlier.getId());

        var listing = get("/pesanan").header(HttpHeaders.AUTHORIZATION,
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
        for (var params : List.of(Map.of("status", "INVALID"), Map.of("status", ""),
                Map.of("tanggalMulai", "bukan-tanggal"), Map.of("tanggalSelesai", ""),
                Map.of("tanggalMulai", "2026-11-24", "tanggalSelesai", "2026-11-23"),
                Map.of("dapurId", " "), Map.of("dapurId", "DPR-TIDAK-ADA"),
                Map.of("pemasokId", "SUP-TIDAK-ADA"))) {
            var invalid = get("/pesanan").header(HttpHeaders.AUTHORIZATION, adminAuthorization);
            params.forEach(invalid::param);
            mockMvc.perform(invalid).andExpect(status().isBadRequest());
        }
    }

    @Test
    void orderCreationRejectsInactiveReferencesAndInvalidLineQuantities() throws Exception {
        var request = basePesananRequest(List.of(detail(beras.getId(), 1, 100)));
        String json = objectMapper.writeValueAsString(request);
        for (var setStatus : List.<Consumer<Status>>of(dapur::setStatus, pemasok::setStatus, beras::setStatus)) {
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
        var original = pesananPembelianService.createPesanan(
                basePesananRequest(List.of(detail(beras.getId(), 5, 100))));
        String id = original.getId();
        String date = original.getEstimasiTiba().plusDays(1).toString();
        var detail = Map.of("bahanBakuId", telur.getId(), "jumlahDipesan", 4, "hargaSatuan", 19);
        var request = Map.of("id", id, "pemasokId", pemasok.getId(),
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

        for (var change : List.of(Map.of("id", "PO-LAIN"), Map.of("dapurId", "DPR-LAIN"),
                Map.of("estimasiTanggalTiba", original.getTanggalPesan().minusDays(1).toString()),
                Map.of("pemasokId", "SUP-TIDAK-ADA"), Map.of("detail", List.of(detail, detail)),
                Map.of("detail", List.of(Map.of("bahanBakuId", telur.getId(),
                        "jumlahDipesan", 2.5, "hargaSatuan", 19))))) {
            var invalidRequest = new java.util.HashMap<String, Object>(request);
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
        var cancelled = createPesanan(10, 10);
        var closed = createPesanan(10, 10);
        var receivedDetail = getDetails(closed).getFirst();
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

    @Test
    void receiptReadEndpointsEnforceRolesAndReturnSortedFilteredDocuments() throws Exception {
        var orderRequest = basePesananRequest(List.of(detail(beras.getId(), 10, 100)));
        LocalDate today = LocalDate.now();
        orderRequest.setTanggalPesanan(today.minusDays(3));
        var order = pesananPembelianService.createPesanan(orderRequest);
        var detail = getDetails(order).getFirst();
        LocalDateTime earlier = today.minusDays(2).atTime(10, 30);
        LocalDateTime recent = today.minusDays(1).atTime(15, 30);
        receive(order, earlier, List.of(rejected(detail, 2)));
        receive(order, recent, List.of(received(detail, 3, today.plusDays(2))));
        var receipts = penerimaanBarangService.findAllByPesananId(order.getId());
        String id = receipts.getFirst().getId();
        String path = "/api/penerimaan";

        for (var request : List.of(get(path), get(path + "/{id}", id), post(path + "/create"))) {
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
            for (var request : List.of(get(path), get(path + "/{id}", id),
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
        var order = pesananPembelianService.createPesanan(
                basePesananRequest(List.of(detail(beras.getId(), 1, 100))));
        var detail = getDetails(order).getFirst();
        var tanggalPenerimaan = order.getTanggalPesan().atTime(12, 0);
        var tanggalKedaluwarsa = LocalDate.now().plusDays(2);
        String petugas = authorization("PETUGAS_SPPG", dapur.getId());
        String otherPetugas = authorization("PETUGAS_SPPG", "DPR-LAIN");
        var payload = """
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
        var response = mockMvc.perform(post("/penerimaan/create").header(HttpHeaders.AUTHORIZATION, petugas)
                        .contentType("application/json").content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data[0].jumlahJenisDiterima").value(1))
                .andReturn().getResponse();
        String id = objectMapper.readTree(response.getContentAsString()).path("data").get(0).path("id").asText();
        assertEquals(StatusPesanan.SEBAGIAN_DITERIMA, order.getStatus());

        var batch = batchPersediaanRepository.findAll().getFirst();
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
        var mutasi = mutasiStokRepository.findAll().getFirst();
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
        var order = createPesanan(10, 10);
        var detail = getDetails(order).getFirst();
        var otherOrder = createPesanan(10, 10);
        var otherDetail = getDetails(otherOrder).getFirst();
        LocalDateTime tanggal = order.getTanggalPesan().atTime(12, 0);
        var valid = received(detail, 1, tanggal.toLocalDate());
        var invalidDetails = List.of(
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
        for (var details : invalidDetails) {
            var request = CatatPenerimaanRequest.builder()
                    .pesananId(order.getId()).tanggalPenerimaan(tanggal).detailPenerimaan(details).build();
            mockMvc.perform(post("/penerimaan/create").header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                            .contentType("application/json").content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400));
        }
        for (LocalDateTime invalidDate : List.of(tanggal.minusDays(1), LocalDateTime.now().plusDays(1))) {
            var request = CatatPenerimaanRequest.builder()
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

    @Test
    void inventoryShowsFefoExactUsableStockAndTheBacklogRoleMatrix() throws Exception {
        LocalDate today = LocalDate.now();
        var order = pesananPembelianService.createPesanan(
                basePesananRequest(List.of(detail(beras.getId(), 10, 100))));
        var detail = getDetails(order).getFirst();
        var safe = receiveStockBatch(order, detail, 0.2, today.plusDays(8));
        var near = receiveStockBatch(order, detail, 0.1, today.plusDays(7));
        var expired = receiveStockBatch(order, detail, 2, today);
        var earlierExpired = receiveStockBatch(order, detail, 1, today.minusDays(1));
        var empty = receiveStockBatch(order, detail, 0.5, today.plusDays(3));
        mutasiStokService.createPenyesuaianStok(
                adjustment(empty, Jenis.KELUAR, 0.5, "Koreksi stok fisik"));
        beras.setStokMinimum(0.3);

        String path = "/api/persediaan";
        String detailPath = path + "/" + dapur.getId() + "/" + beras.getId();
        var endpoints = List.of(get(path), get(detailPath), get(path + "/masa-simpan"),
                get("/api/mutasi"), post("/api/mutasi/adjustment"), put(path + "/batch/{id}/expired", expired.getId()));
        for (var request : endpoints) {
            mockMvc.perform(request.contextPath("/api"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value("Unauthorized. silakan login terlebih dahulu"));
        }

        for (String role : List.of("ADMIN", "KOORDINATOR_BGN", "KEPALA_SPPG", "PETUGAS_SPPG", "AHLI_GIZI")) {
            String token = authorization(role, dapur.getId());
            mockMvc.perform(get(path).contextPath("/api").header(HttpHeaders.AUTHORIZATION, token)
                            .param("dapurId", dapur.getId()).param("kategori", beras.getKategori())
                            .param("kondisi", "STOK_RENDAH"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data[0].namaBahan").value(beras.getNama()))
                    .andExpect(jsonPath("$.data[0].namaDapur").value(dapur.getNama()))
                    .andExpect(jsonPath("$.data[0].satuan").value(beras.getSatuan().name()))
                    .andExpect(jsonPath("$.data[0].stokMinimum").value(0.3))
                    .andExpect(jsonPath("$.data[0].totalStokTersedia").value(0.3))
                    .andExpect(jsonPath("$.data[0].kondisiStok").value("STOK_RENDAH"));
            mockMvc.perform(get(detailPath).contextPath("/api").header(HttpHeaders.AUTHORIZATION, token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data[0].persediaan.totalStokTersedia").value(0.3))
                    .andExpect(jsonPath("$.data[0].batch[*].id").value(org.hamcrest.Matchers.contains(
                            earlierExpired.getId(), expired.getId(), empty.getId(), near.getId(), safe.getId())))
                    .andExpect(jsonPath("$.data[0].batch[1].tanggalKedaluwarsa").value(today.toString()))
                    .andExpect(jsonPath("$.data[0].batch[1].statusMasaSimpan").value("KEDALUWARSA"))
                    .andExpect(jsonPath("$.data[0].batch[1].stokAwal").value(2))
                    .andExpect(jsonPath("$.data[0].batch[1].stokTersedia").value(2))
                    .andExpect(jsonPath("$.data[0].batch[2].statusMasaSimpan").value("HABIS"))
                    .andExpect(jsonPath("$.data[0].historiMutasi[0].alasan").value("PENYESUAIAN"))
                    .andExpect(jsonPath("$.data[0].historiMutasi[0].namaPelaku").value("SISTEM"));
            if ("AHLI_GIZI".equals(role)) {
                for (String deniedPath : List.of(path + "/masa-simpan", "/api/mutasi")) {
                    mockMvc.perform(get(deniedPath).contextPath("/api").header(HttpHeaders.AUTHORIZATION, token))
                            .andExpect(status().isForbidden())
                            .andExpect(jsonPath("$.message").value("Anda tidak memiliki akses ke resource ini."));
                }
            } else {
                mockMvc.perform(get(path + "/masa-simpan").contextPath("/api").header(HttpHeaders.AUTHORIZATION, token))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.data[*].batchId").value(org.hamcrest.Matchers.contains(
                                earlierExpired.getId(), expired.getId(), near.getId(), safe.getId())))
                        .andExpect(jsonPath("$.data[*].statusMasaSimpan").value(org.hamcrest.Matchers.contains(
                                "KEDALUWARSA", "KEDALUWARSA", "MENDEKATI_KEDALUWARSA", "AMAN")))
                        .andExpect(jsonPath("$.data[1].sisaHari").value(0))
                        .andExpect(jsonPath("$.data[2].tanggalKedaluwarsa").value(today.plusDays(7).toString()))
                        .andExpect(jsonPath("$.data[2].sisaHari").value(7));
            }
        }
        String outside = authorization("PETUGAS_SPPG", "DPR-LAIN");
        mockMvc.perform(get(path).contextPath("/api").header(HttpHeaders.AUTHORIZATION, outside)
                        .param("dapurId", dapur.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data").isEmpty());
        mockMvc.perform(get(path + "/masa-simpan").contextPath("/api").header(HttpHeaders.AUTHORIZATION, outside))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data").isEmpty());
        mockMvc.perform(get(detailPath).contextPath("/api").header(HttpHeaders.AUTHORIZATION, outside))
                .andExpect(status().isForbidden());
        mockMvc.perform(get(path + "/{dapurId}/{bahanId}", dapur.getId(), telur.getId())
                        .contextPath("/api").header(HttpHeaders.AUTHORIZATION, adminAuthorization))
                .andExpect(status().isNotFound());

        expired.setStatusMasaSimpan(StatusMasaSimpan.AMAN);
        entityManager.flush();
        String expiredId = expired.getId();
        batchPersediaanRepository.updateStatusMasaSimpan(today, today.plusDays(7),
                StatusMasaSimpan.HABIS, StatusMasaSimpan.KADALUWARSA,
                StatusMasaSimpan.MENDEKATI_KADALUWARSA, StatusMasaSimpan.AMAN);
        entityManager.clear();
        var refreshed = batchPersediaanRepository.findById(expiredId).orElseThrow();
        assertEquals(StatusMasaSimpan.KADALUWARSA, refreshed.getStatusMasaSimpan());
        assertEquals(2, refreshed.getStokTersedia());
    }

    @Test
    void stockAdjustmentValidatesInputAndFiltersActorHistory() throws Exception {
        var order = createPesanan(10, 10);
        var detail = getDetails(order).getFirst();
        var batch = receiveStockBatch(order, detail, 0.3, LocalDate.now().plusDays(10));
        String originalMutationId = mutasiStokRepository.findAll().getFirst().getId();
        String petugas = authorization("PETUGAS_SPPG", dapur.getId());
        String path = "/mutasi/adjustment";
        var adjustment = Map.of("dapurId", dapur.getId(), "bahanBakuId", batch.getBahanBaku().getId(),
                "batchId", batch.getId(), "jenis", "KELUAR", "jumlah", 0.1, "keterangan", "Koreksi fisik");
        String payload = objectMapper.writeValueAsString(adjustment);

        for (String role : List.of("KEPALA_SPPG", "KOORDINATOR_BGN", "AHLI_GIZI", "OPERATOR_SEKOLAH")) {
            mockMvc.perform(post(path).header(HttpHeaders.AUTHORIZATION, authorization(role, dapur.getId())))
                    .andExpect(status().isForbidden());
        }
        mockMvc.perform(post(path).header(HttpHeaders.AUTHORIZATION, authorization("PETUGAS_SPPG", "DPR-LAIN"))
                        .contentType("application/json").content(payload))
                .andExpect(status().isForbidden());
        for (var change : List.of(Map.of("jumlah", 0), Map.of("keterangan", " "),
                Map.of("bahanBakuId", "BAH-LAIN"), Map.of("batchId", "BAT-TIDAK-ADA"))) {
            var invalid = new java.util.HashMap<String, Object>(adjustment);
            invalid.putAll(change);
            mockMvc.perform(post(path).header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                            .contentType("application/json").content(objectMapper.writeValueAsString(invalid)))
                    .andExpect(status().isBadRequest());
        }
        var excessive = new java.util.HashMap<String, Object>(adjustment);
        excessive.put("jumlah", 0.31);
        mockMvc.perform(post(path).header(HttpHeaders.AUTHORIZATION, petugas)
                        .contentType("application/json").content(objectMapper.writeValueAsString(excessive)))
                .andExpect(status().isConflict());

        mockMvc.perform(post(path).header(HttpHeaders.AUTHORIZATION, petugas)
                        .contentType("application/json").content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data[0].alasan").value("PENYESUAIAN"))
                .andExpect(jsonPath("$.data[0].stokSesudah").value(0.2))
                .andExpect(jsonPath("$.data[0].dilakukanOleh").value("akun-uji"))
                .andExpect(jsonPath("$.data[0].namaPelaku").value("Pengguna Uji"));
        var remaining = new java.util.HashMap<String, Object>(adjustment);
        remaining.put("jumlah", 0.2);
        mockMvc.perform(post(path).header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                        .contentType("application/json").content(objectMapper.writeValueAsString(remaining)))
                .andExpect(status().isCreated());
        assertEquals(0, batch.getStokTersedia());
        assertEquals(StatusMasaSimpan.HABIS, batch.getStatusMasaSimpan());
        assertEquals(3, mutasiStokRepository.count());
        assertEquals(Alasan.PENERIMAAN,
                mutasiStokRepository.findById(originalMutationId).orElseThrow().getAlasan());

        mockMvc.perform(get("/mutasi").header(HttpHeaders.AUTHORIZATION, petugas)
                        .param("dapurId", dapur.getId()).param("bahanBakuId", batch.getBahanBaku().getId())
                        .param("jenis", "KELUAR").param("alasan", "PENYESUAIAN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].batchId").value(batch.getId()))
                .andExpect(jsonPath("$.data[0].namaDapur").value(dapur.getNama()))
                .andExpect(jsonPath("$.data[0].namaBahan").value(batch.getBahanBaku().getNama()))
                .andExpect(jsonPath("$.data[0].tanggalMutasi").isString())
                .andExpect(jsonPath("$.data[0].jumlah").value(0.2))
                .andExpect(jsonPath("$.data[1].jumlah").value(0.1));
        mockMvc.perform(get("/mutasi").header(HttpHeaders.AUTHORIZATION, petugas).param("dapurId", "DPR-LAIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    void mutationHistoryHasNoUpdateOrDeleteEndpoint() throws Exception {
        PesananPembelian order = createPesanan(10, 10);
        DetailPesananPembelian detail = getDetails(order).getFirst();
        BatchPersediaan batch = receiveStockBatch(order, detail, 2, LocalDate.now().plusDays(10));
        String mutationId = mutasiStokRepository.findAll().getFirst().getId();

        mockMvc.perform(put("/mutasi/{id}", mutationId)
                        .header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                        .contentType("application/json").content("{\"jumlah\":1}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/mutasi/{id}", mutationId)
                        .header(HttpHeaders.AUTHORIZATION, adminAuthorization))
                .andExpect(status().isNotFound());

        assertEquals(1, mutasiStokRepository.count());
        assertEquals(2, mutasiStokRepository.findById(mutationId).orElseThrow().getJumlah());
        assertEquals(2, batch.getStokTersedia());
    }

    @Test
    void expiredStockRemovalDistinguishesValidationConflictAndScope() throws Exception {
        var order = createPesanan(10, 10);
        var detail = getDetails(order).getFirst();
        var expired = receiveStockBatch(order, detail, 2, LocalDate.now());
        var safe = receiveStockBatch(order, detail, 1, LocalDate.now().plusDays(8));
        var originalMutationIds = mutasiStokRepository.findAll().stream().map(MutasiStok::getId).toList();
        String path = "/persediaan/batch/{id}/expired";
        String petugas = authorization("PETUGAS_SPPG", dapur.getId());
        String json = "{\"jumlah\":1}";
        mockMvc.perform(put(path, expired.getId())
                        .header(HttpHeaders.AUTHORIZATION, authorization("KEPALA_SPPG", dapur.getId())))
                .andExpect(status().isForbidden());
        mockMvc.perform(put(path, expired.getId()).header(HttpHeaders.AUTHORIZATION, authorization("PETUGAS_SPPG", "DPR-LAIN"))
                        .contentType("application/json").content(json))
                .andExpect(status().isForbidden());
        mockMvc.perform(put(path, "BAT-TIDAK-ADA").header(HttpHeaders.AUTHORIZATION, petugas)
                        .contentType("application/json").content(json))
                .andExpect(status().isNotFound());
        mockMvc.perform(put(path, safe.getId()).header(HttpHeaders.AUTHORIZATION, petugas)
                        .contentType("application/json").content(json))
                .andExpect(status().isConflict());
        for (String invalid : List.of("{\"jumlah\":0}", "{\"jumlah\":3}")) {
            mockMvc.perform(put(path, expired.getId()).header(HttpHeaders.AUTHORIZATION, petugas)
                            .contentType("application/json").content(invalid))
                    .andExpect(status().isBadRequest());
        }

        mockMvc.perform(put(path, expired.getId()).header(HttpHeaders.AUTHORIZATION, petugas)
                        .contentType("application/json").content(json))
                .andExpect(status().isOk());
        mockMvc.perform(get(path, expired.getId()).header(HttpHeaders.AUTHORIZATION, petugas))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].stokTersedia").value(1))
                .andExpect(jsonPath("$.data[0].statusMasaSimpan").value("KEDALUWARSA"));
        mockMvc.perform(put(path, expired.getId()).header(HttpHeaders.AUTHORIZATION, adminAuthorization)
                        .contentType("application/json").content("{\"jumlahKeluar\":1}"))
                .andExpect(status().isOk());
        assertEquals(0, expired.getStokTersedia());
        assertEquals(StatusMasaSimpan.HABIS, expired.getStatusMasaSimpan());
        assertEquals(4, mutasiStokRepository.count());
        for (String originalMutationId : originalMutationIds) {
            assertEquals(Alasan.PENERIMAAN,
                    mutasiStokRepository.findById(originalMutationId).orElseThrow().getAlasan());
        }
        mockMvc.perform(put(path, expired.getId()).header(HttpHeaders.AUTHORIZATION, petugas)
                        .contentType("application/json").content(json))
                .andExpect(status().isConflict());
        mockMvc.perform(get("/mutasi").header(HttpHeaders.AUTHORIZATION, petugas)
                        .param("alasan", "KEDALUWARSA").param("jenis", "KELUAR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].alasan").value("KEDALUWARSA"))
                .andExpect(jsonPath("$.data[0].dilakukanOleh").value("akun-uji"))
                .andExpect(jsonPath("$.data[0].namaPelaku").value("Pengguna Uji"));
    }

    private BatchPersediaan receiveStockBatch(
            PesananPembelian order, DetailPesananPembelian detail, double quantity, LocalDate expiry) {
        var line = received(detail, quantity, expiry);
        receive(order, order.getTanggalPesan().atTime(12, 0), List.of(line));
        return batchPersediaanRepository.findAllByDapurIdAndBahanBakuId(
                        order.getDapur().getId(), detail.getBahanBaku().getId()).stream()
                .filter(batch -> line.getKodeBatch().equals(batch.getKodeBatch()))
                .findFirst().orElseThrow();
    }

    private String authorization(String role, String dapurId) {
        return authorization(role, dapurId, jwtIssuer, jwtSecret, Instant.now().plusSeconds(300));
    }

    private String authorization(String role, String dapurId, String issuer, String secret, Instant expires) {
        var claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject("akun-uji")
                .issuedAt(expires.minusSeconds(600))
                .expiresAt(expires)
                .claim("nama", "Pengguna Uji")
                .claim("role", role);
        if (dapurId != null) {
            claims.claim("dapurId", dapurId);
        }
        var key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        var encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
        return "Bearer " + encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims.build())).getTokenValue();
    }

    @TestConfiguration
    static class MethodSecurityTestConfig {
        @Bean
        MethodSecurityTestController methodSecurityTestController() {
            return new MethodSecurityTestController();
        }
    }

    @TestComponent
    @RestController
    static class MethodSecurityTestController {
        @GetMapping("/test-admin")
        @PreAuthorize("hasRole('ADMIN')")
        public String admin() {
            return "admin";
        }
    }

    private BahanBaku saveBahan(String id, String nama, Satuan satuan, Status status) {
        return bahanBakuRepository.save(
                BahanBaku.builder()
                        .id(id)
                        .nama(nama)
                        .kategori("Test")
                        .satuan(satuan)
                        .stokMinimum(3)
                        .status(status)
                        .build());
    }

    private PesananPembelian createPesanan(double jumlahBeras, double jumlahTelur) {
        return pesananPembelianService.createPesanan(
                basePesananRequest(
                        List.of(
                                detail(beras.getId(), (long) jumlahBeras, 25_000),
                                detail(telur.getId(), (long) jumlahTelur, 10_000))));
    }

    private CreatePesananRequest basePesananRequest(List<CreateDetailPesananRequest> details) {
        return CreatePesananRequest.builder()
                .dapurId(dapur.getId())
                .pemasokId(pemasok.getId())
                .tanggalPesanan(LocalDate.now().minusDays(1))
                .estimasiTiba(LocalDate.now().plusDays(1))
                .catatan("Pesanan test")
                .createDetailPesananRequest(details)
                .build();
    }

    private CreateDetailPesananRequest detail(String bahanId, long jumlah, long hargaSatuan) {
        return CreateDetailPesananRequest.builder()
                .bahanBakuId(bahanId)
                .jumlahDipesan(jumlah)
                .hargaSatuan(hargaSatuan)
                .build();
    }

    private List<DetailPesananPembelian> getDetails(PesananPembelian pesanan) {
        return detailPesananPembelianRepository.findAllByPesananId(pesanan.getId());
    }

    private void receive(
            PesananPembelian pesanan,
            LocalDateTime tanggal,
            List<CatatDetailPenerimaanRequest> details) {
        assertNotNull(
                penerimaanBarangService.catatPenerimaan(
                        CatatPenerimaanRequest.builder()
                                .pesananId(pesanan.getId())
                                .tanggalPenerimaan(tanggal)
                                .nomorDokumen("SJ-TEST")
                                .detailPenerimaan(details)
                                .build()));
    }

    private CatatDetailPenerimaanRequest received(
            DetailPesananPembelian detail, double jumlah, LocalDate expiry) {
        return CatatDetailPenerimaanRequest.builder()
                .detailPesananId(detail.getId())
                .jumlahDiterima(jumlah)
                .jumlahDitolak(0)
                .kodeBatch("LOT-" + detail.getId() + "-" + System.nanoTime())
                .tanggalKadaluarsa(expiry)
                .build();
    }

    private CatatDetailPenerimaanRequest rejected(DetailPesananPembelian detail, double jumlah) {
        return CatatDetailPenerimaanRequest.builder()
                .detailPesananId(detail.getId())
                .jumlahDiterima(0)
                .jumlahDitolak(jumlah)
                .alasanPenolakan("Tidak layak")
                .build();
    }

    private CreatePenyesuaianStokRequest adjustment(
            BatchPersediaan batch, Jenis jenis, double jumlah, String keterangan) {
        return CreatePenyesuaianStokRequest.builder()
                .dapurId(batch.getDapur().getId())
                .bahanId(batch.getBahanBaku().getId())
                .batchId(batch.getId())
                .jenisPenyesuaian(jenis)
                .jumlah(jumlah)
                .keterangan(keterangan)
                .build();
    }
}
