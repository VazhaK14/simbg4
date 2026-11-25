package apap.ti._6.simbg_2406495911_be.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import apap.ti._6.simbg_2406495911_be.dto.integration.simbg3.DapurMbg3;
import apap.ti._6.simbg_2406495911_be.dto.responses.sinkronisasi.SinkronisasiResponse;
import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.repositories.DapurRepository;
import apap.ti._6.simbg_2406495911_be.services.clients.Simbg3ApiService;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.function.Supplier;

class DapurServiceImplUnitTests {

    @Test
    void copiesIdentityFromMasterWhileKeepingLocalStatus() {
        DapurRepository repository = mock(DapurRepository.class);
        Simbg3ApiService upstream = mock(Simbg3ApiService.class);
        ReplicaSyncService sync = mock(ReplicaSyncService.class);
        DapurServiceImpl service = new DapurServiceImpl(repository, upstream, sync);
        when(sync.execute(eq(ReplicaSyncService.Replica.DAPUR), any()))
                .thenAnswer(call -> call.<Supplier<SinkronisasiResponse>>getArgument(1).get());
        Dapur lama = Dapur.builder().id("DPR0001").nama("Lama").lokasi("Lama")
                .status(Status.TIDAK_AKTIF).build();
        when(repository.findAllById(List.of("DPR0001", "DPR0002"))).thenReturn(List.of(lama));
        when(upstream.findDapur()).thenReturn(List.of(
                new DapurMbg3("DPR0001", "Dapur pertama", "Depok"),
                new DapurMbg3("DPR0002", "Dapur kedua", "Agam")));

        SinkronisasiResponse result = service.sinkronisasi();

        assertEquals(1, result.getJumlahDiperbarui());
        assertEquals(1, result.getJumlahDitambahkan());
        assertEquals("Dapur pertama", lama.getNama());
        assertEquals("Depok", lama.getLokasi());
        assertEquals(Status.TIDAK_AKTIF, lama.getStatus());
        ArgumentCaptor<Dapur> baru = ArgumentCaptor.forClass(Dapur.class);
        verify(repository).save(baru.capture());
        assertEquals("DPR0002", baru.getValue().getId());
        assertEquals(Status.AKTIF, baru.getValue().getStatus());
        assertTrue(baru.getValue().getDireplikasiSimbg3());
    }
}
