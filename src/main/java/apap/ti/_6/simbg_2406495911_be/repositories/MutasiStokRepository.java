package apap.ti._6.simbg_2406495911_be.repositories;

import apap.ti._6.simbg_2406495911_be.models.MutasiStok;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MutasiStokRepository
        extends JpaRepository<MutasiStok, String>, MutasiStokInsertRepository {
    public List<MutasiStok> findAllByBatchPersediaanIdIn(List<String> batchIds);

    public List<MutasiStok> findAllByBatchPersediaan_DapurId(String dapurId);
}
