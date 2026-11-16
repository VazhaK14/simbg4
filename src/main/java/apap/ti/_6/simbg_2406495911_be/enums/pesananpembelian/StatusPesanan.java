package apap.ti._6.simbg_2406495911_be.enums.pesananpembelian;

public enum StatusPesanan {
    DIPESAN("Dipesan"),
    SEBAGIAN_DITERIMA("Sebagian Diterima"),
    SELESAI("Selesai"),
    DITUTUP("Ditutup"),
    DIBATALKAN("Dibatalkan");

    private final String displayName;

    StatusPesanan(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
