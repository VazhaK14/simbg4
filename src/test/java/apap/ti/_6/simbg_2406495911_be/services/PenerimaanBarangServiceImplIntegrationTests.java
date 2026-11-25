package apap.ti._6.simbg_2406495911_be.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import apap.ti._6.simbg_2406495911_be.enums.pesananpembelian.StatusPesanan;
import apap.ti._6.simbg_2406495911_be.exceptions.penerimaanbarang.InvalidPenerimaanRequestException;
import apap.ti._6.simbg_2406495911_be.models.DetailPesananPembelian;
import apap.ti._6.simbg_2406495911_be.models.PesananPembelian;
import apap.ti._6.simbg_2406495911_be.support.SimbgIntegrationTestSupport;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Tag("integration")
class PenerimaanBarangServiceImplIntegrationTests extends SimbgIntegrationTestSupport {
    @Test
    void partialReceivingCreatesBatchesMutationsAndCompletesOrder() {
        PesananPembelian pesanan = createPesanan(10, 10);
        List<DetailPesananPembelian> details = getDetails(pesanan);
        receive(
                pesanan,
                LocalDateTime.now().minusMinutes(2),
                List.of(
                        received(details.get(0), 5, LocalDate.now().plusDays(3)),
                        rejected(details.get(1), 2)));

        assertEquals(StatusPesanan.SEBAGIAN_DITERIMA, pesanan.getStatus());
        assertEquals(1, batchPersediaanRepository.count());
        assertEquals(1, mutasiStokRepository.count());

        receive(
                pesanan,
                LocalDateTime.now().minusMinutes(1),
                List.of(
                        received(details.get(0), 5, LocalDate.now().plusDays(4)),
                        received(details.get(1), 10, LocalDate.now().plusDays(8))));

        assertEquals(StatusPesanan.SELESAI, pesanan.getStatus());
        assertEquals(3, batchPersediaanRepository.count());
        assertEquals(3, mutasiStokRepository.count());
        assertTrue(
                pesananPembelianService
                        .getDetailPesanan(pesanan.getId())
                        .getDetailPesanan()
                        .stream()
                        .allMatch(detail -> detail.getSisaJumlah() == 0));
    }

    @Test
    void rejectedOnlyReceivingDoesNotCreateStock() {
        PesananPembelian pesanan = createPesanan(10, 10);
        DetailPesananPembelian detail = getDetails(pesanan).getFirst();
        receive(pesanan, LocalDateTime.now().minusMinutes(1), List.of(rejected(detail, 3)));

        assertEquals(StatusPesanan.SEBAGIAN_DITERIMA, pesanan.getStatus());
        assertEquals(0, batchPersediaanRepository.count());
        assertEquals(0, mutasiStokRepository.count());
    }

    @Test
    void receivingRejectsOverReceiveWrongExpiryAndFutureDate() {
        PesananPembelian pesanan = createPesanan(10, 10);
        DetailPesananPembelian detail = getDetails(pesanan).getFirst();
        assertThrows(
                InvalidPenerimaanRequestException.class,
                () ->
                        receive(
                                pesanan,
                                LocalDateTime.now().minusMinutes(1),
                                List.of(received(detail, 11, LocalDate.now().plusDays(2)))));
        assertThrows(
                InvalidPenerimaanRequestException.class,
                () ->
                        receive(
                                pesanan,
                                LocalDateTime.now().minusMinutes(1),
                                List.of(received(detail, 1, LocalDate.now().minusDays(1)))));
        assertThrows(
                InvalidPenerimaanRequestException.class,
                () ->
                        receive(
                                pesanan,
                                LocalDateTime.now().plusDays(1),
                                List.of(received(detail, 1, LocalDate.now().plusDays(2)))));
    }
}
