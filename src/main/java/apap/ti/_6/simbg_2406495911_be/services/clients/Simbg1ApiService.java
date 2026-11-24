package apap.ti._6.simbg_2406495911_be.services.clients;

import apap.ti._6.simbg_2406495911_be.exceptions.ServiceUnavailableException;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;

public class Simbg1ApiService {
    private static final String DISETUJUI = "DISETUJUI";
    private final InternalApiClient client;

    public Simbg1ApiService(InternalApiClient client) {
        this.client = client;
    }

    public List<SiklusMenu> findMenuDisetujui(String sekolahId, LocalDate tanggal) {
        List<SiklusMenu> menus =
                client.get(
                        uri ->
                                uri.path("/internal/menu-siklus")
                                        .queryParam("sekolahId", "{sekolahId}")
                                        .queryParam("tanggal", "{tanggal}")
                                        .queryParam("status", DISETUJUI)
                                        .build(sekolahId, tanggal),
                        SiklusMenu.class);
        for (SiklusMenu menu : menus) {
            if (!sekolahId.equals(menu.sekolahId())
                    || !tanggal.equals(menu.tanggal())
                    || !DISETUJUI.equals(menu.status())
                    || !StringUtils.hasText(menu.menuSiklusId())
                    || !StringUtils.hasText(menu.namaMenu())
                    || menu.targetPenerima() == null) {
                throw new ServiceUnavailableException("SIMBG1");
            }
        }
        return menus;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SiklusMenu(
            String menuSiklusId,
            String namaMenu,
            LocalDate tanggal,
            String sekolahId,
            Integer targetPenerima,
            String status) {}
}
