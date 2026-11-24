package apap.ti._6.simbg_2406495911_be.dto.requests.pesananpembelian;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Builder.Default;
import lombok.Data;
import lombok.NoArgsConstructor;

import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.util.StdConverter;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateDetailPesananRequest {
    @NotBlank(message = "Bahan Baku can't be blank")
    private String bahanBakuId;

    @Positive(message = "Jumlah dipesan harus lebih dari 0")
    @JsonDeserialize(converter = BilanganBulat.class)
    @Default
    private long jumlahDipesan = 0;

    @Positive(message = "Harga satuan harus lebih dari 0")
    @JsonDeserialize(converter = BilanganBulat.class)
    @Default
    private long hargaSatuan = 0;

    public static class BilanganBulat extends StdConverter<BigDecimal, Long> {
        @Override
        public Long convert(BigDecimal value) {
            return value.longValueExact();
        }
    }
}
