package apap.ti._6.simbg_2406495911_be.services.clients;

import apap.ti._6.simbg_2406495911_be.dto.integration.simbg1.KebutuhanBahanMenu;
import apap.ti._6.simbg_2406495911_be.dto.integration.simbg1.BahanBakuMbg1;
import apap.ti._6.simbg_2406495911_be.dto.integration.simbg1.SiklusMenu;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface Simbg1ApiService {

    public List<SiklusMenu> findMenuDisetujui(String sekolahId, LocalDate tanggal);

    Optional<SiklusMenu> findMenuDetail(String menuSiklusId, String token);

    Optional<KebutuhanBahanMenu> findKebutuhanBahan(String menuSiklusId);

    List<BahanBakuMbg1> findBahanBaku(Instant updatedSince);
}
