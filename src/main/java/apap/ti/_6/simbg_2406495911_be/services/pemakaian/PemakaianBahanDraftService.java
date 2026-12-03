package apap.ti._6.simbg_2406495911_be.services.pemakaian;

import apap.ti._6.simbg_2406495911_be.dto.integration.simbg1.KebutuhanBahanMenu;
import apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian.PemakaianBahanResponse;

import java.time.LocalDate;

public interface PemakaianBahanDraftService {
    PemakaianBahanResponse create(
            String dapurId,
            KebutuhanBahanMenu menu,
            LocalDate tanggalProduksi,
            int jumlahPorsi,
            String dibuatOleh,
            String namaPembuat);
}
