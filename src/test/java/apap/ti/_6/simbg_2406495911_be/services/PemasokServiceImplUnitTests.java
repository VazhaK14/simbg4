package apap.ti._6.simbg_2406495911_be.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import apap.ti._6.simbg_2406495911_be.dto.requests.pemasok.CreatePemasokRequest;
import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.models.Pemasok;
import apap.ti._6.simbg_2406495911_be.repositories.PemasokRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PesananPembelianRepository;

import org.junit.jupiter.api.Test;

class PemasokServiceImplUnitTests {

    @Test
    void trimsSupplierFieldsAndDefaultsToActive() {
        PemasokRepository repository = mock(PemasokRepository.class);
        PemasokServiceImpl service = new PemasokServiceImpl(repository, mock(PesananPembelianRepository.class));
        when(repository.save(any(Pemasok.class))).thenAnswer(call -> call.getArgument(0, Pemasok.class));
        CreatePemasokRequest request = CreatePemasokRequest.builder()
                .nama(" Pemasok ").alamat(" Depok ").telepon(" 0812345 ").email(" ").build();

        Pemasok response = service.addPemasok(request);

        assertTrue(response.getId().startsWith("SUP"));
        assertEquals("Pemasok", response.getNama());
        assertEquals("Depok", response.getAlamat());
        assertEquals("0812345", response.getTelepon());
        assertNull(response.getEmail());
        assertEquals(Status.AKTIF, response.getStatus());
    }
}
