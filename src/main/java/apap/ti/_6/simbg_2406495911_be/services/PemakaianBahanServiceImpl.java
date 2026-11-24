package apap.ti._6.simbg_2406495911_be.services;

import apap.ti._6.simbg_2406495911_be.dto.integration.simbg1.KebutuhanBahanMenu;
import apap.ti._6.simbg_2406495911_be.dto.requests.pemakaian.CreatePemakaianBahanRequest;
import apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian.MenuSiklusTersediaResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian.PemakaianBahanResponse;
import apap.ti._6.simbg_2406495911_be.enums.clients.StatusSiklusMenu;
import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;
import apap.ti._6.simbg_2406495911_be.exceptions.ResourceAccessDeniedException;
import apap.ti._6.simbg_2406495911_be.exceptions.ServiceUnavailableException;
import apap.ti._6.simbg_2406495911_be.exceptions.pemakaian.InvalidPemakaianRequestException;
import apap.ti._6.simbg_2406495911_be.exceptions.pemakaian.MenuSiklusNotFoundException;
import apap.ti._6.simbg_2406495911_be.exceptions.pemakaian.PemakaianConflictException;
import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.repositories.DapurRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PemakaianBahanRepository;
import apap.ti._6.simbg_2406495911_be.security.DapurScope;
import apap.ti._6.simbg_2406495911_be.security.UserRole;
import apap.ti._6.simbg_2406495911_be.services.clients.Simbg1ApiService;
import apap.ti._6.simbg_2406495911_be.services.clients.Simbg3ApiService;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class PemakaianBahanServiceImpl implements PemakaianBahanService {
    private final Simbg1ApiService simbg1ApiService;
    private final Simbg3ApiService simbg3ApiService;
    private final PemakaianBahanRepository pemakaianBahanRepository;
    private final DapurRepository dapurRepository;
    private final PemakaianBahanDraftService draftService;

    public PemakaianBahanServiceImpl(
            Simbg1ApiService simbg1ApiService,
            Simbg3ApiService simbg3ApiService,
            PemakaianBahanRepository pemakaianBahanRepository,
            DapurRepository dapurRepository, PemakaianBahanDraftService draftService) {
        this.simbg1ApiService = simbg1ApiService;
        this.simbg3ApiService = simbg3ApiService;
        this.pemakaianBahanRepository = pemakaianBahanRepository;
        this.dapurRepository = dapurRepository;
        this.draftService = draftService;
    }

    @Override
    public List<MenuSiklusTersediaResponse> findMenuSiklusTersedia(
            LocalDate tanggal, String dapurId) {
        String targetDapur = resolveDapurId(dapurId);
        List<MenuSiklusTersediaResponse> menuTersedia = new ArrayList<>();
        for (var sekolah : simbg3ApiService.findSekolahByDapur(targetDapur)) {
            for (var menu : simbg1ApiService.findMenuDisetujui(sekolah.getSekolahId(), tanggal)) {
                menuTersedia.add(
                        new MenuSiklusTersediaResponse(
                                menu.getMenuSiklusId(),
                                menu.getNamaMenu(),
                                menu.getTanggal(),
                                sekolah.getSekolahId(),
                                sekolah.getNamaSekolah(),
                                menu.getTargetPenerima()));
            }
        }

        if (menuTersedia.isEmpty()) {
            return List.of();
        }
        var menuIds = menuTersedia.stream().map(MenuSiklusTersediaResponse::menuSiklusId).toList();
        Set<String> menuTerpakai =
                pemakaianBahanRepository.findMenuSiklusIdsWithStatusOtherThan(
                        targetDapur, menuIds, StatusPemakaian.DIBATALKAN);
        return menuTersedia.stream()
                .filter(menu -> !menuTerpakai.contains(menu.menuSiklusId()))
                .toList();
    }

    private String resolveDapurId(String dapurId) {
        DapurScope scope = DapurScope.current();
        if (scope.role() == UserRole.ADMIN) {
            if (!StringUtils.hasText(dapurId)) {
                throw new InvalidPemakaianRequestException(
                        "Parameter dapurId wajib diisi untuk ADMIN");
            }
            return dapurId.trim();
        }
        if (scope.role() == UserRole.PETUGAS_SPPG && scope.dapurId() != null) {
            return scope.dapurId();
        }
        throw new ResourceAccessDeniedException();
    }

    @Override
    public PemakaianBahanResponse create(CreatePemakaianBahanRequest request, String dapurId) {
        if (!(SecurityContextHolder.getContext().getAuthentication() instanceof JwtAuthenticationToken authentication)) {
            throw new ResourceAccessDeniedException();
        }
        DapurScope scope = DapurScope.current();
        if (scope.role() != UserRole.ADMIN
                && (scope.role() != UserRole.PETUGAS_SPPG || scope.dapurId() == null)) {
            throw new ResourceAccessDeniedException();
        }

        String menuId = request.getMenuSiklusId().trim();
        KebutuhanBahanMenu menu = simbg1ApiService.findKebutuhanBahan(menuId)
                .orElseThrow(() -> new MenuSiklusNotFoundException(menuId));
        validateMenu(menuId, menu);
        Integer porsi = request.getJumlahPorsi() == null ? menu.getTargetPenerima() : request.getJumlahPorsi();
        if (porsi == null) {
            throw new ServiceUnavailableException("SIMBG1");
        }
        if (porsi <= 0) {
            throw new InvalidPemakaianRequestException("Jumlah porsi harus lebih dari 0");
        }

        String targetDapur = resolveDapurForCreate(scope, dapurId, menu.getSekolahId());
        return draftService.create(targetDapur, menu, porsi, authentication.getToken().getSubject(),
                authentication.getToken().getClaimAsString("nama"));
    }

    private void validateMenu(String menuId, KebutuhanBahanMenu menu) {
        if (!menuId.equals(menu.getMenuSiklusId()) || menu.getTanggal() == null
                || !StringUtils.hasText(menu.getSekolahId()) || !StringUtils.hasText(menu.getStatus())) {
            throw new ServiceUnavailableException("SIMBG1");
        }
        if (menu.getTanggal().isBefore(LocalDate.now(ZoneId.of("Asia/Jakarta")))) {
            throw new InvalidPemakaianRequestException("Tanggal menu sudah lewat");
        }
        if (!StatusSiklusMenu.DISETUJUI.name().equals(menu.getStatus())) {
            throw new PemakaianConflictException("Menu siklus harus berstatus DISETUJUI");
        }
        if (!StringUtils.hasText(menu.getNamaMenu()) || menu.getTargetPorsiResep() == null
                || menu.getTargetPorsiResep() <= 0 || menu.getBahan() == null || menu.getBahan().isEmpty()) {
            throw new ServiceUnavailableException("SIMBG1");
        }
    }

    private String resolveDapurForCreate(DapurScope scope, String dapurId, String sekolahId) {
        if (scope.role() == UserRole.PETUGAS_SPPG || StringUtils.hasText(dapurId)) {
            String targetDapur = scope.role() == UserRole.PETUGAS_SPPG ? scope.dapurId() : dapurId.trim();
            if (melayaniSekolah(targetDapur, sekolahId)) {
                return targetDapur;
            }
        } else {
            var dapurCocok = dapurRepository.findAll().stream().map(Dapur::getId)
                    .filter(id -> melayaniSekolah(id, sekolahId)).limit(2).toList();
            if (dapurCocok.size() == 1) {
                return dapurCocok.getFirst();
            }
            if (dapurCocok.size() > 1) {
                throw new PemakaianConflictException("Sekolah dilayani lebih dari satu dapur. Pilih dapurId");
            }
        }
        throw new PemakaianConflictException("Sekolah pada menu tidak dilayani dapur tersebut");
    }

    private boolean melayaniSekolah(String dapurId, String sekolahId) {
        return simbg3ApiService.findSekolahByDapur(dapurId).stream()
                .anyMatch(sekolah -> sekolahId.equals(sekolah.getSekolahId()));
    }
}
