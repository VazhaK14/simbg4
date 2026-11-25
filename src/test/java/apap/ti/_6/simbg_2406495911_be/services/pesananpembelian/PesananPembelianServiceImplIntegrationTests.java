package apap.ti._6.simbg_2406495911_be.services.pesananpembelian;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import apap.ti._6.simbg_2406495911_be.dto.requests.pesananpembelian.CreatePesananRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.pesananpembelian.UpdatePesananRequest;
import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.enums.pesananpembelian.StatusPesanan;
import apap.ti._6.simbg_2406495911_be.exceptions.pesananpembelian.InvalidPesananRequestException;
import apap.ti._6.simbg_2406495911_be.exceptions.pesananpembelian.InvalidPesananStateException;
import apap.ti._6.simbg_2406495911_be.models.DetailPesananPembelian;
import apap.ti._6.simbg_2406495911_be.models.PesananPembelian;
import apap.ti._6.simbg_2406495911_be.support.SimbgIntegrationTestSupport;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Tag("integration")
class PesananPembelianServiceImplIntegrationTests extends SimbgIntegrationTestSupport {
    @Test
    void createPesananCalculatesTotalAndRejectsDuplicateOrInactiveReferences() {
        PesananPembelian pesanan = createPesanan(10, 10);
        assertEquals(StatusPesanan.DIPESAN, pesanan.getStatus());
        assertEquals(350_000, pesanan.getTotalPesanan());
        assertEquals(
                2, detailPesananPembelianRepository.findAllByPesananId(pesanan.getId()).size());

        CreatePesananRequest duplicateRequest =
                basePesananRequest(
                        List.of(detail(beras.getId(), 1, 1), detail(beras.getId(), 2, 2)));
        assertThrows(
                InvalidPesananRequestException.class,
                () -> pesananPembelianService.createPesanan(duplicateRequest));

        telur.setStatus(Status.TIDAK_AKTIF);
        assertThrows(
                InvalidPesananRequestException.class,
                () ->
                        pesananPembelianService.createPesanan(
                                basePesananRequest(List.of(detail(telur.getId(), 1, 1)))));
    }

    @Test
    void updateAndCancelAreBlockedAfterReceiving() {
        PesananPembelian pesanan = createPesanan(10, 10);
        List<DetailPesananPembelian> details = getDetails(pesanan);
        receive(
                pesanan,
                LocalDateTime.now().minusMinutes(1),
                List.of(received(details.getFirst(), 2, LocalDate.now().plusDays(10))));

        UpdatePesananRequest update =
                UpdatePesananRequest.builder()
                        .pemasokId(pemasok.getId())
                        .estimasiTiba(LocalDate.now().plusDays(2))
                        .createDetailPesananRequest(List.of(detail(beras.getId(), 5, 20_000)))
                        .build();
        assertThrows(
                InvalidPesananStateException.class,
                () -> pesananPembelianService.updatePesanan(update, pesanan.getId()));
        assertThrows(
                InvalidPesananStateException.class,
                () -> pesananPembelianService.deletePesanan(pesanan.getId()));
    }

    @Test
    void closeRequiresPartialOrderWithRemainingQuantity() {
        PesananPembelian pesanan = createPesanan(10, 10);
        assertThrows(
                InvalidPesananStateException.class,
                () -> pesananPembelianService.closePesanan(pesanan.getId()));
        receive(
                pesanan,
                LocalDateTime.now().minusMinutes(1),
                List.of(received(getDetails(pesanan).getFirst(), 5, LocalDate.now().plusDays(10))));
        pesananPembelianService.closePesanan(pesanan.getId());
        assertEquals(StatusPesanan.DITUTUP, pesanan.getStatus());
    }
}
