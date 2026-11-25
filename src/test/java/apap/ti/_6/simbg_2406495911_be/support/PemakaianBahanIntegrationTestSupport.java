package apap.ti._6.simbg_2406495911_be.support;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;
import apap.ti._6.simbg_2406495911_be.models.BahanBaku;
import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;
import apap.ti._6.simbg_2406495911_be.models.DetailPemakaianBahan;
import apap.ti._6.simbg_2406495911_be.models.DetailPenerimaanBarang;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.spec.SecretKeySpec;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:pemakaian-lifecycle;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "app.seed.enabled=true",
    "app.integration.simbg1.url=http://127.0.0.1:1",
    "app.integration.simbg3.url=http://127.0.0.1:1"
})
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
public abstract class PemakaianBahanIntegrationTestSupport {
    protected static final String PEMAKAIAN = "/api/pemakaian";
    protected static final String DAPUR = "DPR0001";
    protected static final String DAPUR_LAIN = "DPR0002";

    @Autowired protected MockMvc mockMvc;
    @Autowired protected BahanBakuRepository bahanBakuRepository;
    @Autowired protected BatchPersediaanRepository batchRepository;
    @Autowired protected DapurRepository dapurRepository;
    @Autowired protected DetailPenerimaanBarangRepository penerimaanDetailRepository;
    @Autowired protected DetailPemakaianBahanRepository detailRepository;
    @Autowired protected PemakaianBahanRepository pemakaianRepository;
    @Autowired protected MutasiStokRepository mutasiRepository;
    @Autowired protected MutasiStokService mutasiStokService;
    @Autowired protected EntityManager entityManager;
    @Value("${app.jwt.secret}") protected String jwtSecret;
    @Value("${app.jwt.issuer}") protected String jwtIssuer;

    protected PemakaianBahan savePemakaian(String id, String dapur, StatusPemakaian status) {
        return pemakaianRepository.save(PemakaianBahan.builder()
                .id(id).dapur(dapurRepository.findById(dapur).orElseThrow()).menuSiklusId("MSK0001")
                .namaMenu("Menu Uji").tanggalProduksi(LocalDate.now()).jumlahPorsi(100)
                .status(status).dibuatOleh("akun-pembuat").namaPembuat("Pembuat").build());
    }

    protected void saveDetail(String id, PemakaianBahan pemakaian, String bahanId, double kebutuhan) {
        BahanBaku bahan = bahanBakuRepository.findById(bahanId).orElseThrow();
        detailRepository.save(DetailPemakaianBahan.builder().id(id).pemakaianBahan(pemakaian)
                .bahanBaku(bahan).satuan(bahan.getSatuan()).jumlahKebutuhan(kebutuhan).build());
    }

    protected BatchPersediaan saveBatch(String id, LocalDate expiry, LocalDate tanggalMasuk, double stok) {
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

    protected MockHttpServletRequestBuilder detailRequest(String id, String role, String dapur) {
        return get(PEMAKAIAN + "/{id}", id).contextPath("/api")
                .header(HttpHeaders.AUTHORIZATION, authorization(role, dapur));
    }

    protected MockHttpServletRequestBuilder konfirmasi(String id, String role, String dapur) {
        return put(PEMAKAIAN + "/{id}/konfirmasi", id).contextPath("/api")
                .header(HttpHeaders.AUTHORIZATION, authorization(role, dapur));
    }

    protected MockHttpServletRequestBuilder batalkan(String id, String alasan, String role, String dapur) {
        return put(PEMAKAIAN + "/batalkan").contextPath("/api").contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, authorization(role, dapur))
                .content("{\"id\":\"%s\",\"alasan\":\"%s\"}".formatted(id, alasan));
    }

    protected String authorization(String role, String dapur) {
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
