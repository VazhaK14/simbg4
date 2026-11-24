package apap.ti._6.simbg_2406495911_be.dto.requests.batchpersediaan;

import com.fasterxml.jackson.annotation.JsonAlias;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KeluarkanPersediaanRequest {
    @Positive(message = "Jumlah keluar harus lebih dari 0")
    @JsonAlias("jumlah")
    private double jumlahKeluar;

    @Size(max = 255, message = "Keterangan maksimal 255 karakter")
    private String keterangan;
}
