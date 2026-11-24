package apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan;

import apap.ti._6.simbg_2406495911_be.enums.batchpersediaan.StatusMasaSimpan;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MasaSimpanResponse {
    private String batchId;
    private String namaDapur;
    private String namaBahan;
    private String kodeBatch;
    private LocalDateTime tanggalMasuk;
    private LocalDate tanggalKadaluarsa;
    private long sisaHari;
    private double stokTersedia;
    private StatusMasaSimpan statusMasaSimpan;

    public LocalDate getTanggalKedaluwarsa() {
        return tanggalKadaluarsa;
    }
}
