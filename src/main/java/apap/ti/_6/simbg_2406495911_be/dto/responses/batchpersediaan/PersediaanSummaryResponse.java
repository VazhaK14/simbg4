package apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan;

import apap.ti._6.simbg_2406495911_be.enums.bahanbaku.Satuan;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersediaanSummaryResponse {
    private String id;
    private String dapurId;
    private String namaDapur;
    private String bahanBakuId;
    private String namaBahan;
    private String kategori;
    private Satuan satuan;
    private double totalStokTersedia;
    private double stokMinimum;
    private String kondisiStok;
}
