package apap.ti._6.simbg_2406495911_be.dto.requests.pemakaian;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KonfirmasiPemakaianBahanRequest {
    private List<@NotNull @Valid Detail> detail;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Detail {
        @NotBlank(message = "ID detail wajib diisi")
        private String id;

        @NotNull(message = "Jumlah dipakai wajib diisi")
        @Positive(message = "Jumlah dipakai harus lebih dari 0")
        private BigDecimal jumlahDipakai;
    }
}
