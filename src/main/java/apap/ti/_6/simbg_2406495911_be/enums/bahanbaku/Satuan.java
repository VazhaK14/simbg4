package apap.ti._6.simbg_2406495911_be.enums.bahanbaku;

public enum Satuan {
    KG("kg"),
    LITER("liter"),
    PCS("pcs"),
    PACK("pack"),
    GRAM("gram"),
    MILILITER("mililiter"),
    BUTIR("butir"),
    BUNGKUS("bungkus");

    private final String displayName;

    Satuan(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
