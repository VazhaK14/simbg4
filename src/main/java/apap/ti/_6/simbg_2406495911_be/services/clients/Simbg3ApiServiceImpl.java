package apap.ti._6.simbg_2406495911_be.services.clients;

import apap.ti._6.simbg_2406495911_be.dto.integration.simbg3.DapurMbg3;
import apap.ti._6.simbg_2406495911_be.dto.integration.simbg3.PemetaanSekolah;
import apap.ti._6.simbg_2406495911_be.exceptions.ServiceUnavailableException;

import org.springframework.util.StringUtils;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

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

    @Override
    public List<DapurMbg3> findDapur() {
        List<DapurMbg3> items = client.get(uri -> uri.path("/internal/dapur").build(), DapurMbg3.class);
        Set<String> ids = new HashSet<>();
        for (DapurMbg3 item : items) {
            if (!StringUtils.hasText(item.getId()) || !ids.add(item.getId())
                    || !StringUtils.hasText(item.getNamaDapur()) || !StringUtils.hasText(item.getAlamat())) {
                throw new ServiceUnavailableException("SIMBG3");
            }
        }
        return items;
    }
}
