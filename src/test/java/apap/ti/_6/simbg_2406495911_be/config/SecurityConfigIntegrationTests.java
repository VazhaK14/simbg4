package apap.ti._6.simbg_2406495911_be.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import apap.ti._6.simbg_2406495911_be.support.SimbgIntegrationTestSupport;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;

import java.time.Instant;
import java.util.List;

@Tag("integration")
class SecurityConfigIntegrationTests extends SimbgIntegrationTestSupport {
    @Test
    void rejectsMissingExpiredAndUntrustedJwt() throws Exception {
        mockMvc.perform(get("/api/dapur").contextPath("/api"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Unauthorized. silakan login terlebih dahulu"))
                .andExpect(jsonPath("$.timestamp").isString())
                .andExpect(jsonPath("$.data").isEmpty());

        Instant now = Instant.now();
        for (String header : List.of(
                "Bearer invalid",
                authorization("ADMIN", null, jwtIssuer, jwtSecret, now.minusSeconds(10)),
                authorization("ADMIN", null, "http://localhost:8081", jwtSecret, now.plusSeconds(60)),
                authorization("ADMIN", null, jwtIssuer, jwtSecret + "-wrong", now.plusSeconds(60)))) {
            mockMvc.perform(get("/dapur").header(HttpHeaders.AUTHORIZATION, header))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.status").value(401));
        }
        mockMvc.perform(options("/dapur")
                        .header(HttpHeaders.ORIGIN, "http://localhost:5173")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "Authorization"))
                .andExpect(status().isOk());
        mockMvc.perform(options("/dapur")
                        .header(HttpHeaders.ORIGIN, "http://invalid.example")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.timestamp").isString())
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    void globalAndMethodSecurityEnforceTheirOwnAccessRules() throws Exception {
        String petugas = authorization("PETUGAS_SPPG", dapur.getId());
        mockMvc.perform(get("/dapur").header(HttpHeaders.AUTHORIZATION, petugas))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(dapur.getId()));

        for (String header : List.of(
                authorization("OPERATOR_SEKOLAH", null),
                authorization("PETUGAS_SPPG", null),
                authorization("UNRECOGNIZED", null))) {
            mockMvc.perform(get("/dapur").header(HttpHeaders.AUTHORIZATION, header))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.status").value(403));
        }
        mockMvc.perform(get("/test-admin").header(HttpHeaders.AUTHORIZATION, petugas))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Anda tidak memiliki akses ke resource ini."))
                .andExpect(jsonPath("$.timestamp").isString())
                .andExpect(jsonPath("$.data").isEmpty());
        mockMvc.perform(get("/test-admin").header(HttpHeaders.AUTHORIZATION, adminAuthorization))
                .andExpect(status().isOk());
    }

    @Test
    void globalReaderRolesCannotPerformWrites() throws Exception {
        String coordinator = authorization("KOORDINATOR_BGN", null);
        String ahliGizi = authorization("AHLI_GIZI", dapur.getId());
        mockMvc.perform(get("/pesanan").header(HttpHeaders.AUTHORIZATION, coordinator))
                .andExpect(status().isOk());
        for (String reader : List.of(coordinator, ahliGizi)) {
            mockMvc.perform(post("/pemasok/create").header(HttpHeaders.AUTHORIZATION, reader))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.status").value(403))
                    .andExpect(jsonPath("$.message").value("Anda tidak memiliki akses ke resource ini."));
        }
        mockMvc.perform(get("/persediaan").header(HttpHeaders.AUTHORIZATION, ahliGizi))
                .andExpect(status().isOk());
        mockMvc.perform(get("/pesanan").header(HttpHeaders.AUTHORIZATION, ahliGizi))
                .andExpect(status().isForbidden());
    }
}
