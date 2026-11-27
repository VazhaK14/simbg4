package apap.ti._6.simbg_2406495911_be.dto.responses.mutasistok;

import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Alasan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Jenis;

import com.fasterxml.jackson.annotation.JsonInclude;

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
public class MutasiStokResponse {

    private String id;
    private String batchId;
    private String dapurId;
    private String namaDapur;
    private String bahanBakuId;
    private String namaBahan;
    private LocalDateTime tanggalMutasi;
    private Jenis jenis;
    private double jumlah;
    private Alasan alasan;
    private double stokSebelum;
    private double stokSesudah;
    private String referensiId;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String pemakaianId;

    private String keterangan;
    private String dilakukanOleh;
    private String namaPelaku;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String kodeBatch;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private LocalDate tanggalKedaluwarsa;
}
