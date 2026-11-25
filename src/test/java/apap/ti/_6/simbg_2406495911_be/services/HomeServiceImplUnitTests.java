package apap.ti._6.simbg_2406495911_be.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan.MasaSimpanResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.home.HomeSummaryResponse;
import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.enums.batchpersediaan.StatusMasaSimpan;
import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;
import apap.ti._6.simbg_2406495911_be.repositories.PemakaianBahanRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PemasokRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PenerimaanBarangRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PesananPembelianRepository;

import org.junit.jupiter.api.Test;

import java.util.List;

class HomeServiceImplUnitTests {

    @Test
    void omitsEmptyExpiredBatchesAndCountsDrafts() {
        PemasokRepository pemasok = mock(PemasokRepository.class);
        PemakaianBahanRepository pemakaian = mock(PemakaianBahanRepository.class);
        BatchPersediaanService batches = mock(BatchPersediaanService.class);
        HomeServiceImpl service = new HomeServiceImpl(pemasok, mock(PesananPembelianRepository.class),
                mock(PenerimaanBarangRepository.class), batches, pemakaian);
        when(pemasok.countByStatus(Status.AKTIF)).thenReturn(4L);
        when(pemakaian.countByStatus(StatusPemakaian.DRAFT)).thenReturn(3L);
        when(batches.findAllPersediaanByMasaSimpan()).thenReturn(List.of(
                MasaSimpanResponse.builder().statusMasaSimpan(StatusMasaSimpan.KADALUWARSA).stokTersedia(0).build(),
                MasaSimpanResponse.builder().statusMasaSimpan(StatusMasaSimpan.KADALUWARSA).stokTersedia(2).build(),
                MasaSimpanResponse.builder().statusMasaSimpan(StatusMasaSimpan.MENDEKATI_KADALUWARSA)
                        .stokTersedia(3).build()));

        HomeSummaryResponse response = service.getSummary();

        assertEquals(1, response.getJumlahBatchKedaluwarsa());
        assertEquals(1, response.getJumlahBatchMendekatiKedaluwarsa());
        assertEquals(3, response.getJumlahPemakaianDraft());
        assertEquals(4, response.getJumlahPemasokAktif());
    }
}
