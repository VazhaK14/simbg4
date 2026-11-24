package apap.ti._6.simbg_2406495911_be.services.pemakaian;

import apap.ti._6.simbg_2406495911_be.dto.requests.pemakaian.BatalkanPemakaianBahanRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.pemakaian.KonfirmasiPemakaianBahanRequest;
import apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian.PemakaianBahanResponse;

import org.springframework.security.oauth2.jwt.Jwt;

public interface PemakaianBahanLifecycleService {
    PemakaianBahanResponse findDetail(String id);

    PemakaianBahanResponse konfirmasi(
            String id, KonfirmasiPemakaianBahanRequest request, Jwt actor);

    PemakaianBahanResponse batalkan(BatalkanPemakaianBahanRequest request, Jwt actor);
}
