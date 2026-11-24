package apap.ti._6.simbg_2406495911_be.repositories;

import apap.ti._6.simbg_2406495911_be.models.MutasiStok;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface MutasiStokRepository
        extends JpaRepository<MutasiStok, String>, MutasiStokInsertRepository {
    public List<MutasiStok> findAllByBatchPersediaanIdIn(List<String> batchIds);

    public List<MutasiStok> findAllByBatchPersediaan_DapurId(String dapurId);

    @EntityGraph(attributePaths = {"batchPersediaan", "batchPersediaan.bahanBaku", "batchPersediaan.dapur"})
    @Query("""
            SELECT mutasi FROM MutasiStok mutasi
            WHERE mutasi.batchPersediaan.dapur.id = :dapurId
                AND mutasi.referensiId IN :referensiIds
                AND mutasi.alasan = PEMAKAIAN AND mutasi.jenis = KELUAR
            ORDER BY mutasi.tanggalMutasi, mutasi.id
            """)
    List<MutasiStok> findRiwayatPemakaian(
            @Param("dapurId") String dapurId, @Param("referensiIds") Collection<String> referensiIds);
}
