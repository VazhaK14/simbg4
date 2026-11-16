package apap.ti._6.simbg_2406495911_be.dto.requests.batchpersediaan;

import jakarta.validation.constraints.Positive;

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
    private double jumlahKeluar;

    private String keterangan;
}
