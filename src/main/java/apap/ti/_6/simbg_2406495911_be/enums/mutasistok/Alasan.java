package apap.ti._6.simbg_2406495911_be.enums.mutasistok;

public enum Alasan {
    PENERIMAAN("Penerimaan"),
    PENYESUAIAN("Penyesuaian"),
    KADALUWARSA("Kadaluwarsa");

    private final String displayName;

    Alasan(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
