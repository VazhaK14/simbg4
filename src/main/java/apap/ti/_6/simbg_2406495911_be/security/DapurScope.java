package apap.ti._6.simbg_2406495911_be.security;

import apap.ti._6.simbg_2406495911_be.exceptions.ResourceAccessDeniedException;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

public record DapurScope(UserRole role, String dapurId) {
    public static DapurScope current() {
        if (SecurityContextHolder.getContext().getAuthentication() instanceof
                JwtAuthenticationToken authentication) {
            Jwt jwt = authentication.getToken();
            UserRole role = UserRole.from(jwt);
            String dapurId = role != null && role.isScopedToDapur() ? claimDapurId(jwt) : null;
            return new DapurScope(role, dapurId);
        }
        return new DapurScope(null, null);
    }

    public static String claimDapurId(Jwt jwt) {
        return jwt.getClaims().get("dapurId") instanceof String id && !id.isBlank() ? id : null;
    }

    public boolean allows(String resourceDapurId) {
        return dapurId == null || dapurId.equals(resourceDapurId);
    }

    public void requireAccess(String resourceDapurId) {
        if (!allows(resourceDapurId)) {
            throw new ResourceAccessDeniedException();
        }
    }
}
