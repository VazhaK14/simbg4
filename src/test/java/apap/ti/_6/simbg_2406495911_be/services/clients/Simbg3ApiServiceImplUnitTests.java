package apap.ti._6.simbg_2406495911_be.services.clients;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import apap.ti._6.simbg_2406495911_be.dto.integration.simbg3.DapurMbg3;
import apap.ti._6.simbg_2406495911_be.dto.integration.simbg3.PemetaanSekolah;
import apap.ti._6.simbg_2406495911_be.exceptions.ServiceUnavailableException;

import org.junit.jupiter.api.Test;

import java.util.List;

class Simbg3ApiServiceImplUnitTests {

    private final RestInternalApiClient client = mock(RestInternalApiClient.class);
    private final Simbg3ApiServiceImpl service = new Simbg3ApiServiceImpl(client);

    @Test
    void rejectsDuplicateKitchenIdsInMasterResponse() {
        DapurMbg3 dapur = new DapurMbg3("DPR0001", "Dapur Uji", "Depok");
        when(client.get(any(), eq(DapurMbg3.class))).thenReturn(List.of(dapur, dapur));

        assertThrows(ServiceUnavailableException.class, service::findDapur);
    }

    @Test
    void rejectsSchoolMappingsWithoutNames() {
        when(client.get(any(), eq(PemetaanSekolah.class)))
                .thenReturn(List.of(PemetaanSekolah.builder().sekolahId("SKL0001").build()));

        assertThrows(ServiceUnavailableException.class, () -> service.findSekolahByDapur("DPR0001"));
    }
}
