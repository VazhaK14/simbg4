package apap.ti._6.simbg_2406495911_be.dto.responses.pesananpembelian;

import apap.ti._6.simbg_2406495911_be.dto.responses.bahanbaku.BahanBakuResponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DetailPesananPembelianResponse {
    private String id;
    private BahanBakuResponse bahanBaku;

    private double jumlahDipesan;
    private double hargaSatuan;
    private double subtotal;
    private double jumlahDiterima;
    private double sisaJumlah;
}
