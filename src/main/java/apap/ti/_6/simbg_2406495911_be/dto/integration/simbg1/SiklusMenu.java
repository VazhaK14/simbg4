package apap.ti._6.simbg_2406495911_be.dto.integration.simbg1;

import apap.ti._6.simbg_2406495911_be.enums.clients.StatusSiklusMenu;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SiklusMenu {
    @JsonAlias("id")
    String menuSiklusId;
    String namaMenu;
    LocalDate tanggal;
    String sekolahId;
    Integer targetPenerima;
    StatusSiklusMenu status;
}
