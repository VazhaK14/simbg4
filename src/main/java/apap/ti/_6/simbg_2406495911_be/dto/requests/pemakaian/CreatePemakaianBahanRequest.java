package apap.ti._6.simbg_2406495911_be.dto.requests.pemakaian;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePemakaianBahanRequest {

    @NotBlank(message = "Menu siklus wajib diisi")
    private String menuSiklusId;

    private String dapurId;

    @Positive(message = "Jumlah porsi harus lebih dari 0")
    private Integer jumlahPorsi;
}
