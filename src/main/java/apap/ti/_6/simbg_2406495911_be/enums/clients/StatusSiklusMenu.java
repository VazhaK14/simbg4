package apap.ti._6.simbg_2406495911_be.enums.clients;

import com.fasterxml.jackson.annotation.JsonAlias;

public enum StatusSiklusMenu {
    DRAFT,
    REVIEW,
    @JsonAlias("Disetujui")
    DISETUJUI,
    DITOLAK,
    DIBATALKAN
}
