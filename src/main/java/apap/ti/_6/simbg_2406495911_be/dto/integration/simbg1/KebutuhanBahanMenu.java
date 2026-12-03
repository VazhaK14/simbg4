package apap.ti._6.simbg_2406495911_be.dto.integration.simbg1;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class KebutuhanBahanMenu {
    @JsonAlias("id")
    String menuSiklusId;
    String resepId;
    String namaMenu;
    LocalDate tanggal;
    String sekolahId;
    String status;
    Integer targetPenerima;
    Integer targetPorsiResep;
    List<BahanResep> bahan;
}
