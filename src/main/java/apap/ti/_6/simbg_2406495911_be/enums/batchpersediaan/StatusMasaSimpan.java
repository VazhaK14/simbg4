package apap.ti._6.simbg_2406495911_be.enums.batchpersediaan;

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
}
