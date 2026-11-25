package apap.ti._6.simbg_2406495911_be.services.mutasistok;

import static apap.ti._6.simbg_2406495911_be.support.InventoryTestRequests.adjustment;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNull;

import apap.ti._6.simbg_2406495911_be.enums.batchpersediaan.StatusMasaSimpan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Alasan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Jenis;
import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;
import apap.ti._6.simbg_2406495911_be.exceptions.mutasistok.InvalidMutasiStokRequestException;
import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;
import apap.ti._6.simbg_2406495911_be.models.MutasiStok;
import apap.ti._6.simbg_2406495911_be.models.PemakaianBahan;
import apap.ti._6.simbg_2406495911_be.support.PemakaianBahanIntegrationTestSupport;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

@Tag("integration")
class MutasiStokServiceImplIntegrationTests extends PemakaianBahanIntegrationTestSupport {
    @Test
    void adjustmentMaintainsAuditTrailAndRecomputesStatus() {
        LocalDate today = LocalDate.now();
        BatchPersediaan batch = saveBatch("BAT9300", today.plusDays(10), today, 5);

        MutasiStok keluar =
                mutasiStokService.createPenyesuaianStok(
                        adjustment(batch, Jenis.KELUAR, 5, "Koreksi stok fisik"));
        assertEquals(0, batch.getStokTersedia());
        assertEquals(StatusMasaSimpan.HABIS, batch.getStatusMasaSimpan());
        assertNull(keluar.getReferensiId());
        assertEquals(Alasan.PENYESUAIAN, keluar.getAlasan());

        mutasiStokService.createPenyesuaianStok(
                adjustment(batch, Jenis.MASUK, 2, "Stok ditemukan kembali"));
        assertEquals(2, batch.getStokTersedia());
        assertEquals(StatusMasaSimpan.AMAN, batch.getStatusMasaSimpan());
    }

    @Test
    void usageMutationRequiresMatchingDetailBeforeChangingStock() {
        BatchPersediaan batch = batchRepository.findById("BAT0002").orElseThrow();
        PemakaianBahan pemakaian = savePemakaian("PMK9101", DAPUR, StatusPemakaian.DRAFT);
        saveDetail("DPM9101", pemakaian, "BAH0001", 2);
        long originalMutations = mutasiRepository.count();
        double originalStock = batch.getStokTersedia();

        for (String invalidReference : List.of(pemakaian.getId(), "DPM9101")) {
            assertThrows(InvalidMutasiStokRequestException.class,
                    () -> mutasiStokService.createMutasiStok(
                            batch.getId(), Jenis.KELUAR, 1, Alasan.PEMAKAIAN, invalidReference, null));
        }
        assertEquals(originalStock, batch.getStokTersedia());
        assertEquals(originalMutations, mutasiRepository.count());
    }
}
