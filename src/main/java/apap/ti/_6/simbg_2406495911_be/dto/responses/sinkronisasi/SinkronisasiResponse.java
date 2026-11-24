package apap.ti._6.simbg_2406495911_be.dto.responses.sinkronisasi;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SinkronisasiResponse {
    private int jumlahDitambahkan;
    private int jumlahDiperbarui;
    private OffsetDateTime waktuSinkron;
}
