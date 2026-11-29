package apap.ti._6.simbg_2406495911_be.repositories;

import apap.ti._6.simbg_2406495911_be.models.BahanBaku;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BahanBakuRepository extends JpaRepository<BahanBaku, String>, JpaSpecificationExecutor<BahanBaku> {

    public long count();

    public List<BahanBaku> findAll();

    public Optional<BahanBaku> findTopByOrderByIdDesc();

    @Query("""
            SELECT bahan FROM BahanBaku bahan
            WHERE bahan.updatedAtMbg1 IS NOT NULL
            ORDER BY bahan.updatedAtMbg1 DESC, bahan.updatedAtMbg1NanoRemainder DESC NULLS LAST
            LIMIT 1
            """)
    Optional<BahanBaku> findBahanTerakhirDisinkron();

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE BahanBaku bahan SET bahan.stokMinimum = :stokMinimum WHERE bahan.id = :id")
    int updateStokMinimum(@Param("id") String id, @Param("stokMinimum") double stokMinimum);

    @Query("""
            SELECT DISTINCT b.kategori FROM BahanBaku b
            WHERE b.updatedAtMbg1 IS NOT NULL
            ORDER BY b.kategori
            """)
    List<String> findCategories();
}
