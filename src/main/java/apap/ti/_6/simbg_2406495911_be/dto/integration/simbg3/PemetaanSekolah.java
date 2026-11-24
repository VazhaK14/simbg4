package apap.ti._6.simbg_2406495911_be.dto.integration.simbg3;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PemetaanSekolah {
    String sekolahId;
    String namaSekolah;
}
