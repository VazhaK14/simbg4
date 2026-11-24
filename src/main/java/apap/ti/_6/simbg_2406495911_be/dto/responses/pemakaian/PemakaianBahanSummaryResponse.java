package apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian;

import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PemakaianBahanSummaryResponse {
    private String id;
    private String namaDapur;
    private String namaMenu;
    private LocalDate tanggalProduksi;
    private Integer jumlahPorsi;
    private StatusPemakaian status;
    private String namaPembuat;
}
