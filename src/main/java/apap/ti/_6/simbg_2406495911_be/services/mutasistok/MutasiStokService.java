package apap.ti._6.simbg_2406495911_be.services.mutasistok;

import apap.ti._6.simbg_2406495911_be.dto.requests.mutasistok.CreatePenyesuaianStokRequest;
import apap.ti._6.simbg_2406495911_be.models.MutasiStok;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Alasan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Jenis;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface MutasiStokService {
    public default List<MutasiStok> findAll() {
        return findAll(null, null, null, null);
    }

    public List<MutasiStok> findAll(String dapurId, String bahanBakuId, Jenis jenis, Alasan alasan);

    public MutasiStok findById(String id);

    public MutasiStok createPenyesuaianStok(CreatePenyesuaianStokRequest request);

    public MutasiStok createMutasiStok(
            String batchId,
            Jenis jenis,
            double jumlah,
            Alasan alasan,
            String referensiId,
            String keterangan);

    Page<MutasiStok> findPage(String dapurId, String bahanBakuId, Jenis jenis, Alasan alasan, Pageable pageable);
}
