package apap.ti._6.simbg_2406495911_be.dto.responses.bahanbaku;

import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.enums.bahanbaku.Satuan;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BahanBakuResponse {

    private String id;
    private String nama;
    private String kategori;
    private Satuan satuan;
    private double stokMinimum;
    private Status status;
}
