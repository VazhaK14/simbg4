package apap.ti._6.simbg_2406495911_be.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

class UserRoleUnitTests {

    @Test
    void acceptsKnownRoleAndRejectsUnknownOrNonStringClaims() {
        assertEquals(UserRole.KEPALA_SPPG, UserRole.from(token("KEPALA_SPPG")));
        assertNull(UserRole.from(token("UNKNOWN")));
        assertNull(UserRole.from(token(7)));
        assertTrue(UserRole.KEPALA_SPPG.isScopedToDapur());
        assertFalse(UserRole.ADMIN.isScopedToDapur());
    }

    private Jwt token(Object role) {
        return Jwt.withTokenValue("token").header("alg", "HS256").claim("role", role).build();
    }
}
