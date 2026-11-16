package apap.ti._6.simbg_2406495911_be.enums.mutasistok;

public enum Jenis {
    MASUK("Masuk"),
    KELUAR("Keluar");

    private final String displayName;

    Jenis(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
