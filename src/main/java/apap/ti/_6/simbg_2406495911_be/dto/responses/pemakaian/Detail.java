package apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian;

import apap.ti._6.simbg_2406495911_be.enums.bahanbaku.Satuan;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Detail {
    private String id;
    private String bahanBakuId;
    private String namaBahan;
    private BigDecimal jumlahKebutuhan;
    private double jumlahDipakai;
    private Satuan satuan;
    private BigDecimal stokLayak;
    private BigDecimal kekurangan;
}
