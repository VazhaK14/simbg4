package apap.ti._6.simbg_2406495911_be.services.clients;

import apap.ti._6.simbg_2406495911_be.dto.integration.simbg1.KebutuhanBahanMenu;
import apap.ti._6.simbg_2406495911_be.dto.integration.simbg1.SiklusMenu;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface Simbg1ApiService {

    public List<SiklusMenu> findMenuDisetujui(String sekolahId, LocalDate tanggal);

    Optional<KebutuhanBahanMenu> findKebutuhanBahan(String menuSiklusId);
}
