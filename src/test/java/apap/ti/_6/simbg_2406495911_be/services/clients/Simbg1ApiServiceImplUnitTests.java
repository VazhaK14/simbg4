package apap.ti._6.simbg_2406495911_be.services.clients;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import apap.ti._6.simbg_2406495911_be.dto.integration.simbg1.BahanBakuMbg1;
import apap.ti._6.simbg_2406495911_be.enums.bahanbaku.Satuan;
import apap.ti._6.simbg_2406495911_be.exceptions.ServiceUnavailableException;

import org.junit.jupiter.api.Test;
import org.springframework.web.util.UriBuilder;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.function.Function;

class Simbg1ApiServiceImplUnitTests {

    private final RestInternalApiClient client = mock(RestInternalApiClient.class);
    private final Simbg1ApiServiceImpl service = new Simbg1ApiServiceImpl(client);

    @Test
    void passesCursorAndFiltersOutUnchangedItemsFromAFullUpstreamResponse() {
        Instant cursor = Instant.parse("2026-11-24T02:00:00Z");
        BahanBakuMbg1 lama = bahan("BHN0001", "2026-11-24T09:00:00+07:00");
        BahanBakuMbg1 baru = bahan("BHN0002", "2026-11-24T09:00:00.000000001+07:00");
        when(client.get(any(), eq(BahanBakuMbg1.class))).thenAnswer(call -> {
            Function<UriBuilder, URI> request = call.getArgument(0);
            URI uri = request.apply(UriComponentsBuilder.newInstance());
            assertEquals("/internal/bahan-baku", uri.getPath());
            assertEquals("updatedSince=" + cursor, uri.getQuery());
            return List.of(lama, baru);
        });

        assertEquals(List.of(baru), service.findBahanBaku(cursor));
    }

    @Test
    void rejectsDuplicateIdsBeforeReturningMasterData() {
        BahanBakuMbg1 item = bahan("BHN0001", "2026-11-24T09:00:00+07:00");
        when(client.get(any(), eq(BahanBakuMbg1.class))).thenReturn(List.of(item, item));

        assertThrows(ServiceUnavailableException.class, () -> service.findBahanBaku(null));
    }

    private BahanBakuMbg1 bahan(String id, String updatedAt) {
        return BahanBakuMbg1.builder().id(id).nama("Beras").kategori("Karbohidrat")
                .satuan(Satuan.GRAM).status("TERSEDIA").updatedAt(updatedAt).build();
    }
}
