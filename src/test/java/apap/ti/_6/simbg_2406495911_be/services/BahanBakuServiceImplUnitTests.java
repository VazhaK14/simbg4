package apap.ti._6.simbg_2406495911_be.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import apap.ti._6.simbg_2406495911_be.dto.integration.simbg1.BahanBakuMbg1;
import apap.ti._6.simbg_2406495911_be.dto.responses.sinkronisasi.SinkronisasiResponse;
import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.enums.bahanbaku.Satuan;
import apap.ti._6.simbg_2406495911_be.exceptions.bahanbaku.BahanBakuNotFoundException;
import apap.ti._6.simbg_2406495911_be.models.BahanBaku;
import apap.ti._6.simbg_2406495911_be.repositories.BahanBakuRepository;
import apap.ti._6.simbg_2406495911_be.services.clients.Simbg1ApiService;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

class BahanBakuServiceImplUnitTests {

    private final BahanBakuRepository repository = mock(BahanBakuRepository.class);
    private final Simbg1ApiService upstream = mock(Simbg1ApiService.class);
    private final ReplicaSyncService sync = mock(ReplicaSyncService.class);
    private final BahanBakuServiceImpl service = new BahanBakuServiceImpl(repository, upstream, sync);

    @Test
    void incrementalSyncUsesExactCursorAndPreservesMinimum() {
        Instant cursor = Instant.parse("2026-11-24T02:00:00.000000901Z");
        BahanBaku existing = BahanBaku.builder().id("BHN0001").nama("Beras").kategori("Karbohidrat")
                .satuan(Satuan.GRAM).stokMinimum(12.5).status(Status.AKTIF).build();
        existing.setUpdatedAtMbg1(cursor);
        BahanBakuMbg1 updated = BahanBakuMbg1.builder().id("BHN0001").nama("Beras Baru").kategori("Karbohidrat")
                .satuan(Satuan.GRAM).status("NONAKTIF").updatedAt("2026-11-24T02:00:00.000000999Z").build();
        when(sync.execute(eq(ReplicaSyncService.Replica.BAHAN_BAKU), any()))
                .thenAnswer(call -> call.<Supplier<SinkronisasiResponse>>getArgument(1).get());
        when(repository.findBahanTerakhirDisinkron()).thenReturn(Optional.of(existing));
        when(repository.findAllById(List.of(existing.getId()))).thenReturn(List.of(existing));
        when(upstream.findBahanBaku(cursor)).thenReturn(List.of(updated));

        SinkronisasiResponse result = service.sinkronisasi(false);

        assertEquals(1, result.getJumlahDiperbarui());
        assertEquals(0, result.getJumlahDitambahkan());
        assertEquals("Beras Baru", existing.getNama());
        assertEquals(Status.TIDAK_AKTIF, existing.getStatus());
        assertEquals(12.5, existing.getStokMinimum());
        assertEquals(Instant.parse("2026-11-24T02:00:00.000000999Z"), existing.getUpdatedAtMbg1());
    }

    @Test
    void unknownIngredientIsNotReadAfterUpdateAffectsNoRows() {
        assertThrows(BahanBakuNotFoundException.class, () -> service.updateStokMinimum("BHN9999", 5));
        verify(repository).updateStokMinimum("BHN9999", 5);
        verifyNoMoreInteractions(repository);
    }
}
