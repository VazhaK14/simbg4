package apap.ti._6.simbg_2406495911_be.utils;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import apap.ti._6.simbg_2406495911_be.repositories.BahanBakuRepository;
import apap.ti._6.simbg_2406495911_be.repositories.BatchPersediaanRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DapurRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DetailPenerimaanBarangRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DetailPesananPembelianRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PemasokRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PenerimaanBarangRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PesananPembelianRepository;
import apap.ti._6.simbg_2406495911_be.services.mutasistok.MutasiStokService;

import org.junit.jupiter.api.Test;

class DataSeederUnitTests {

    @Test
    void leavesAnExistingKitchenDatabaseUntouched() {
        DapurRepository dapur = mock(DapurRepository.class);
        PemasokRepository pemasok = mock(PemasokRepository.class);
        MutasiStokService mutasi = mock(MutasiStokService.class);
        DataSeeder seeder = new DataSeeder(dapur, pemasok, mock(PesananPembelianRepository.class),
                mock(BahanBakuRepository.class), mock(DetailPesananPembelianRepository.class),
                mock(PenerimaanBarangRepository.class), mock(DetailPenerimaanBarangRepository.class),
                mock(BatchPersediaanRepository.class), mutasi);
        when(dapur.count()).thenReturn(1L);

        seeder.run();

        verify(dapur).count();
        verifyNoMoreInteractions(dapur);
        verifyNoInteractions(pemasok, mutasi);
    }
}
