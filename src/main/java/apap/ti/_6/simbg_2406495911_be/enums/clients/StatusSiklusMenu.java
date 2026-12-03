package apap.ti._6.simbg_2406495911_be.enums.clients;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Locale;

public enum StatusSiklusMenu {
    DRAFT,
    REVIEW,
    DISETUJUI,
    DITOLAK,
    DIBATALKAN,
    KEDALUWARSA;

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static StatusSiklusMenu fromJson(String status) {
        return valueOf(status.toUpperCase(Locale.ROOT));
    }
}
