package apap.ti._6.simbg_2406495911_be.dto.responses.home;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HomeSummaryResponse {
    private long jumlahPemasokAktif;
    private long jumlahPesananBerjalan;
    private long jumlahPenerimaanHariIni;
    private long jumlahBatchMendekatiKedaluwarsa;
    private long jumlahBatchKedaluwarsa;
    private long jumlahPemakaianDraft;
}
