package apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian;

import apap.ti._6.simbg_2406495911_be.dto.responses.mutasistok.MutasiStokResponse;
import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
    private Integer jumlahPorsi;
    private StatusPemakaian status;
    private String dibuatOleh;
    private String namaPembuat;
    private List<Detail> detail;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private LocalDateTime createdAt;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private LocalDateTime updatedAt;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String dikonfirmasiOleh;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String namaPengonfirmasi;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private LocalDateTime dikonfirmasiAt;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String alasanPembatalan;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<MutasiStokResponse> mutasiStok;
}
