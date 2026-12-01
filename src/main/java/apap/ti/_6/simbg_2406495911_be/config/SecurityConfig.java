package apap.ti._6.simbg_2406495911_be.config;

import apap.ti._6.simbg_2406495911_be.controllers.BahanBakuController;
import apap.ti._6.simbg_2406495911_be.controllers.BatchPersediaanController;
import apap.ti._6.simbg_2406495911_be.controllers.MutasiStokController;
import apap.ti._6.simbg_2406495911_be.controllers.PemakaianBahanController;
import apap.ti._6.simbg_2406495911_be.controllers.PemasokController;
import apap.ti._6.simbg_2406495911_be.controllers.PenerimaanBarangController;
import apap.ti._6.simbg_2406495911_be.controllers.PesananPembelianController;
import apap.ti._6.simbg_2406495911_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406495911_be.exceptions.ResourceAccessDeniedException;
import apap.ti._6.simbg_2406495911_be.security.DapurScope;
import apap.ti._6.simbg_2406495911_be.security.UserRole;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtIssuerValidator;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.expression.WebExpressionAuthorizationManager;

import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Enumeration;
import java.util.List;

import javax.crypto.spec.SecretKeySpec;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
        private static final String UNAUTHORIZED = "Unauthorized. silakan login terlebih dahulu";
        private static final String[] READ_ROLES = {
                        "ADMIN", "KOORDINATOR_BGN",
                        "KEPALA_SPPG", "PETUGAS_SPPG"
        };
        private static final String[] STOCK_READ_ROLES = {
                        "ADMIN", "KOORDINATOR_BGN", "KEPALA_SPPG", "PETUGAS_SPPG", "AHLI_GIZI"
        };
        private static final String[] STOCK_READ_PATHS = {
                        "/persediaan", "/persediaan/**", "/pemakaian", "/pemakaian/**"
        };

        @Bean
        JwtDecoder jwtDecoder(
                        @Value("${app.jwt.secret}") String jwtSecret,
                        @Value("${app.jwt.issuer}") String issuer) {
                byte[] secret = jwtSecret.getBytes(StandardCharsets.UTF_8);
                if (jwtSecret.isBlank() || secret.length < 32) {
                        throw new IllegalArgumentException("JWT_SECRET harus berisi minimal 32 byte");
                }
                NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(new SecretKeySpec(secret, "HmacSHA256"))
                                .macAlgorithm(MacAlgorithm.HS256)
                                .build();
                decoder.setJwtValidator(
                                new DelegatingOAuth2TokenValidator<>(
                                                new JwtIssuerValidator(issuer),
                                                new JwtTimestampValidator(Duration.ZERO),
                                                jwt -> {
                                                        if (jwt.getExpiresAt() != null
                                                                        && jwt.getSubject() != null
                                                                        && !jwt.getSubject().isBlank()
                                                                        && jwt.getClaims().get(
                                                                                        "nama") instanceof String nama
                                                                        && !nama.isBlank()) {
                                                                return OAuth2TokenValidatorResult.success();
                                                        }
                                                        return OAuth2TokenValidatorResult.failure(
                                                                        new OAuth2Error(
                                                                                        "invalid_token",
                                                                                        "Klaim identitas atau masa berlaku JWT tidak valid",
                                                                                        null));
                                                }));
                return decoder;
        }

        @Bean
        @Order(1)
        SecurityFilterChain internalSecurityFilterChain(
                        HttpSecurity http, ObjectMapper mapper, @Value("${app.internal-api-key}") String apiKey)
                        throws Exception {
                byte[] expectedKey = apiKey.getBytes(StandardCharsets.UTF_8);
                return http.securityMatcher("/internal", "/internal/**")
                                .csrf(AbstractHttpConfigurer::disable)
                                .sessionManagement(
                                                session -> session
                                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                                .requestCache(AbstractHttpConfigurer::disable)
                                .authorizeHttpRequests(
                                                requests -> requests.anyRequest()
                                                                .access(
                                                                                (authentication, context) -> {
                                                                                        Enumeration<String> headers = context
                                                                                                        .getRequest()
                                                                                                        .getHeaders("X-API-KEY");
                                                                                        String providedKey = headers
                                                                                                        .hasMoreElements()
                                                                                                                        ? headers.nextElement()
                                                                                                                        : null;
                                                                                        boolean valid = !apiKey
                                                                                                        .isBlank()
                                                                                                        && providedKey != null
                                                                                                        && !headers.hasMoreElements()
                                                                                                        && MessageDigest.isEqual(
                                                                                                                        expectedKey,
                                                                                                                        providedKey.getBytes(
                                                                                                                                        StandardCharsets.UTF_8));
                                                                                        return new AuthorizationDecision(
                                                                                                        valid);
                                                                                }))
                                .exceptionHandling(
                                                exceptions -> exceptions
                                                                .authenticationEntryPoint(
                                                                                (request, response,
                                                                                                exception) -> writeError(
                                                                                                                response,
                                                                                                                mapper,
                                                                                                                HttpStatus.UNAUTHORIZED,
                                                                                                                "Unauthorized"))
                                                                .accessDeniedHandler(
                                                                                (request, response,
                                                                                                exception) -> writeError(
                                                                                                                response,
                                                                                                                mapper,
                                                                                                                HttpStatus.UNAUTHORIZED,
                                                                                                                "Unauthorized")))
                                .build();
        }

        @Bean
        @Order(2)
        SecurityFilterChain securityFilterChain(
                        HttpSecurity http, ObjectMapper mapper, WebConfig webConfig) throws Exception {
                AuthenticationEntryPoint unauthorized = (request, response, exception) -> writeError(response, mapper,
                                HttpStatus.UNAUTHORIZED, UNAUTHORIZED);
                WebExpressionAuthorizationManager pemasokWriteAccess = new WebExpressionAuthorizationManager(
                                PemasokController.WRITE_ACCESS);
                WebExpressionAuthorizationManager pesananWriteAccess = new WebExpressionAuthorizationManager(
                                PesananPembelianController.WRITE_ACCESS);
                WebExpressionAuthorizationManager penerimaanWriteAccess = new WebExpressionAuthorizationManager(
                                PenerimaanBarangController.WRITE_ACCESS);
                WebExpressionAuthorizationManager mutasiWriteAccess = new WebExpressionAuthorizationManager(
                                MutasiStokController.WRITE_ACCESS);
                WebExpressionAuthorizationManager expiredWriteAccess = new WebExpressionAuthorizationManager(
                                BatchPersediaanController.WRITE_ACCESS);
                WebExpressionAuthorizationManager pencatatanPemakaianAccess = new WebExpressionAuthorizationManager(
                                PemakaianBahanController.PENCATATAN_ACCESS);
                WebExpressionAuthorizationManager stokMinimumAccess = new WebExpressionAuthorizationManager(
                                BahanBakuController.STOK_MINIMUM_ACCESS);
                return http.addFilter(webConfig.corsFilter(mapper))
                                .csrf(AbstractHttpConfigurer::disable)
                                .sessionManagement(
                                                session -> session
                                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                                .requestCache(AbstractHttpConfigurer::disable)
                                .authorizeHttpRequests(
                                                requests -> requests.dispatcherTypeMatchers(DispatcherType.ERROR)
                                                                .permitAll()
                                                                // Tolak role yang tidak berwenang sebelum Spring MVC
                                                                // memvalidasi payload.
                                                                .requestMatchers(HttpMethod.POST, "/pemasok/create")
                                                                .access(pemasokWriteAccess)
                                                                .requestMatchers(HttpMethod.PUT, "/pemasok/{id}/update")
                                                                .access(pemasokWriteAccess)
                                                                .requestMatchers(HttpMethod.POST, "/pesanan/create")
                                                                .access(pesananWriteAccess)
                                                                .requestMatchers(HttpMethod.PUT, "/pesanan/{id}/update")
                                                                .access(pesananWriteAccess)
                                                                .requestMatchers(HttpMethod.POST, "/penerimaan/create")
                                                                .access(penerimaanWriteAccess)
                                                                .requestMatchers(HttpMethod.POST, "/mutasi/adjustment")
                                                                .access(mutasiWriteAccess)
                                                                .requestMatchers(
                                                                                HttpMethod.PUT,
                                                                                "/persediaan/batch/{id}/expired")
                                                                .access(expiredWriteAccess)
                                                                .requestMatchers(HttpMethod.GET,
                                                                                "/pemakaian/menu-tersedia")
                                                                .access(pencatatanPemakaianAccess)
                                                                .requestMatchers(
                                                                                HttpMethod.HEAD,
                                                                                "/pemakaian/menu-tersedia")
                                                                .access(pencatatanPemakaianAccess)
                                                                .requestMatchers(HttpMethod.POST, "/pemakaian/create")
                                                                .access(pencatatanPemakaianAccess)
                                                                .requestMatchers(
                                                                                HttpMethod.POST, "/dapur/sinkron",
                                                                                "/bahan/sinkron")
                                                                .hasRole("ADMIN")
                                                                .requestMatchers(HttpMethod.PUT,
                                                                                "/bahan/{id}/stok-minimum")
                                                                .access(stokMinimumAccess)
                                                                .requestMatchers(
                                                                                HttpMethod.PUT,
                                                                                "/pemakaian/{id}/konfirmasi",
                                                                                "/pemakaian/batalkan")
                                                                .access(pencatatanPemakaianAccess)
                                                                .requestMatchers(HttpMethod.GET, STOCK_READ_PATHS)
                                                                .hasAnyRole(STOCK_READ_ROLES)
                                                                .requestMatchers(HttpMethod.HEAD, STOCK_READ_PATHS)
                                                                .hasAnyRole(STOCK_READ_ROLES)
                                                                .requestMatchers(
                                                                                HttpMethod.GET,
                                                                                "/actuator/health",
                                                                                "/actuator/health/**")
                                                                .permitAll()
                                                                .requestMatchers(
                                                                                HttpMethod.HEAD,
                                                                                "/actuator/health",
                                                                                "/actuator/health/**")
                                                                .permitAll()
                                                                .requestMatchers(
                                                                                HttpMethod.GET,
                                                                                "/actuator/prometheus",
                                                                                "/actuator/prometheus/**")
                                                                .permitAll()
                                                                .requestMatchers(
                                                                                HttpMethod.HEAD,
                                                                                "/actuator/prometheus",
                                                                                "/actuator/prometheus/**")
                                                                .permitAll()
                                                                .requestMatchers(HttpMethod.GET, "/**")
                                                                .hasAnyRole(READ_ROLES)
                                                                .requestMatchers(HttpMethod.HEAD, "/**")
                                                                .hasAnyRole(READ_ROLES)
                                                                .anyRequest()
                                                                .hasAnyRole("ADMIN", "KEPALA_SPPG", "PETUGAS_SPPG"))
                                .exceptionHandling(
                                                exceptions -> exceptions
                                                                .authenticationEntryPoint(unauthorized)
                                                                .accessDeniedHandler(
                                                                                (request, response,
                                                                                                exception) -> writeError(
                                                                                                                response,
                                                                                                                mapper,
                                                                                                                HttpStatus.FORBIDDEN,
                                                                                                                ResourceAccessDeniedException.MESSAGE)))
                                .oauth2ResourceServer(
                                                resource -> resource.authenticationEntryPoint(unauthorized)
                                                                .jwt(
                                                                                config -> config.jwtAuthenticationConverter(
                                                                                                this::toAuthentication)))
                                .build();
        }

        private JwtAuthenticationToken toAuthentication(Jwt jwt) {
                UserRole role = UserRole.from(jwt);
                if (role == null || (role.isScopedToDapur() && DapurScope.claimDapurId(jwt) == null)) {
                        return new JwtAuthenticationToken(jwt, List.of());
                }
                return new JwtAuthenticationToken(
                                jwt, List.of(new SimpleGrantedAuthority("ROLE_" + role.name())));
        }

        private static void writeError(
                        HttpServletResponse response, ObjectMapper mapper, HttpStatus status, String message)
                        throws IOException {
                response.setStatus(status.value());
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                response.setCharacterEncoding(StandardCharsets.UTF_8.name());
                mapper.writeValue(response.getOutputStream(), BaseResponse.error(status.value(), message));
        }
}
