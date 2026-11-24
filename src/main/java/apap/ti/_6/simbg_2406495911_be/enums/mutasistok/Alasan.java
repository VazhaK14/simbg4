package apap.ti._6.simbg_2406495911_be.enums.mutasistok;

import com.fasterxml.jackson.annotation.JsonValue;

public enum Alasan {
    PENERIMAAN("Penerimaan"),
    PENYESUAIAN("Penyesuaian"),
    KADALUWARSA("Kedaluwarsa"),
    PEMAKAIAN("Pemakaian");

    private final String displayName;

    Alasan(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @JsonValue
    public String toApiValue() {
        return this == KADALUWARSA ? "KEDALUWARSA" : name();
    }

    public static Alasan fromApiValue(String value) {
        return "KEDALUWARSA".equals(value) ? KADALUWARSA : valueOf(value);
    }
}
