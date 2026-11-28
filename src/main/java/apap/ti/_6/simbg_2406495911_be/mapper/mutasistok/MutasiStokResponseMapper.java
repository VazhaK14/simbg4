package apap.ti._6.simbg_2406495911_be.mapper.mutasistok;

import apap.ti._6.simbg_2406495911_be.dto.responses.mutasistok.MutasiStokResponse;
import apap.ti._6.simbg_2406495911_be.models.MutasiStok;

import java.util.List;

public interface MutasiStokResponseMapper {
    List<MutasiStokResponse> toResponses(List<MutasiStok> mutations);
}
