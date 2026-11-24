package apap.ti._6.simbg_2406495911_be.services.clients;

import apap.ti._6.simbg_2406495911_be.dto.integration.simbg1.KebutuhanBahanMenu;
import apap.ti._6.simbg_2406495911_be.dto.integration.simbg1.SiklusMenu;
import apap.ti._6.simbg_2406495911_be.enums.clients.StatusSiklusMenu;
import apap.ti._6.simbg_2406495911_be.exceptions.ServiceUnavailableException;

import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class Simbg1ApiServiceImpl implements Simbg1ApiService {
    private final RestInternalApiClient client;

    public Simbg1ApiServiceImpl(RestInternalApiClient client) {
        this.client = client;
    }

    @Override
    public List<SiklusMenu> findMenuDisetujui(String sekolahId, LocalDate tanggal) {
        List<SiklusMenu> menus =
                client.get(
                        uri ->
                                uri.path("/internal/menu-siklus")
                                        .queryParam("sekolahId", "{sekolahId}")
                                        .queryParam("tanggal", "{tanggal}")
                                        .queryParam("status", StatusSiklusMenu.DISETUJUI)
                                        .build(sekolahId, tanggal),
                        SiklusMenu.class);
        for (SiklusMenu menu : menus) {
            if (!sekolahId.equals(menu.getSekolahId())
                    || !tanggal.equals(menu.getTanggal())
                    || !StatusSiklusMenu.DISETUJUI.equals(menu.getStatus())
                    || !StringUtils.hasText(menu.getMenuSiklusId())
                    || !StringUtils.hasText(menu.getNamaMenu())
                    || menu.getTargetPenerima() == null) {
                throw new ServiceUnavailableException("SIMBG1");
            }
        }
        return menus;
    }

    @Override
    public Optional<KebutuhanBahanMenu> findKebutuhanBahan(String menuSiklusId) {
        return client.getOne(
                uri -> uri.path("/internal/menu-siklus/{id}/kebutuhan-bahan").build(menuSiklusId),
                KebutuhanBahanMenu.class);
    }
}
