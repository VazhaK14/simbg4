package apap.ti._6.simbg_2406495911_be.repositories;

import apap.ti._6.simbg_2406495911_be.models.MutasiStok;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface MutasiStokRepository
        extends Repository<MutasiStok, String>, MutasiStokInsertRepository {
    List<MutasiStok> findAll();

    Optional<MutasiStok> findById(String id);

    long count();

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
