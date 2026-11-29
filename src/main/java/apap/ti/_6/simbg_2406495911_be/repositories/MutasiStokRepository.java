package apap.ti._6.simbg_2406495911_be.repositories;

import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Alasan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Jenis;
import apap.ti._6.simbg_2406495911_be.models.MutasiStok;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

    @EntityGraph(attributePaths = {"batchPersediaan", "batchPersediaan.bahanBaku", "batchPersediaan.dapur"})
    @Query("""
            SELECT m FROM MutasiStok m JOIN m.batchPersediaan batch
            WHERE (CAST(:dapurId AS String) IS NULL OR batch.dapur.id = :dapurId)
              AND (CAST(:bahanBakuId AS String) IS NULL OR batch.bahanBaku.id = :bahanBakuId)
              AND (:jenis IS NULL OR m.jenis = :jenis)
              AND (:alasan IS NULL OR m.alasan = :alasan)
            ORDER BY m.tanggalMutasi DESC, m.id DESC
            """)
    Page<MutasiStok> findPage(
            @Param("dapurId") String dapurId,
            @Param("bahanBakuId") String bahanBakuId,
            @Param("jenis") Jenis jenis,
            @Param("alasan") Alasan alasan,
            Pageable pageable);
}
