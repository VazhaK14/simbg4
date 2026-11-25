package apap.ti._6.simbg_2406495911_be.services;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import apap.ti._6.simbg_2406495911_be.dto.requests.penerimaanbarang.CatatPenerimaanRequest;
import apap.ti._6.simbg_2406495911_be.enums.pesananpembelian.StatusPesanan;
import apap.ti._6.simbg_2406495911_be.exceptions.pesananpembelian.InvalidPesananStateException;
import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.models.PesananPembelian;
import apap.ti._6.simbg_2406495911_be.repositories.BatchPersediaanRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DetailPenerimaanBarangRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DetailPesananPembelianRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PenerimaanBarangRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PesananPembelianRepository;
import apap.ti._6.simbg_2406495911_be.services.mutasistok.MutasiStokService;

import org.junit.jupiter.api.Test;

import java.util.Optional;

class PenerimaanBarangServiceImplUnitTests {

    @Test
    void rejectsReceiptsForClosedOrdersBeforeCreatingStock() {
        PenerimaanBarangRepository penerimaan = mock(PenerimaanBarangRepository.class);
        PesananPembelianRepository orders = mock(PesananPembelianRepository.class);
        BatchPersediaanRepository batches = mock(BatchPersediaanRepository.class);
        MutasiStokService mutasi = mock(MutasiStokService.class);
        PenerimaanBarangServiceImpl service = new PenerimaanBarangServiceImpl(penerimaan,
                mock(DetailPenerimaanBarangRepository.class), orders,
                mock(DetailPesananPembelianRepository.class), batches, mutasi);
        when(orders.findByIdForUpdate("PO0001")).thenReturn(Optional.of(PesananPembelian.builder()
                .id("PO0001").dapur(Dapur.builder().id("DPR0001").build())
                .status(StatusPesanan.DITUTUP).build()));
        CatatPenerimaanRequest request = CatatPenerimaanRequest.builder().pesananId("PO0001").build();

        assertThrows(InvalidPesananStateException.class, () -> service.catatPenerimaan(request));
        verifyNoInteractions(penerimaan, batches, mutasi);
    }
}
