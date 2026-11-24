package apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan;

import apap.ti._6.simbg_2406495911_be.dto.responses.bahanbaku.BahanBakuResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.dapur.DapurResponse;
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
public class BatchPersediaanResponse {
    private String id;
    private DapurResponse dapur;
    private BahanBakuResponse bahanBaku;
    private String detailPenerimaanId;
    private String kodeBatch;
    private LocalDateTime tanggalMasuk;
    private LocalDate tanggalKadaluarsa;
    private double stokAwal;
    private double stokTersedia;
    private StatusMasaSimpan statusMasaSimpan;

    public LocalDate getTanggalKedaluwarsa() {
        return tanggalKadaluarsa;
    }
}
