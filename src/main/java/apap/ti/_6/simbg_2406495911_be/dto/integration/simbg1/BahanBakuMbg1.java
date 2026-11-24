package apap.ti._6.simbg_2406495911_be.dto.integration.simbg1;

import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.enums.bahanbaku.Satuan;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.Locale;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BahanBakuMbg1 {
    private String id;
    private String nama;
    private String kategori;
    private Satuan satuan;
    private String status;
    private String updatedAt;

    public Status statusLokal() {
        if (status == null) {
            return null;
        }
        return switch (status.trim().toUpperCase(Locale.ROOT)) {
            case "AKTIF", "TERSEDIA" -> Status.AKTIF;
            case "NONAKTIF", "TIDAK_AKTIF" -> Status.TIDAK_AKTIF;
            default -> null;
        };
    }

    public Instant waktuPerubahan() {
        try {
            return OffsetDateTime.parse(updatedAt).toInstant();
        } catch (DateTimeParseException exception) {
            return LocalDateTime.parse(updatedAt).atZone(ZoneId.of("Asia/Jakarta")).toInstant();
        }
    }
}
