package apap.ti._6.simbg_2406495911_be.services.clients;

import apap.ti._6.simbg_2406495911_be.exceptions.ServiceUnavailableException;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import org.springframework.util.StringUtils;

import java.util.List;

public class Simbg3ApiService {
    private final InternalApiClient client;

    public Simbg3ApiService(InternalApiClient client) {
        this.client = client;
    }

    public List<PemetaanSekolah> findSekolahByDapur(String dapurId) {
        List<PemetaanSekolah> pemetaan =
                client.get(
                        uri ->
                                uri.path("/internal/pemetaan-sekolah")
                                        .queryParam("dapurId", "{dapurId}")
                                        .build(dapurId),
                        PemetaanSekolah.class);
        for (PemetaanSekolah sekolah : pemetaan) {
            if (!StringUtils.hasText(sekolah.sekolahId())
                    || !StringUtils.hasText(sekolah.namaSekolah())) {
                throw new ServiceUnavailableException("SIMBG3");
            }
        }
        return pemetaan;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PemetaanSekolah(String sekolahId, String namaSekolah) {}
}
