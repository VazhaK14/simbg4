package apap.ti._6.simbg_2406495911_be.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import apap.ti._6.simbg_2406495911_be.enums.batchpersediaan.StatusMasaSimpan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Alasan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Jenis;
import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;
import apap.ti._6.simbg_2406495911_be.models.MutasiStok;
import apap.ti._6.simbg_2406495911_be.support.PemakaianBahanIntegrationTestSupport;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.transaction.TestTransaction;

@Tag("integration")
class MutasiStokInsertRepositoryImplIntegrationTests extends PemakaianBahanIntegrationTestSupport {
    @Test
    void rollbackRestoresBatchAndDiscardsMutation() {
        String batchId = "BAT0002";
        BatchPersediaan batch = batchRepository.findById(batchId).orElseThrow();
        double originalStock = batch.getStokTersedia();
        StatusMasaSimpan originalStatus = batch.getStatusMasaSimpan();
        MutasiStok mutation = mutasiStokService.createMutasiStok(
                batchId, Jenis.KELUAR, originalStock, Alasan.PENYESUAIAN, null, "Uji rollback");
        entityManager.flush();
        assertEquals(StatusMasaSimpan.HABIS, batch.getStatusMasaSimpan());

        TestTransaction.flagForRollback();
        TestTransaction.end();

        BatchPersediaan restored = batchRepository.findById(batchId).orElseThrow();
        assertEquals(originalStock, restored.getStokTersedia());
        assertEquals(originalStatus, restored.getStatusMasaSimpan());
        assertTrue(mutasiRepository.findById(mutation.getId()).isEmpty());
    }
}
