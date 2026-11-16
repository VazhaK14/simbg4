package apap.ti._6.simbg_2406495911_be.dto.responses.pesananpembelian;

import apap.ti._6.simbg_2406495911_be.dto.responses.penerimaanbarang.PenerimaanBarangResponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PesananDetailResponse {
    private PesananPembelianResponse pesanan;
    private List<DetailPesananPembelianResponse> detailPesanan;
    private List<PenerimaanBarangResponse> penerimaan;
}
