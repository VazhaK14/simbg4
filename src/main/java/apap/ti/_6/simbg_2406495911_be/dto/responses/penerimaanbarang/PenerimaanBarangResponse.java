package apap.ti._6.simbg_2406495911_be.dto.responses.penerimaanbarang;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PenerimaanBarangResponse {
    private String id;
    private String pesananId;
    private String namaPemasok;
    private String namaDapur;
    private LocalDateTime tanggalTerima;
    private String nomorDokumen;
    private String catatan;
    private long jumlahJenisDiterima;

    public LocalDateTime getTanggalPenerimaan() {
        return tanggalTerima;
    }
}
