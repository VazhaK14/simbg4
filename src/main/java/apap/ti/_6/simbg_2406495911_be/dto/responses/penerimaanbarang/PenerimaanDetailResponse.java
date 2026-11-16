package apap.ti._6.simbg_2406495911_be.dto.responses.penerimaanbarang;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PenerimaanDetailResponse {
    private PenerimaanBarangResponse penerimaan;
    private List<DetailPenerimaanBarangResponse> detailPenerimaan;
}
