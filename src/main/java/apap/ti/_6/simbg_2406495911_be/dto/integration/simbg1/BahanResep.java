package apap.ti._6.simbg_2406495911_be.dto.integration.simbg1;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BahanResep {

    private String bahanBakuId;
    private BigDecimal jumlahPerPorsiResep;
    private BigDecimal jumlah;
    private String satuan;
}
