package apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan;

import apap.ti._6.simbg_2406495911_be.dto.responses.mutasistok.MutasiStokResponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersediaanDetailResponse {
    private PersediaanSummaryResponse persediaan;
    private List<BatchPersediaanResponse> batch;
    private List<MutasiStokResponse> historiMutasi;
}
