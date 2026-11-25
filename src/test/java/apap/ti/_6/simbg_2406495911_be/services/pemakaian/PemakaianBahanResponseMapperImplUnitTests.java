package apap.ti._6.simbg_2406495911_be.services.pemakaian;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian.Detail;
import apap.ti._6.simbg_2406495911_be.models.BahanBaku;
import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;
import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.models.DetailPemakaianBahan;
import apap.ti._6.simbg_2406495911_be.models.PemakaianBahan;
import apap.ti._6.simbg_2406495911_be.repositories.BatchPersediaanRepository;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

class PemakaianBahanResponseMapperImplUnitTests {

    @Test
    void computesShortageAndNeverReturnsNegativeShortage() {
        BatchPersediaanRepository batches = mock(BatchPersediaanRepository.class);
        PemakaianBahanResponseMapperImpl mapper = new PemakaianBahanResponseMapperImpl(batches);
        BahanBaku beras = BahanBaku.builder().id("BHN0001").build();
        BahanBaku telur = BahanBaku.builder().id("BHN0002").build();
        Dapur dapur = Dapur.builder().id("DPR0001").build();
        PemakaianBahan usage = PemakaianBahan.builder().dapur(dapur).build();
        when(batches.findBatchLayak(eq(dapur.getId()), eq(List.of(beras.getId(), telur.getId())), any()))
                .thenReturn(List.of(
                        BatchPersediaan.builder().bahanBaku(beras).stokTersedia(1.25).build(),
                        BatchPersediaan.builder().bahanBaku(telur).stokTersedia(4).build()));

        List<Detail> result = mapper.toResponse(usage, List.of(
                DetailPemakaianBahan.builder().bahanBaku(beras).jumlahKebutuhan(2.5).build(),
                DetailPemakaianBahan.builder().bahanBaku(telur).jumlahKebutuhan(1).build())).getDetail();

        assertEquals(new BigDecimal("1.25"), result.getFirst().getKekurangan());
        assertEquals(BigDecimal.ZERO, result.getLast().getKekurangan());
    }
}
