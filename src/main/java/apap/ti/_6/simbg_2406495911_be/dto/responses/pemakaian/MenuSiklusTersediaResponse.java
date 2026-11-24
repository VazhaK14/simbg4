package apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuSiklusTersediaResponse {
    private String menuSiklusId;
    private String namaMenu;
    private LocalDate tanggal;
    private String sekolahId;
    private String namaSekolah;
    private Integer targetPenerima;
}
