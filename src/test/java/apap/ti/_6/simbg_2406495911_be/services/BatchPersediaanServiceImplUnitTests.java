package apap.ti._6.simbg_2406495911_be.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import apap.ti._6.simbg_2406495911_be.dto.responses.internal.StokLayakResponse;
import apap.ti._6.simbg_2406495911_be.enums.bahanbaku.Satuan;
import apap.ti._6.simbg_2406495911_be.models.BahanBaku;
import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;
import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.repositories.BatchPersediaanRepository;
import apap.ti._6.simbg_2406495911_be.repositories.MutasiStokRepository;
import apap.ti._6.simbg_2406495911_be.services.mutasistok.MutasiStokResponseMapper;
import apap.ti._6.simbg_2406495911_be.services.mutasistok.MutasiStokService;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

class BatchPersediaanServiceImplUnitTests {

    @Test
    void aggregatesOnlyUsableBatchesWithDecimalPrecision() {
        BatchPersediaanRepository repository = mock(BatchPersediaanRepository.class);
        BatchPersediaanServiceImpl service = new BatchPersediaanServiceImpl(repository,
                mock(MutasiStokRepository.class), mock(MutasiStokService.class),
                mock(MutasiStokResponseMapper.class));
        Dapur dapur = Dapur.builder().id("DPR0001").nama("Dapur").build();
        BahanBaku bahan = BahanBaku.builder().id("BHN0001").nama("Beras")
                .satuan(Satuan.GRAM).stokMinimum(0.3).build();
        LocalDate today = LocalDate.now();
        when(repository.findAllByDapurIdAndBahanBakuId(dapur.getId(), bahan.getId())).thenReturn(List.of(
                batch(dapur, bahan, 0.1, today.plusDays(3)), batch(dapur, bahan, 0.2, today.plusDays(20)),
                batch(dapur, bahan, 5, today.minusDays(1)), batch(dapur, bahan, 0, today.plusDays(3))));

        StokLayakResponse stok = service.findStokLayak(dapur.getId(), bahan.getId()).getFirst();

        assertEquals(0.3, stok.getStokLayak());
        assertEquals("STOK_RENDAH", stok.getKondisiStok());
        verify(repository).findAllByDapurIdAndBahanBakuId(dapur.getId(), bahan.getId());
        verifyNoMoreInteractions(repository);
    }

    private BatchPersediaan batch(Dapur dapur, BahanBaku bahan, double quantity, LocalDate expiry) {
        return BatchPersediaan.builder().dapur(dapur).bahanBaku(bahan)
                .stokTersedia(quantity).tanggalKadaluarsa(expiry).build();
    }
}
