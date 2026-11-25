package apap.ti._6.simbg_2406495911_be.support;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import apap.ti._6.simbg_2406495911_be.dto.requests.pemasok.CreatePemasokRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.penerimaanbarang.CatatDetailPenerimaanRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.penerimaanbarang.CatatPenerimaanRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.pesananpembelian.CreateDetailPesananRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.pesananpembelian.CreatePesananRequest;
import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.enums.bahanbaku.Satuan;
import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;
import apap.ti._6.simbg_2406495911_be.models.BahanBaku;
import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;
import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.models.DetailPesananPembelian;
import apap.ti._6.simbg_2406495911_be.models.PemakaianBahan;
import apap.ti._6.simbg_2406495911_be.models.Pemasok;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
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

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@AutoConfigureMockMvc
@Import(SimbgIntegrationTestSupport.MethodSecurityTestConfig.class)
public abstract class SimbgIntegrationTestSupport {
    @Autowired protected MockMvc mockMvc;
    @Autowired protected ObjectMapper objectMapper;
    @Autowired protected EntityManager entityManager;
    @Autowired protected DapurRepository dapurRepository;
    @Autowired protected BahanBakuRepository bahanBakuRepository;
    @Autowired protected DetailPesananPembelianRepository detailPesananPembelianRepository;
    @Autowired protected BatchPersediaanRepository batchPersediaanRepository;
    @Autowired protected MutasiStokRepository mutasiStokRepository;
    @Autowired protected PemakaianBahanRepository pemakaianBahanRepository;
    @Autowired protected PenerimaanBarangRepository penerimaanBarangRepository;
    @Autowired protected PemasokService pemasokService;
    @Autowired protected PesananPembelianService pesananPembelianService;
    @Autowired protected PenerimaanBarangService penerimaanBarangService;
    @Autowired protected BatchPersediaanService batchPersediaanService;
    @Autowired protected MutasiStokService mutasiStokService;
    @Value("${app.jwt.secret}") protected String jwtSecret;
    @Value("${app.jwt.issuer}") protected String jwtIssuer;
    @Value("${app.internal-api-key}") protected String internalApiKey;

    protected Dapur dapur;
    protected Pemasok pemasok;
    protected BahanBaku beras;
    protected BahanBaku telur;
    protected String adminAuthorization;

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

    protected void savePemakaianForBeranda(String id, Dapur dapur, StatusPemakaian status) {
        pemakaianBahanRepository.save(PemakaianBahan.builder()
                .id(id).dapur(dapur).menuSiklusId("MENU-" + id).status(status).build());
    }

    protected BatchPersediaan receiveStockBatch(
            PesananPembelian order, DetailPesananPembelian detail, double quantity, LocalDate expiry) {
        CatatDetailPenerimaanRequest line = received(detail, quantity, expiry);
        receive(order, order.getTanggalPesan().atTime(12, 0), List.of(line));
        return batchPersediaanRepository.findAllByDapurIdAndBahanBakuId(
                        order.getDapur().getId(), detail.getBahanBaku().getId()).stream()
                .filter(batch -> line.getKodeBatch().equals(batch.getKodeBatch()))
                .findFirst().orElseThrow();
    }

    protected String authorization(String role, String dapurId) {
        return authorization(role, dapurId, jwtIssuer, jwtSecret, Instant.now().plusSeconds(300));
    }

    protected String authorization(String role, String dapurId, String issuer, String secret, Instant expires) {
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject("akun-uji")
                .issuedAt(expires.minusSeconds(600))
                .expiresAt(expires)
                .claim("nama", "Pengguna Uji")
                .claim("role", role);
        if (dapurId != null) {
            claims.claim("dapurId", dapurId);
        }
        SecretKeySpec key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        NimbusJwtEncoder encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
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

    protected BahanBaku saveBahan(String id, String nama, Satuan satuan, Status status) {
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

    protected PesananPembelian createPesanan(double jumlahBeras, double jumlahTelur) {
        return pesananPembelianService.createPesanan(
                basePesananRequest(
                        List.of(
                                detail(beras.getId(), (long) jumlahBeras, 25_000),
                                detail(telur.getId(), (long) jumlahTelur, 10_000))));
    }

    protected CreatePesananRequest basePesananRequest(List<CreateDetailPesananRequest> details) {
        return CreatePesananRequest.builder()
                .dapurId(dapur.getId())
                .pemasokId(pemasok.getId())
                .tanggalPesanan(LocalDate.now().minusDays(1))
                .estimasiTiba(LocalDate.now().plusDays(1))
                .catatan("Pesanan test")
                .createDetailPesananRequest(details)
                .build();
    }

    protected CreateDetailPesananRequest detail(String bahanId, long jumlah, long hargaSatuan) {
        return CreateDetailPesananRequest.builder()
                .bahanBakuId(bahanId)
                .jumlahDipesan(jumlah)
                .hargaSatuan(hargaSatuan)
                .build();
    }

    protected List<DetailPesananPembelian> getDetails(PesananPembelian pesanan) {
        return detailPesananPembelianRepository.findAllByPesananId(pesanan.getId());
    }

    protected void receive(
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

    protected CatatDetailPenerimaanRequest received(
            DetailPesananPembelian detail, double jumlah, LocalDate expiry) {
        return CatatDetailPenerimaanRequest.builder()
                .detailPesananId(detail.getId())
                .jumlahDiterima(jumlah)
                .jumlahDitolak(0)
                .kodeBatch("LOT-" + detail.getId() + "-" + System.nanoTime())
                .tanggalKadaluarsa(expiry)
                .build();
    }

    protected CatatDetailPenerimaanRequest rejected(DetailPesananPembelian detail, double jumlah) {
        return CatatDetailPenerimaanRequest.builder()
                .detailPesananId(detail.getId())
                .jumlahDiterima(0)
                .jumlahDitolak(jumlah)
                .alasanPenolakan("Tidak layak")
                .build();
    }

}
