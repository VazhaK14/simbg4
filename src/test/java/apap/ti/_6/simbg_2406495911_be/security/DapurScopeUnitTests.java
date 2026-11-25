package apap.ti._6.simbg_2406495911_be.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import apap.ti._6.simbg_2406495911_be.exceptions.ResourceAccessDeniedException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

class DapurScopeUnitTests {

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void scopedRoleOnlyAllowsItsOwnKitchen() {
        Jwt token = Jwt.withTokenValue("token").header("alg", "HS256").claim("role", "PETUGAS_SPPG")
                .claim("dapurId", "DPR0001").build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(token));

        DapurScope scope = DapurScope.current();

        assertEquals(UserRole.PETUGAS_SPPG, scope.role());
        assertEquals("DPR0001", scope.dapurId());
        assertTrue(scope.allows("DPR0001"));
        assertThrows(ResourceAccessDeniedException.class, () -> scope.requireAccess("DPR0002"));
    }

    @Test
    void globalRoleIgnoresKitchenClaim() {
        Jwt token = Jwt.withTokenValue("token").header("alg", "HS256").claim("role", "ADMIN")
                .claim("dapurId", "DPR0001").build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(token));

        assertNull(DapurScope.current().dapurId());
        assertTrue(DapurScope.current().allows("DPR0002"));
    }
}
