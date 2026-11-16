package apap.ti._6.simbg_2406495911_be.enums;

public enum Status {
    AKTIF("Aktif"),
    TIDAK_AKTIF("Tidak Aktif");

    private final String displayName;

    Status(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
