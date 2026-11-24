package apap.ti._6.simbg_2406495911_be.services.clients;

import apap.ti._6.simbg_2406495911_be.dto.integration.simbg3.PemetaanSekolah;
import apap.ti._6.simbg_2406495911_be.exceptions.ServiceUnavailableException;

import org.springframework.util.StringUtils;

import java.util.List;

public class Simbg3ApiServiceImpl implements Simbg3ApiService {
    private final RestInternalApiClient client;

    public Simbg3ApiServiceImpl(RestInternalApiClient client) {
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
            if (!StringUtils.hasText(sekolah.getSekolahId())
                    || !StringUtils.hasText(sekolah.getNamaSekolah())) {
                throw new ServiceUnavailableException("SIMBG3");
            }
        }
        return pemetaan;
    }
}
