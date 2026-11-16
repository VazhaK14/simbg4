package apap.ti._6.simbg_2406495911_be.dto.requests.pemasok;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePemasokRequest {
    @NotBlank(message = "Pemasok name can't be blank")
    private String nama;

    @NotBlank(message = "Telp number can't be blank")
    private String telepon;

    @NotBlank(message = "Pemasok address can't be blank")
    private String alamat;

    @Email private String email;
}
