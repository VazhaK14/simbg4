package apap.ti._6.simbg_2406495911_be.services.pemakaian;

import apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian.PemakaianBahanResponse;
import apap.ti._6.simbg_2406495911_be.models.DetailPemakaianBahan;
import apap.ti._6.simbg_2406495911_be.models.MutasiStok;
import apap.ti._6.simbg_2406495911_be.models.PemakaianBahan;

import java.util.List;

public interface PemakaianBahanResponseMapper {
    PemakaianBahanResponse toResponse(PemakaianBahan pemakaian, List<DetailPemakaianBahan> details);

    PemakaianBahanResponse toDetailResponse(
            PemakaianBahan pemakaian, List<DetailPemakaianBahan> details, List<MutasiStok> mutasi);
}
