package apap.ti._6.simbg_2406495911_be.security;

import org.springframework.security.oauth2.jwt.Jwt;

public enum UserRole {
    ADMIN(false),
    KOORDINATOR_BGN(false),
    KEPALA_SPPG(true),
    PETUGAS_SPPG(true),
    AHLI_GIZI(true),
    OPERATOR_SEKOLAH(false);

    private final boolean scopedToDapur;

    UserRole(boolean scopedToDapur) {
        this.scopedToDapur = scopedToDapur;
    }

    public boolean isScopedToDapur() {
        return scopedToDapur;
    }

    public static UserRole from(Jwt jwt) {
        if (jwt.getClaims().get("role") instanceof String claim) {
            try {
                return valueOf(claim);
            } catch (IllegalArgumentException exception) {
                return null;
            }
        }
        return null;
    }
}
