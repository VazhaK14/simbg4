package apap.ti._6.simbg_2406495911_be.services.pesananpembelian;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import apap.ti._6.simbg_2406495911_be.enums.pesananpembelian.StatusPesanan;
import apap.ti._6.simbg_2406495911_be.exceptions.pesananpembelian.InvalidPesananStateException;
import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.models.DetailPesananPembelian;
import apap.ti._6.simbg_2406495911_be.models.PesananPembelian;
import apap.ti._6.simbg_2406495911_be.repositories.DetailPenerimaanBarangRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DetailPesananPembelianRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PenerimaanBarangRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PesananPembelianRepository;
import apap.ti._6.simbg_2406495911_be.services.BahanBakuService;
import apap.ti._6.simbg_2406495911_be.services.DapurService;
import apap.ti._6.simbg_2406495911_be.services.PemasokService;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

class PesananPembelianServiceImplUnitTests {

    @Test
    void closesPartialOrderOnlyWhenSomethingWasReceivedAndSomeQuantityRemains() {
        PesananPembelianRepository orders = mock(PesananPembelianRepository.class);
        DetailPesananPembelianRepository lines = mock(DetailPesananPembelianRepository.class);
        DetailPenerimaanBarangRepository receipts = mock(DetailPenerimaanBarangRepository.class);
        PesananPembelianServiceImpl service = new PesananPembelianServiceImpl(orders, lines,
                mock(PemasokService.class), receipts, mock(BahanBakuService.class),
                mock(DapurService.class), mock(PenerimaanBarangRepository.class));
        PesananPembelian order = PesananPembelian.builder().id("PO0001")
                .dapur(Dapur.builder().id("DPR0001").build()).status(StatusPesanan.SEBAGIAN_DITERIMA).build();
        when(orders.findByIdForUpdate("PO0001")).thenReturn(Optional.of(order));
        when(lines.findAllByPesananId("PO0001")).thenReturn(List.of(
                DetailPesananPembelian.builder().id("DPO0001").jumlahDipesan(10).build()));
        when(receipts.sumJumlahDiterima("DPO0001")).thenReturn(BigDecimal.ZERO, BigDecimal.TEN, new BigDecimal("2.5"));

        assertThrows(InvalidPesananStateException.class, () -> service.closePesanan("PO0001"));
        assertThrows(InvalidPesananStateException.class, () -> service.closePesanan("PO0001"));
        assertEquals(StatusPesanan.SEBAGIAN_DITERIMA, order.getStatus());
        service.closePesanan("PO0001");
        assertEquals(StatusPesanan.DITUTUP, order.getStatus());
    }
}
