package apap.ti._6.simbg_2406495911_be.dto.responses.pemasok;

import apap.ti._6.simbg_2406495911_be.enums.Status;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PemasokResponse {
    private String id;
    private String nama;
    private String alamat;
    private String telepon;
    private String email;
    private Status status;
}
