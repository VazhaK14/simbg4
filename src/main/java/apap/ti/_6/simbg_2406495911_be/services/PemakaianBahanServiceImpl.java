package apap.ti._6.simbg_2406495911_be.services;

import apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian.MenuSiklusTersediaResponse;
import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;
import apap.ti._6.simbg_2406495911_be.exceptions.ResourceAccessDeniedException;
import apap.ti._6.simbg_2406495911_be.exceptions.pemakaian.InvalidPemakaianRequestException;
import apap.ti._6.simbg_2406495911_be.repositories.PemakaianBahanRepository;
import apap.ti._6.simbg_2406495911_be.security.DapurScope;
import apap.ti._6.simbg_2406495911_be.security.UserRole;
import apap.ti._6.simbg_2406495911_be.services.clients.Simbg1ApiService;
import apap.ti._6.simbg_2406495911_be.services.clients.Simbg3ApiService;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class PemakaianBahanServiceImpl implements PemakaianBahanService {
    private final Simbg1ApiService simbg1ApiService;
    private final Simbg3ApiService simbg3ApiService;
    private final PemakaianBahanRepository pemakaianBahanRepository;

    public PemakaianBahanServiceImpl(
            Simbg1ApiService simbg1ApiService, Simbg3ApiService simbg3ApiService,
            PemakaianBahanRepository pemakaianBahanRepository) {
        this.simbg1ApiService = simbg1ApiService;
        this.simbg3ApiService = simbg3ApiService;
        this.pemakaianBahanRepository = pemakaianBahanRepository;
    }

    @Override
    public List<MenuSiklusTersediaResponse> findMenuSiklusTersedia(LocalDate tanggal, String dapurId) {
        String targetDapur = resolveDapurId(dapurId);
        List<MenuSiklusTersediaResponse> menuTersedia = new ArrayList<>();
        for (var sekolah : simbg3ApiService.findSekolahByDapur(targetDapur)) {
            for (var menu : simbg1ApiService.findMenuDisetujui(sekolah.sekolahId(), tanggal)) {
                menuTersedia.add(new MenuSiklusTersediaResponse(
                        menu.menuSiklusId(), menu.namaMenu(), menu.tanggal(),
                        sekolah.sekolahId(), sekolah.namaSekolah(), menu.targetPenerima()));
            }
        }

        if (menuTersedia.isEmpty()) {
            return List.of();
        }
        var menuIds = menuTersedia.stream().map(MenuSiklusTersediaResponse::menuSiklusId).toList();
        Set<String> menuTerpakai = pemakaianBahanRepository.findMenuSiklusIdsWithStatusOtherThan(
                targetDapur, menuIds, StatusPemakaian.DIBATALKAN);
        return menuTersedia.stream()
                .filter(menu -> !menuTerpakai.contains(menu.menuSiklusId()))
                .toList();
    }

    private String resolveDapurId(String dapurId) {
        DapurScope scope = DapurScope.current();
        if (scope.role() == UserRole.ADMIN) {
            if (!StringUtils.hasText(dapurId)) {
                throw new InvalidPemakaianRequestException("Parameter dapurId wajib diisi untuk ADMIN");
            }
            return dapurId.trim();
        }
        if (scope.role() == UserRole.PETUGAS_SPPG && scope.dapurId() != null) {
            return scope.dapurId();
        }
        throw new ResourceAccessDeniedException();
    }
}
