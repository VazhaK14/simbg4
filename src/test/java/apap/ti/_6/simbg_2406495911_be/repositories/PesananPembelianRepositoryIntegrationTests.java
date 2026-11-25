package apap.ti._6.simbg_2406495911_be.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;

import apap.ti._6.simbg_2406495911_be.dto.responses.pesananpembelian.PesananDetailResponse;
import apap.ti._6.simbg_2406495911_be.support.SimbgIntegrationTestSupport;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

@Tag("integration")
class PesananPembelianRepositoryIntegrationTests extends SimbgIntegrationTestSupport {
    @Test
    void legacyOrderRemainsReadableWithoutStoredAmounts() {
        String id = createPesanan(10, 10).getId();
        entityManager.flush();
        entityManager.createNativeQuery("UPDATE pesanan_pembelian SET total_pesanan = NULL")
                .executeUpdate();
        entityManager.createNativeQuery("UPDATE detail_pesanan_pembelian SET subtotal = NULL")
                .executeUpdate();
        entityManager.clear();

        PesananDetailResponse response = pesananPembelianService.getDetailPesanan(id);
        assertEquals(350_000L, response.getPesanan().getTotalPesanan());
        assertEquals(List.of(100_000L, 250_000L), response.getDetailPesanan().stream()
                .map(detail -> detail.getSubtotal()).sorted().toList());
    }
}
