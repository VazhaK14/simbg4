package apap.ti._6.simbg_2406495911_be.dto.responses.pesananpembelian;

import apap.ti._6.simbg_2406495911_be.dto.responses.dapur.DapurResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.pemasok.PemasokResponse;
import apap.ti._6.simbg_2406495911_be.enums.pesananpembelian.StatusPesanan;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PesananPembelianResponse {
    private String id;
    private PemasokResponse pemasok;
    private DapurResponse dapur;
    private LocalDate tanggalPesan;
    private LocalDate estimasiTiba;
    private long totalPesanan;
    private StatusPesanan status;
    private String catatan;

    public String getNamaDapur() {
        return dapur == null ? null : dapur.getNama();
    }

    public String getNamaPemasok() {
        return pemasok == null ? null : pemasok.getNama();
    }

    public LocalDate getTanggalPesanan() {
        return tanggalPesan;
    }

    public LocalDate getEstimasiTanggalTiba() {
        return estimasiTiba;
    }
}
