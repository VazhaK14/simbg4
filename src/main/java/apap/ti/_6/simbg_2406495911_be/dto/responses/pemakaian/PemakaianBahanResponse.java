package apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian;

import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;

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
public class PemakaianBahanResponse {
    private String id;
    private String dapurId;
    private String namaDapur;
    private String menuSiklusId;
    private String namaMenu;
    private LocalDate tanggalProduksi;
    private int jumlahPorsi;
    private StatusPemakaian status;
    private String dibuatOleh;
    private String namaPembuat;
    private List<Detail> detail;
}
