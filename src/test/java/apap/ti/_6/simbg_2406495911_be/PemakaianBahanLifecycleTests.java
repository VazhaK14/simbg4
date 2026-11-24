package apap.ti._6.simbg_2406495911_be;

import static org.hamcrest.Matchers.contains;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import apap.ti._6.simbg_2406495911_be.enums.batchpersediaan.StatusMasaSimpan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Alasan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Jenis;
import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;
import apap.ti._6.simbg_2406495911_be.exceptions.mutasistok.InvalidMutasiStokRequestException;
import apap.ti._6.simbg_2406495911_be.models.BahanBaku;
import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;
import apap.ti._6.simbg_2406495911_be.models.DetailPemakaianBahan;
import apap.ti._6.simbg_2406495911_be.models.DetailPenerimaanBarang;
import apap.ti._6.simbg_2406495911_be.models.MutasiStok;
import apap.ti._6.simbg_2406495911_be.models.PemakaianBahan;
import apap.ti._6.simbg_2406495911_be.repositories.BahanBakuRepository;
import apap.ti._6.simbg_2406495911_be.repositories.BatchPersediaanRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DapurRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DetailPemakaianBahanRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DetailPenerimaanBarangRepository;
import apap.ti._6.simbg_2406495911_be.repositories.MutasiStokRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PemakaianBahanRepository;
import apap.ti._6.simbg_2406495911_be.services.mutasistok.MutasiStokService;
import apap.ti._6.simbg_2406495911_be.utils.MasaSimpanUtil;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import jakarta.persistence.EntityManager;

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
import org.springframework.test.context.transaction.TestTransaction;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:pemakaian-lifecycle;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "app.seed.enabled=true",
    "app.integration.simbg1.url=http://127.0.0.1:1",
    "app.integration.simbg3.url=http://127.0.0.1:1"
})
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class PemakaianBahanLifecycleTests {
    private static final String PEMAKAIAN = "/api/pemakaian";
    private static final String DAPUR = "DPR0001";
    private static final String DAPUR_LAIN = "DPR0002";

    @Autowired private MockMvc mockMvc;
    @Autowired private BahanBakuRepository bahanBakuRepository;
    @Autowired private BatchPersediaanRepository batchRepository;
    @Autowired private DapurRepository dapurRepository;
    @Autowired private DetailPenerimaanBarangRepository penerimaanDetailRepository;
    @Autowired private DetailPemakaianBahanRepository detailRepository;
    @Autowired private PemakaianBahanRepository pemakaianRepository;
    @Autowired private MutasiStokRepository mutasiRepository;
    @Autowired private MutasiStokService mutasiStokService;
    @Autowired private EntityManager entityManager;
    @Value("${app.jwt.secret}") private String jwtSecret;
    @Value("${app.jwt.issuer}") private String jwtIssuer;

    @Test
    void seededStockHasAnOpeningMutationRecordedBySystem() {
        List<MutasiStok> mutations = mutasiRepository.findAll();

        assertEquals(3, mutations.size());
        for (MutasiStok mutasi : mutations) {
            BatchPersediaan batch = mutasi.getBatchPersediaan();
            assertEquals(Jenis.MASUK, mutasi.getJenis());
            assertEquals(Alasan.PENERIMAAN, mutasi.getAlasan());
            assertEquals("SISTEM", mutasi.getDilakukanOleh());
            assertEquals("SISTEM", mutasi.getNamaPelaku());
            assertEquals(batch.getDetailPenerimaanBarang().getId(), mutasi.getReferensiId());
            assertEquals(0, mutasi.getStokSebelum());
            assertEquals(batch.getStokAwal(), mutasi.getJumlah());
            assertEquals(batch.getStokTersedia(), mutasi.getStokSesudah());
        }
    }

    @Test
    void usageMutationRequiresMatchingDetailBeforeChangingStock() {
        BatchPersediaan batch = batchRepository.findById("BAT0002").orElseThrow();
        PemakaianBahan pemakaian = savePemakaian("PMK9101", DAPUR, StatusPemakaian.DRAFT);
        saveDetail("DPM9101", pemakaian, "BAH0001", 2);
        long originalMutations = mutasiRepository.count();
        double originalStock = batch.getStokTersedia();

        for (String invalidReference : List.of(pemakaian.getId(), "DPM9101")) {
            assertThrows(InvalidMutasiStokRequestException.class,
                    () -> mutasiStokService.createMutasiStok(
                            batch.getId(), Jenis.KELUAR, 1, Alasan.PEMAKAIAN, invalidReference, null));
        }
        assertEquals(originalStock, batch.getStokTersedia());
        assertEquals(originalMutations, mutasiRepository.count());
    }

    @Test
    void rollbackRestoresBatchAndDiscardsMutation() {
        String batchId = "BAT0002";
        BatchPersediaan batch = batchRepository.findById(batchId).orElseThrow();
        double originalStock = batch.getStokTersedia();
        StatusMasaSimpan originalStatus = batch.getStatusMasaSimpan();
        MutasiStok mutation = mutasiStokService.createMutasiStok(
                batchId, Jenis.KELUAR, originalStock, Alasan.PENYESUAIAN, null, "Uji rollback");
        entityManager.flush();
        assertEquals(StatusMasaSimpan.HABIS, batch.getStatusMasaSimpan());

        TestTransaction.flagForRollback();
        TestTransaction.end();

        BatchPersediaan restored = batchRepository.findById(batchId).orElseThrow();
        assertEquals(originalStock, restored.getStokTersedia());
        assertEquals(originalStatus, restored.getStatusMasaSimpan());
        assertTrue(mutasiRepository.findById(mutation.getId()).isEmpty());
    }

    @Test
    void detailUsesStoredDataAndRecalculatesStockWithKitchenScope() throws Exception {
        PemakaianBahan draft = savePemakaian("PMK9101", DAPUR, StatusPemakaian.DRAFT);
        saveDetail("DPM9101", draft, "BAH0001", 5);
        saveDetail("DPM9102", draft, "BAH0002", 12);
        mutasiStokService.createMutasiStok(
                "BAT0002", Jenis.KELUAR, 2, Alasan.PENYESUAIAN, null, "Uji stok terbaru");

        for (String role : List.of("ADMIN", "KOORDINATOR_BGN", "KEPALA_SPPG", "PETUGAS_SPPG", "AHLI_GIZI")) {
            mockMvc.perform(detailRequest(draft.getId(), role, DAPUR))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data[0].id").value(draft.getId()))
                    .andExpect(jsonPath("$.data[0].namaMenu").value("Menu Uji"))
                    .andExpect(jsonPath("$.data[0].namaPembuat").value("Pembuat"))
                    .andExpect(jsonPath("$.data[0].createdAt").exists())
                    .andExpect(jsonPath("$.data[0].detail[0].jumlahKebutuhan").value(5))
                    .andExpect(jsonPath("$.data[0].detail[0].jumlahDipakai").value(0))
                    .andExpect(jsonPath("$.data[0].detail[0].satuan").value("KG"))
                    .andExpect(jsonPath("$.data[0].detail[0].stokLayak").value(0))
                    .andExpect(jsonPath("$.data[0].detail[0].kekurangan").value(5))
                    .andExpect(jsonPath("$.data[0].detail[1].stokLayak").value(8))
                    .andExpect(jsonPath("$.data[0].detail[1].kekurangan").value(4))
                    .andExpect(jsonPath("$.data[0].mutasiStok").doesNotExist());
        }
        mockMvc.perform(detailRequest(draft.getId(), "AHLI_GIZI", DAPUR_LAIN))
                .andExpect(status().isForbidden());
        mockMvc.perform(detailRequest("PMK9999", "ADMIN", null)).andExpect(status().isNotFound());
    }

    @Test
    void confirmationUsesFefoAndPersistsEachMutationWithItsDetailReference() throws Exception {
        LocalDate today = LocalDate.now();
        saveBatch("BAT9102", today.plusDays(1), today.minusDays(2), 1.25);
        saveBatch("BAT9101", today.plusDays(1), today.minusDays(1), 2.5);
        saveBatch("BAT9103", today.plusDays(8), today.minusDays(3), 5);
        saveBatch("BAT9104", today.plusDays(1), today.minusDays(4), 0);
        PemakaianBahan draft = savePemakaian("PMK9101", DAPUR, StatusPemakaian.DRAFT);
        saveDetail("DPM9101", draft, "BAH0001", 3);
        saveDetail("DPM9102", draft, "BAH0002", 2);
        long originalMutasi = mutasiRepository.count();

        mockMvc.perform(konfirmasi(draft.getId(), "PETUGAS_SPPG", DAPUR)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"detail\":[{\"id\":\"DPM9101\",\"jumlahDipakai\":4}]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].status").value("DIKONFIRMASI"))
                .andExpect(jsonPath("$.data[0].namaPengonfirmasi").value("Pengguna Uji"))
                .andExpect(jsonPath("$.data[0].dikonfirmasiOleh").value("akun-uji"))
                .andExpect(jsonPath("$.data[0].dikonfirmasiAt").exists())
                .andExpect(jsonPath("$.data[0].detail[*].jumlahDipakai").value(contains(4.0, 2.0)))
                .andExpect(jsonPath("$.data[0].mutasiStok[*].batchId").value(contains(
                        "BAT9102", "BAT9101", "BAT9103", "BAT0002")))
                .andExpect(jsonPath("$.data[0].mutasiStok[*].referensiId").value(contains(
                        "DPM9101", "DPM9101", "DPM9101", "DPM9102")))
                .andExpect(jsonPath("$.data[0].mutasiStok[0].jumlah").value(1.25))
                .andExpect(jsonPath("$.data[0].mutasiStok[0].alasan").value("PEMAKAIAN"))
                .andExpect(jsonPath("$.data[0].mutasiStok[0].jenis").value("KELUAR"))
                .andExpect(jsonPath("$.data[0].mutasiStok[0].namaPelaku").value("Pengguna Uji"));

        entityManager.clear();
        assertEquals(10, batchRepository.findById("BAT0001").orElseThrow().getStokTersedia());
        assertEquals(0, batchRepository.findById("BAT9104").orElseThrow().getStokTersedia());
        assertEquals(StatusMasaSimpan.HABIS, batchRepository.findById("BAT9102").orElseThrow().getStatusMasaSimpan());
        assertEquals(4.75, batchRepository.findById("BAT9103").orElseThrow().getStokTersedia());
        assertEquals(originalMutasi + 4, mutasiRepository.count());

        mockMvc.perform(post("/api/mutasi/adjustment").contextPath("/api")
                        .header(HttpHeaders.AUTHORIZATION, authorization("PETUGAS_SPPG", DAPUR))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"dapurId":"DPR0001","bahanBakuId":"BAH0002","batchId":"BAT0002",
                                 "jenis":"MASUK","jumlah":1,"keterangan":"Koreksi stok setelah konfirmasi"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data[0].alasan").value("PENYESUAIAN"))
                .andExpect(jsonPath("$.data[0].stokSesudah").value(9));
        mockMvc.perform(detailRequest(draft.getId(), "ADMIN", null))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].status").value("DIKONFIRMASI"))
                .andExpect(jsonPath("$.data[0].detail[1].stokLayak").value(9))
                .andExpect(jsonPath("$.data[0].mutasiStok.length()").value(4))
                .andExpect(jsonPath("$.data[0].mutasiStok[0].kodeBatch").value("BAT9102"))
                .andExpect(jsonPath("$.data[0].mutasiStok[0].tanggalKedaluwarsa")
                        .value(today.plusDays(1).toString()));
        mockMvc.perform(konfirmasi(draft.getId(), "ADMIN", null)).andExpect(status().isConflict());
        mockMvc.perform(batalkan(draft.getId(), "Koreksi", "ADMIN", null)).andExpect(status().isConflict());
        assertEquals(originalMutasi + 5, mutasiRepository.count());
    }

    @Test
    void stockEligibilityRequiresUsableStatusPositiveQuantityAndFutureExpiry() throws Exception {
        LocalDate today = LocalDate.now();
        saveBatch("BAT9110", today.plusDays(3), today.minusDays(1), 10)
                .setStatusMasaSimpan(StatusMasaSimpan.KADALUWARSA);
        saveBatch("BAT9111", today.plusDays(4), today.minusDays(1), 10)
                .setStatusMasaSimpan(StatusMasaSimpan.HABIS);
        saveBatch("BAT9112", today, today.minusDays(1), 10)
                .setStatusMasaSimpan(StatusMasaSimpan.AMAN);
        saveBatch("BAT9113", today.plusDays(5), today.minusDays(1), 0)
                .setStatusMasaSimpan(StatusMasaSimpan.MENDEKATI_KADALUWARSA);
        PemakaianBahan draft = savePemakaian("PMK9101", DAPUR, StatusPemakaian.DRAFT);
        saveDetail("DPM9101", draft, "BAH0001", 3);
        long originalMutasi = mutasiRepository.count();

        mockMvc.perform(detailRequest(draft.getId(), "ADMIN", null))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].detail[0].stokLayak").value(0))
                .andExpect(jsonPath("$.data[0].detail[0].kekurangan").value(3));
        mockMvc.perform(konfirmasi(draft.getId(), "ADMIN", null))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.data[0].stokLayak").value(0))
                .andExpect(jsonPath("$.data[0].kurang").value(3));
        assertEquals(originalMutasi, mutasiRepository.count());
        assertEquals(10, batchRepository.findById("BAT9110").orElseThrow().getStokTersedia());
        assertEquals(10, batchRepository.findById("BAT9111").orElseThrow().getStokTersedia());
        assertEquals(10, batchRepository.findById("BAT9112").orElseThrow().getStokTersedia());
        assertEquals(0, batchRepository.findById("BAT9113").orElseThrow().getStokTersedia());
    }

    @Test
    void shortageReportsEveryDeficientIngredientAndLeavesAllStockAndUsageIntact() throws Exception {
        PemakaianBahan draft = savePemakaian("PMK9101", DAPUR, StatusPemakaian.DRAFT);
        saveDetail("DPM9101", draft, "BAH0003", 2);
        saveDetail("DPM9102", draft, "BAH0001", 5);
        saveDetail("DPM9103", draft, "BAH0002", 12);
        long originalMutasi = mutasiRepository.count();

        mockMvc.perform(konfirmasi(draft.getId(), "ADMIN", null))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.data[*].bahanBakuId").value(contains("BAH0001", "BAH0002")))
                .andExpect(jsonPath("$.data[0].dibutuhkan").value(5))
                .andExpect(jsonPath("$.data[0].stokLayak").value(0))
                .andExpect(jsonPath("$.data[0].kurang").value(5))
                .andExpect(jsonPath("$.data[1].dibutuhkan").value(12))
                .andExpect(jsonPath("$.data[1].stokLayak").value(10))
                .andExpect(jsonPath("$.data[1].kurang").value(2));

        assertEquals(originalMutasi, mutasiRepository.count());
        assertEquals(10, batchRepository.findById("BAT0003").orElseThrow().getStokTersedia());
        assertEquals(StatusPemakaian.DRAFT, pemakaianRepository.findById(draft.getId()).orElseThrow().getStatus());
        assertEquals(0, detailRepository.findById("DPM9101").orElseThrow().getJumlahDipakai());
    }

    @Test
    void validatesConfirmationPayloadAndDefaultsToRequirementWhenBodyIsOmitted() throws Exception {
        PemakaianBahan draft = savePemakaian("PMK9101", DAPUR, StatusPemakaian.DRAFT);
        saveDetail("DPM9101", draft, "BAH0002", 2);
        PemakaianBahan other = savePemakaian("PMK9102", DAPUR, StatusPemakaian.DRAFT);
        saveDetail("DPM9102", other, "BAH0002", 2);

        for (String detail : List.of(
                "{\"id\":\"DPM9102\",\"jumlahDipakai\":1}",
                "{\"id\":\"DPM9101\",\"jumlahDipakai\":0}",
                "{\"id\":\"DPM9101\"}",
                "null",
                "{\"id\":\"DPM9101\",\"jumlahDipakai\":1},{\"id\":\"DPM9101\",\"jumlahDipakai\":2}")) {
            mockMvc.perform(konfirmasi(draft.getId(), "ADMIN", null)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"detail\":[" + detail + "]}"))
                    .andExpect(status().isBadRequest());
        }
        mockMvc.perform(konfirmasi(draft.getId(), "ADMIN", null))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].detail[0].jumlahDipakai").value(2));
    }

    @Test
    void cancellationIsFinalAuditedAndDoesNotChangeStock() throws Exception {
        PemakaianBahan draft = savePemakaian("PMK9101", DAPUR, StatusPemakaian.DRAFT);
        saveDetail("DPM9101", draft, "BAH0002", 2);
        long originalMutasi = mutasiRepository.count();

        mockMvc.perform(batalkan(draft.getId(), "  ", "ADMIN", null)).andExpect(status().isBadRequest());
        mockMvc.perform(batalkan(draft.getId(), "Ubah menu", "PETUGAS_SPPG", DAPUR_LAIN))
                .andExpect(status().isForbidden());
        mockMvc.perform(batalkan("PMK9999", "Ubah menu", "ADMIN", null)).andExpect(status().isNotFound());
        mockMvc.perform(batalkan(draft.getId(), "Ubah menu", "PETUGAS_SPPG", DAPUR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].status").value("DIBATALKAN"))
                .andExpect(jsonPath("$.data[0].alasanPembatalan").value("Ubah menu"))
                .andExpect(jsonPath("$.data[0].dikonfirmasiOleh").value("akun-uji"))
                .andExpect(jsonPath("$.data[0].namaPengonfirmasi").value("Pengguna Uji"))
                .andExpect(jsonPath("$.data[0].dikonfirmasiAt").exists());
        entityManager.clear();
        mockMvc.perform(detailRequest(draft.getId(), "KEPALA_SPPG", DAPUR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].alasanPembatalan").value("Ubah menu"))
                .andExpect(jsonPath("$.data[0].mutasiStok").doesNotExist());
        mockMvc.perform(konfirmasi(draft.getId(), "ADMIN", null)).andExpect(status().isConflict());
        mockMvc.perform(batalkan(draft.getId(), "Ulang", "ADMIN", null)).andExpect(status().isConflict());
        assertEquals(originalMutasi, mutasiRepository.count());
        assertEquals(10, batchRepository.findById("BAT0002").orElseThrow().getStokTersedia());
    }

    @Test
    void endpointsRejectMissingJwtForbiddenRolesAndCrossKitchenWrites() throws Exception {
        PemakaianBahan draft = savePemakaian("PMK9101", DAPUR, StatusPemakaian.DRAFT);
        for (MockHttpServletRequestBuilder request : List.of(
                get(PEMAKAIAN + "/PMK9101"), put(PEMAKAIAN + "/PMK9101/konfirmasi"), put(PEMAKAIAN + "/batalkan"))) {
            mockMvc.perform(request.contextPath("/api"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value("Unauthorized. silakan login terlebih dahulu"));
            mockMvc.perform(request.header(HttpHeaders.AUTHORIZATION, "Bearer token-tidak-valid"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value("Unauthorized. silakan login terlebih dahulu"));
        }
        mockMvc.perform(detailRequest(draft.getId(), "OPERATOR_SEKOLAH", null))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Anda tidak memiliki akses ke resource ini."));
        for (String role : List.of("KEPALA_SPPG", "KOORDINATOR_BGN", "AHLI_GIZI", "OPERATOR_SEKOLAH")) {
            mockMvc.perform(konfirmasi(draft.getId(), role, DAPUR))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.message").value("Anda tidak memiliki akses ke resource ini."));
            mockMvc.perform(batalkan(draft.getId(), "", role, DAPUR))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.message").value("Anda tidak memiliki akses ke resource ini."));
        }
        mockMvc.perform(konfirmasi(draft.getId(), "PETUGAS_SPPG", DAPUR_LAIN)).andExpect(status().isForbidden());
        mockMvc.perform(konfirmasi("PMK9999", "ADMIN", null)).andExpect(status().isNotFound());
    }

    private PemakaianBahan savePemakaian(String id, String dapur, StatusPemakaian status) {
        return pemakaianRepository.save(PemakaianBahan.builder()
                .id(id).dapur(dapurRepository.findById(dapur).orElseThrow()).menuSiklusId("MSK0001")
                .namaMenu("Menu Uji").tanggalProduksi(LocalDate.now()).jumlahPorsi(100)
                .status(status).dibuatOleh("akun-pembuat").namaPembuat("Pembuat").build());
    }

    private void saveDetail(String id, PemakaianBahan pemakaian, String bahanId, double kebutuhan) {
        BahanBaku bahan = bahanBakuRepository.findById(bahanId).orElseThrow();
        detailRepository.save(DetailPemakaianBahan.builder().id(id).pemakaianBahan(pemakaian)
                .bahanBaku(bahan).satuan(bahan.getSatuan()).jumlahKebutuhan(kebutuhan).build());
    }

    private BatchPersediaan saveBatch(String id, LocalDate expiry, LocalDate tanggalMasuk, double stok) {
        DetailPenerimaanBarang asal = penerimaanDetailRepository.findById("DTR0001").orElseThrow();
        DetailPenerimaanBarang penerimaan = penerimaanDetailRepository.save(DetailPenerimaanBarang.builder()
                .id("DTR-" + id).penerimaan(asal.getPenerimaan()).detailPesanan(asal.getDetailPesanan())
                .jumlahDiterima(Math.max(stok, 1)).kodeBatch(id).tanggalKadaluarsa(expiry).build());
        return batchRepository.save(BatchPersediaan.builder()
                .id(id).dapur(dapurRepository.findById(DAPUR).orElseThrow())
                .bahanBaku(asal.getDetailPesanan().getBahanBaku()).detailPenerimaanBarang(penerimaan)
                .kodeBatch(id).tanggalMasuk(tanggalMasuk.atTime(12, 0)).tanggalKadaluarsa(expiry)
                .stokAwal(Math.max(stok, 1)).stokTersedia(stok)
                .statusMasaSimpan(MasaSimpanUtil.determineStatus(stok, expiry, LocalDate.now())).build());
    }

    private MockHttpServletRequestBuilder detailRequest(String id, String role, String dapur) {
        return get(PEMAKAIAN + "/{id}", id).contextPath("/api")
                .header(HttpHeaders.AUTHORIZATION, authorization(role, dapur));
    }

    private MockHttpServletRequestBuilder konfirmasi(String id, String role, String dapur) {
        return put(PEMAKAIAN + "/{id}/konfirmasi", id).contextPath("/api")
                .header(HttpHeaders.AUTHORIZATION, authorization(role, dapur));
    }

    private MockHttpServletRequestBuilder batalkan(String id, String alasan, String role, String dapur) {
        return put(PEMAKAIAN + "/batalkan").contextPath("/api").contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, authorization(role, dapur))
                .content("{\"id\":\"%s\",\"alasan\":\"%s\"}".formatted(id, alasan));
    }

    private String authorization(String role, String dapur) {
        Instant now = Instant.now();
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder().issuer(jwtIssuer).subject("akun-uji").issuedAt(now)
                .expiresAt(now.plusSeconds(300)).claim("role", role).claim("nama", "Pengguna Uji");
        if (dapur != null) {
            claims.claim("dapurId", dapur);
        }
        SecretKeySpec key = new SecretKeySpec(jwtSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        return "Bearer " + new NimbusJwtEncoder(new ImmutableSecret<>(key)).encode(
                JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims.build())).getTokenValue();
    }
}
