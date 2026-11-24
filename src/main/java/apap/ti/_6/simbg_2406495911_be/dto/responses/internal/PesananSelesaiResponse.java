package apap.ti._6.simbg_2406495911_be.dto.responses.internal;

import apap.ti._6.simbg_2406495911_be.dto.responses.pemasok.PemasokResponse;
import apap.ti._6.simbg_2406495911_be.enums.pesananpembelian.StatusPesanan;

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
public class PesananSelesaiResponse {
    private String id;
    private String dapurId;
    private PemasokResponse pemasok;
    private LocalDate tanggalPesanan;
    private StatusPesanan status;
    private List<Detail> detail;
    private long totalNilaiDiterima;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Detail {
        private String id;
        private String bahanBakuId;
        private String namaBahan;
        private double jumlahDiterima;
        private long hargaSatuan;
        private long nilaiDiterima;
    }
}
