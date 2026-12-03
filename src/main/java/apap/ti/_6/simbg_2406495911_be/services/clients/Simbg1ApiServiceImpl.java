package apap.ti._6.simbg_2406495911_be.services.clients;

import apap.ti._6.simbg_2406495911_be.dto.integration.simbg1.BahanBakuMbg1;
import apap.ti._6.simbg_2406495911_be.dto.integration.simbg1.KebutuhanBahanMenu;
import apap.ti._6.simbg_2406495911_be.dto.integration.simbg1.SiklusMenu;
import apap.ti._6.simbg_2406495911_be.enums.bahanbaku.Satuan;
import apap.ti._6.simbg_2406495911_be.enums.clients.StatusSiklusMenu;
import apap.ti._6.simbg_2406495911_be.exceptions.ServiceUnavailableException;

import org.springframework.util.StringUtils;
import org.springframework.web.client.HttpClientErrorException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

public class Simbg1ApiServiceImpl implements Simbg1ApiService {
    private static final Pattern ID_BAHAN = Pattern.compile("BHN[0-9]{4,}");
    private static final Set<Satuan> SATUAN_MBG1 =
            EnumSet.of(Satuan.GRAM, Satuan.MILILITER, Satuan.BUTIR, Satuan.BUNGKUS);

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
    public Optional<SiklusMenu> findMenuDetail(String menuSiklusId, String token) {
        return client.getOneWithBearer(
                uri -> uri.path("/menu/{id}").build(menuSiklusId), SiklusMenu.class, token);
    }

    @Override
    public Optional<KebutuhanBahanMenu> findKebutuhanBahan(String menuSiklusId) {
        return client.getOne(
                uri -> uri.path("/internal/menu-siklus/{id}/kebutuhan-bahan").build(menuSiklusId),
                KebutuhanBahanMenu.class);
    }

    @Override
    public List<BahanBakuMbg1> findBahanBaku(Instant updatedSince) {
        List<BahanBakuMbg1> items;
        try {
            items = client.get(uri -> {
                uri.path("/internal/bahan-baku");
                return updatedSince == null
                        ? uri.build()
                        : uri.queryParam("updatedSince", "{updatedSince}").build(updatedSince);
            }, BahanBakuMbg1.class);
        } catch (ServiceUnavailableException exception) {
            if (updatedSince == null || !(exception.getCause() instanceof HttpClientErrorException.BadRequest)) {
                throw exception;
            }
            // Some SIMBG1 deployments only support a full response.
            items = client.get(uri -> uri.path("/internal/bahan-baku").build(), BahanBakuMbg1.class);
        }

        Set<String> ids = new HashSet<>();
        for (BahanBakuMbg1 item : items) {
            if (item.getId() == null || !ID_BAHAN.matcher(item.getId()).matches() || !ids.add(item.getId())
                    || !StringUtils.hasText(item.getNama()) || !StringUtils.hasText(item.getKategori())
                    || !SATUAN_MBG1.contains(item.getSatuan()) || item.statusLokal() == null
                    || !StringUtils.hasText(item.getUpdatedAt())) {
                throw new ServiceUnavailableException("SIMBG1");
            }
            try {
                item.waktuPerubahan();
            } catch (DateTimeParseException exception) {
                throw new ServiceUnavailableException("SIMBG1", exception);
            }
        }
        return updatedSince == null ? items : items.stream()
                .filter(item -> item.waktuPerubahan().isAfter(updatedSince))
                .toList();
    }
}
