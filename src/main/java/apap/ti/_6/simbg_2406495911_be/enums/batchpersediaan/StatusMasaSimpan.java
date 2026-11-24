package apap.ti._6.simbg_2406495911_be.enums.batchpersediaan;

import com.fasterxml.jackson.annotation.JsonValue;

public enum StatusMasaSimpan {
    AMAN("Aman"),
    MENDEKATI_KADALUWARSA("Mendekati Kadaluwarsa"),
    KADALUWARSA("Kadaluwarsa"),
    HABIS("Habis");

    private final String displayName;

    StatusMasaSimpan(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @JsonValue
    public String toApiValue() {
        return switch (this) {
            case KADALUWARSA -> "KEDALUWARSA";
            case MENDEKATI_KADALUWARSA -> "MENDEKATI_KEDALUWARSA";
            default -> name();
        };
    }
}
