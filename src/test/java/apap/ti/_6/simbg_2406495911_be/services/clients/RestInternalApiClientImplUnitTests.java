package apap.ti._6.simbg_2406495911_be.services.clients;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import apap.ti._6.simbg_2406495911_be.dto.integration.simbg1.SiklusMenu;
import apap.ti._6.simbg_2406495911_be.dto.integration.simbg3.DapurMbg3;
import apap.ti._6.simbg_2406495911_be.enums.clients.StatusSiklusMenu;
import apap.ti._6.simbg_2406495911_be.exceptions.ServiceUnavailableException;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Optional;

class RestInternalApiClientImplUnitTests {

    @Test
    void sendsApiKeyAndDecodesTheResponseEnvelope() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://simbg3.test");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo(
                        "http://simbg3.test/api/internal/dapur"))
                .andExpect(org.springframework.test.web.client.match.MockRestRequestMatchers.header("X-API-KEY", "key-uji"))
                .andRespond(org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess(
                        """
                        {"status":200,"data":[{"id":"DPR0001","namaDapur":"Dapur Uji","alamat":"Depok"}]}
                        """, MediaType.APPLICATION_JSON));
        RestInternalApiClient client = new RestInternalApiClientImpl("SIMBG3", "key-uji", builder.build());

        List<DapurMbg3> response = client.get(uri -> uri.path("/api/internal/dapur").build(), DapurMbg3.class);

        assertEquals(List.of(new DapurMbg3("DPR0001", "Dapur Uji", "Depok")), response);
        server.verify();
    }

    @Test
    void decodesAllMenuStatusesRegardlessOfLetterCase() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://simbg1.test");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo(
                        "http://simbg1.test/api/internal/menu-siklus"))
                .andRespond(org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess(
                        """
                        {"status":200,"data":[{"status":"draft"},{"status":"Review"},
                        {"status":"Disetujui"},{"status":"ditolak"},{"status":"DIBATALKAN"},
                        {"status":"Kedaluwarsa"}]}
                        """, MediaType.APPLICATION_JSON));
        RestInternalApiClient client = new RestInternalApiClientImpl("SIMBG1", "key-uji", builder.build());

        List<SiklusMenu> response =
                client.get(uri -> uri.path("/api/internal/menu-siklus").build(), SiklusMenu.class);

        assertEquals(List.of(StatusSiklusMenu.DRAFT, StatusSiklusMenu.REVIEW, StatusSiklusMenu.DISETUJUI,
                        StatusSiklusMenu.DITOLAK, StatusSiklusMenu.DIBATALKAN, StatusSiklusMenu.KEDALUWARSA),
                response.stream().map(SiklusMenu::getStatus).toList());
        server.verify();
    }

    @Test
    void mapsNotFoundToEmptyAndRejectsMismatchedEnvelopeStatus() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://simbg3.test");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo(
                        "http://simbg3.test/missing"))
                .andRespond(org.springframework.test.web.client.response.MockRestResponseCreators.withResourceNotFound());
        server.expect(org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo(
                        "http://simbg3.test/broken"))
                .andRespond(org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess(
                        "{\"status\":503,\"data\":[]}", MediaType.APPLICATION_JSON));
        RestInternalApiClient client = new RestInternalApiClientImpl("SIMBG3", "key-uji", builder.build());

        assertEquals(Optional.empty(), client.getOne(uri -> uri.path("/missing").build(), DapurMbg3.class));
        assertThrows(ServiceUnavailableException.class,
                () -> client.get(uri -> uri.path("/broken").build(), DapurMbg3.class));
        server.verify();
    }
}
