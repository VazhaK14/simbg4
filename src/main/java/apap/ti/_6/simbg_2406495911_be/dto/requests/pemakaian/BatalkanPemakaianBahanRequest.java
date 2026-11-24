package apap.ti._6.simbg_2406495911_be.dto.requests.pemakaian;

import jakarta.validation.constraints.NotBlank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatalkanPemakaianBahanRequest {
    @NotBlank(message = "ID pemakaian wajib diisi")
    private String id;

    @NotBlank(message = "Alasan pembatalan wajib diisi")
    private String alasan;
}
