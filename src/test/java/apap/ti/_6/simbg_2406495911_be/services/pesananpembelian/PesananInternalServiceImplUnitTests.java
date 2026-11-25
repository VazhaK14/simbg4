package apap.ti._6.simbg_2406495911_be.services.pesananpembelian;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import apap.ti._6.simbg_2406495911_be.dto.responses.internal.PesananSelesaiResponse;
import apap.ti._6.simbg_2406495911_be.enums.pesananpembelian.StatusPesanan;
import apap.ti._6.simbg_2406495911_be.exceptions.pesananpembelian.InvalidPesananFilterException;
import apap.ti._6.simbg_2406495911_be.models.BahanBaku;
import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.models.DetailPenerimaanBarang;
import apap.ti._6.simbg_2406495911_be.models.DetailPesananPembelian;
import apap.ti._6.simbg_2406495911_be.models.Pemasok;
import apap.ti._6.simbg_2406495911_be.models.PesananPembelian;
import apap.ti._6.simbg_2406495911_be.repositories.DetailPenerimaanBarangRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DetailPesananPembelianRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PesananPembelianRepository;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

class PesananInternalServiceImplUnitTests {

    private final PesananPembelianRepository orders = mock(PesananPembelianRepository.class);
    private final DetailPesananPembelianRepository lines = mock(DetailPesananPembelianRepository.class);
    private final DetailPenerimaanBarangRepository receipts = mock(DetailPenerimaanBarangRepository.class);
    private final PesananInternalServiceImpl service = new PesananInternalServiceImpl(orders, lines, receipts);

    @Test
    void roundsQuantitiesAfterSummingActualReceiptsPerDetail() {
        PesananPembelian order = PesananPembelian.builder().id("PO0001").status(StatusPesanan.DITUTUP)
                .dapur(Dapur.builder().id("DPR0001").build()).pemasok(Pemasok.builder().id("SUP0001").build()).build();
        DetailPesananPembelian line = DetailPesananPembelian.builder().id("DPO0001").pesanan(order)
                .bahanBaku(BahanBaku.builder().id("BHN0001").build()).hargaSatuan(101).build();
        when(orders.findByIdAndStatusIn("PO0001", List.of(StatusPesanan.SELESAI, StatusPesanan.DITUTUP)))
                .thenReturn(Optional.of(order));
        when(lines.findAllByPesananIdInOrderByIdAsc(List.of("PO0001"))).thenReturn(List.of(line));
        when(receipts.findAllByDetailPesananIdIn(List.of("DPO0001"))).thenReturn(List.of(
                DetailPenerimaanBarang.builder().detailPesanan(line).jumlahDiterima(2.25).build(),
                DetailPenerimaanBarang.builder().detailPesanan(line).jumlahDiterima(3.25).jumlahDitolak(4).build()));

        PesananSelesaiResponse result = service.findById("PO0001");

        assertEquals(5.5, result.getDetail().getFirst().getJumlahDiterima());
        assertEquals(556L, result.getDetail().getFirst().getNilaiDiterima());
        assertEquals(556L, result.getTotalNilaiDiterima());
    }

    @Test
    void rejectsBackwardsDateRangeBeforeQuerying() {
        LocalDate date = LocalDate.of(2026, 11, 24);

        assertThrows(InvalidPesananFilterException.class, () -> service.findAll(null, date, date.minusDays(1)));
        verifyNoInteractions(orders, lines, receipts);
    }
}
