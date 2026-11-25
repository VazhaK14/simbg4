package apap.ti._6.simbg_2406495911_be.config;

import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import apap.ti._6.simbg_2406495911_be.exceptions.ServiceUnavailableException;
import apap.ti._6.simbg_2406495911_be.services.BahanBakuService;
import apap.ti._6.simbg_2406495911_be.services.DapurService;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

class MasterDataSyncSchedulerUnitTests {

    @Test
    void stillRunsFullIngredientSyncAfterKitchenFailureAndUsesIncrementalModeOnSchedule() {
        DapurService dapur = mock(DapurService.class);
        BahanBakuService bahan = mock(BahanBakuService.class);
        MasterDataSyncScheduler scheduler = new MasterDataSyncScheduler(dapur, bahan);
        when(dapur.sinkronisasi()).thenThrow(new ServiceUnavailableException("SIMBG3"));

        scheduler.sinkronisasiSaatMulai();
        scheduler.sinkronisasiBahanBerkala();

        InOrder order = inOrder(dapur, bahan);
        order.verify(dapur).sinkronisasi();
        order.verify(bahan).sinkronisasi(true);
        order.verify(bahan).sinkronisasi(false);
    }
}
