package apap.ti._6.simbg_2406495911_be.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Alasan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Jenis;
import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;
import apap.ti._6.simbg_2406495911_be.models.MutasiStok;
import apap.ti._6.simbg_2406495911_be.support.PemakaianBahanIntegrationTestSupport;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

@Tag("integration")
class DataSeederIntegrationTests extends PemakaianBahanIntegrationTestSupport {
    @Test
    void seededStockHasAnOpeningMutationRecordedBySystem() {
        List<MutasiStok> mutations = mutasiRepository.findAll();

        assertEquals(3, mutations.size());
        for (MutasiStok mutasi : mutations) {
            BatchPersediaan batch = mutasi.getBatchPersediaan();
            assertEquals(Jenis.MASUK, mutasi.getJenis());
            assertEquals(Alasan.PENERIMAAN, mutasi.getAlasan());
            assertEquals("SISTEM", mutasi.getDilakukanOleh());
            assertEquals("SISTEM", mutasi.getNamaPelaku());
            assertEquals(batch.getDetailPenerimaanBarang().getId(), mutasi.getReferensiId());
            assertEquals(0, mutasi.getStokSebelum());
            assertEquals(batch.getStokAwal(), mutasi.getJumlah());
            assertEquals(batch.getStokTersedia(), mutasi.getStokSesudah());
        }
    }
}
