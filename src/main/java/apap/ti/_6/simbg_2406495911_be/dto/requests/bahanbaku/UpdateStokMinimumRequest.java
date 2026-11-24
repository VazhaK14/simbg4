package apap.ti._6.simbg_2406495911_be.dto.requests.bahanbaku;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
public class UpdateStokMinimumRequest {
    @NotNull(message = "stokMinimum wajib diisi")
    @PositiveOrZero(message = "stokMinimum tidak boleh negatif")
    private BigDecimal stokMinimum;
}
