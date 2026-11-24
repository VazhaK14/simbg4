package apap.ti._6.simbg_2406495911_be.dto.responses.dapur;

import apap.ti._6.simbg_2406495911_be.enums.Status;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DapurResponse {

    private String id;
    private String nama;
    private String lokasi;
    private Status status;
    private LocalDateTime updatedAt;
}
