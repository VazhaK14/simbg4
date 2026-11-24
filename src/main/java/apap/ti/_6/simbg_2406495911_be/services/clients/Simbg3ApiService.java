package apap.ti._6.simbg_2406495911_be.services.clients;

import apap.ti._6.simbg_2406495911_be.dto.integration.simbg3.PemetaanSekolah;

import java.util.List;

public interface Simbg3ApiService {

    public List<PemetaanSekolah> findSekolahByDapur(String dapurId);
}
