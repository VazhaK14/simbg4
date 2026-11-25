package apap.ti._6.simbg_2406495911_be.services;

import static org.junit.jupiter.api.Assertions.assertEquals;

import apap.ti._6.simbg_2406495911_be.dto.requests.batchpersediaan.KeluarkanPersediaanRequest;
import apap.ti._6.simbg_2406495911_be.enums.batchpersediaan.StatusMasaSimpan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Alasan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Jenis;
import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;
import apap.ti._6.simbg_2406495911_be.models.DetailPesananPembelian;
import apap.ti._6.simbg_2406495911_be.models.MutasiStok;
import apap.ti._6.simbg_2406495911_be.models.PesananPembelian;
import apap.ti._6.simbg_2406495911_be.support.SimbgIntegrationTestSupport;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Tag("integration")
class BatchPersediaanServiceImplIntegrationTests extends SimbgIntegrationTestSupport {
    @Test
    void expiredStockCanBeRemovedAndIsExcludedFromSummary() {
        PesananPembelian pesanan = createPesanan(10, 10);
        DetailPesananPembelian detail = getDetails(pesanan).getFirst();
        receive(
                pesanan,
                LocalDateTime.now().minusDays(1),
                List.of(received(detail, 5, LocalDate.now().minusDays(1))));
        BatchPersediaan batch = batchPersediaanRepository.findAll().getFirst();

        assertEquals(
                0,
                batchPersediaanService
                        .findAll(dapur.getId(), null, null)
                        .getFirst()
                        .getTotalStokTersedia());
        batchPersediaanService.keluarkanStokKadaluarsa(
                batch.getId(),
                KeluarkanPersediaanRequest.builder()
                        .jumlahKeluar(5)
                        .keterangan("Dimusnahkan")
                        .build());

        assertEquals(0, batch.getStokTersedia());
        assertEquals(StatusMasaSimpan.HABIS, batch.getStatusMasaSimpan());
        MutasiStok lastMutation = mutasiStokRepository.findAll().getLast();
        assertEquals(Alasan.KADALUWARSA, lastMutation.getAlasan());
        assertEquals(Jenis.KELUAR, lastMutation.getJenis());
    }
}
