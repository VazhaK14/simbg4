package apap.ti._6.simbg_2406495911_be.dto.responses.pemasok;

import apap.ti._6.simbg_2406495911_be.dto.responses.pesananpembelian.PesananPembelianResponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PemasokDetailResponse {
    private PemasokResponse pemasok;
    private List<PesananPembelianResponse> historiPesanan;
}
