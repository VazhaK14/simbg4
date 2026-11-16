package apap.ti._6.simbg_2406495911_be.dto.requests.pesananpembelian;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Builder.Default;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateDetailPesananRequest {
    @NotBlank(message = "Bahan Baku can't be blank")
    private String bahanBakuId;

    @Positive(message = "Jumlah dipesan harus lebih dari 0")
    @Default
    private double jumlahDipesan = 0;

    @Positive(message = "Harga satuan harus lebih dari 0")
    @Default
    private double hargaSatuan = 0;
}
