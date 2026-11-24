package apap.ti._6.simbg_2406495911_be.dto.responses.internal;

import apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan.PersediaanSummaryResponse;
import apap.ti._6.simbg_2406495911_be.enums.bahanbaku.Satuan;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StokLayakResponse {
    private String bahanBakuId;
    private String namaBahan;
    private Satuan satuan;
    private double stokLayak;
    private double stokMinimum;
    private String kondisiStok;

    public static StokLayakResponse from(PersediaanSummaryResponse stok) {
        return StokLayakResponse.builder()
                .bahanBakuId(stok.getBahanBakuId())
                .namaBahan(stok.getNamaBahan())
                .satuan(stok.getSatuan())
                .stokLayak(stok.getTotalStokTersedia())
                .stokMinimum(stok.getStokMinimum())
                .kondisiStok(stok.getKondisiStok())
                .build();
    }
}
