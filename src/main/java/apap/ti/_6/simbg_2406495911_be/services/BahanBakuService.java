package apap.ti._6.simbg_2406495911_be.services;

import apap.ti._6.simbg_2406495911_be.dto.responses.sinkronisasi.SinkronisasiResponse;
import apap.ti._6.simbg_2406495911_be.models.BahanBaku;
import apap.ti._6.simbg_2406495911_be.enums.Status;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface BahanBakuService {
    List<BahanBaku> findAll(String kategori, Status status);

    public BahanBaku findById(String id);

    BahanBaku updateStokMinimum(String id, double stokMinimum);

    SinkronisasiResponse sinkronisasi(boolean penuh);

    Page<BahanBaku> findPage(String kategori, Status status, Pageable pageable);
    List<String> findCategories();
}
