package apap.ti._6.simbg_2406495911_be.dto.responses.penerimaanbarang;

import apap.ti._6.simbg_2406495911_be.dto.responses.bahanbaku.BahanBakuResponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DetailPenerimaanBarangResponse {
    private String id;
    private String detailPesananId;
    private BahanBakuResponse bahanBaku;
    private double jumlahDiterima;
    private double jumlahDitolak;
    private String alasanPenolakan;
    private String kodeBatch;
    private LocalDate tanggalKadaluarsa;
    private String batchId;

    public String getNamaBahan() {
        return bahanBaku == null ? null : bahanBaku.getNama();
    }

    public LocalDate getTanggalKedaluwarsa() {
        return tanggalKadaluarsa;
    }
}
