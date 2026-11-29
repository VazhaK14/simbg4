package apap.ti._6.simbg_2406495911_be.repositories;

import apap.ti._6.simbg_2406495911_be.enums.batchpersediaan.StatusMasaSimpan;
import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface BatchPersediaanRepository extends JpaRepository<BatchPersediaan, String> {
    String BATCH_LAYAK = """
            SELECT batch FROM BatchPersediaan batch
            WHERE batch.dapur.id = :dapurId AND batch.bahanBaku.id IN :bahanIds
                AND batch.statusMasaSimpan IN (AMAN, MENDEKATI_KADALUWARSA)
                AND batch.stokTersedia > 0 AND batch.tanggalKadaluarsa > :today
            ORDER BY batch.tanggalKadaluarsa, batch.tanggalMasuk, batch.id
            """;

    @Query(BATCH_LAYAK)
    List<BatchPersediaan> findBatchLayak(
            @Param("dapurId") String dapurId, @Param("bahanIds") Collection<String> bahanIds,
            @Param("today") LocalDate today);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(BATCH_LAYAK)
    List<BatchPersediaan> findBatchLayakForUpdate(
            @Param("dapurId") String dapurId, @Param("bahanIds") Collection<String> bahanIds,
            @Param("today") LocalDate today);

    public List<BatchPersediaan> findAllByDapurId(String dapurId);

    public List<BatchPersediaan> findAllByDapurIdAndBahanBakuId(String dapurId, String bahanBakuId);

    @Modifying
    @Query("""
            UPDATE BatchPersediaan b
            SET b.statusMasaSimpan = CASE
                WHEN b.stokTersedia <= 0 THEN :habis
                WHEN b.tanggalKadaluarsa <= :today THEN :kedaluwarsa
                WHEN b.tanggalKadaluarsa <= :threshold THEN :mendekati
                ELSE :aman
            END
            """)
    public void updateStatusMasaSimpan(
            @Param("today") LocalDate today, @Param("threshold") LocalDate threshold,
            @Param("habis") StatusMasaSimpan habis, @Param("kedaluwarsa") StatusMasaSimpan kedaluwarsa,
            @Param("mendekati") StatusMasaSimpan mendekati, @Param("aman") StatusMasaSimpan aman);

    public Optional<BatchPersediaan> findByIdAndStatusMasaSimpan(
            String id, StatusMasaSimpan statusMasaSimpan);

    public Optional<BatchPersediaan> findByDetailPenerimaanBarangId(String detailPenerimaanId);

    public Optional<BatchPersediaan> findTopByOrderByIdDesc();

    public long countByStatusMasaSimpanAndStokTersediaGreaterThan(
            StatusMasaSimpan statusMasaSimpan, double stokTersedia);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM BatchPersediaan b WHERE b.id = :id")
    public Optional<BatchPersediaan> findByIdForUpdate(@Param("id") String id);

    @EntityGraph(attributePaths = {"dapur", "bahanBaku"})
    @Query("""
            SELECT b FROM BatchPersediaan b
            WHERE (CAST(:dapurId AS String) IS NULL OR b.dapur.id = :dapurId)
              AND b.stokTersedia > 0
            ORDER BY b.tanggalKadaluarsa, b.id
            """)
    Page<BatchPersediaan> findMasaSimpanPage(
            @Param("dapurId") String dapurId,
            Pageable pageable);

    // Sum decimal quantities before comparing with the minimum, as in the legacy stock summary.
    String SUMMARY_GROUPS = """
            SELECT MIN(batch.id) AS id, batch.dapur_id AS "dapurId", dapur.nama AS "namaDapur",
                bahan.id AS "bahanBakuId", bahan.nama AS "namaBahan", bahan.kategori, bahan.satuan,
                bahan.stok_minimum AS "stokMinimum",
                SUM(CASE WHEN batch.stok_tersedia > 0 AND batch.tanggal_kadaluarsa > :today
                    THEN CAST(CAST(batch.stok_tersedia AS varchar) AS numeric) ELSE 0 END) AS "totalStokTersedia"
            FROM batch_persediaan batch
            JOIN dapur ON dapur.id = batch.dapur_id
            JOIN bahan_baku bahan ON bahan.id = batch.bahan_baku_id
            WHERE (CAST(:dapurId AS varchar) IS NULL OR batch.dapur_id = :dapurId)
                AND (CAST(:kategori AS varchar) IS NULL OR LOWER(bahan.kategori) = :kategori)
            GROUP BY batch.dapur_id, dapur.nama, bahan.id, bahan.nama, bahan.kategori, bahan.satuan, bahan.stok_minimum
            """;
    String STOCK_CONDITION = """
            CASE WHEN stok."totalStokTersedia" > CAST(CAST(stok."stokMinimum" AS varchar) AS numeric)
                 THEN 'AMAN' ELSE 'STOK_RENDAH' END
            """;
    String SUMMARY_ROWS = " FROM (" + SUMMARY_GROUPS + ") stok WHERE (CAST(:kondisi AS varchar) IS NULL OR "
            + STOCK_CONDITION + " = :kondisi)";

    @Query(value = "SELECT stok.*, " + STOCK_CONDITION + " AS \"kondisiStok\"" + SUMMARY_ROWS
            + " ORDER BY stok.\"dapurId\", stok.\"bahanBakuId\"",
            countQuery = "SELECT COUNT(*)" + SUMMARY_ROWS, nativeQuery = true)
    Page<StokRingkasan> findSummaryPage(
            @Param("dapurId") String dapurId, @Param("kategori") String kategori,
            @Param("kondisi") String kondisi, @Param("today") LocalDate today, Pageable pageable);

    interface StokRingkasan {
        String getId();
        String getDapurId();
        String getNamaDapur();
        String getBahanBakuId();
        String getNamaBahan();
        String getKategori();
        String getSatuan();
        double getStokMinimum();
        BigDecimal getTotalStokTersedia();
        String getKondisiStok();
    }

    @Query("""
            SELECT DISTINCT batch.dapur.id AS id, batch.dapur.nama AS nama
            FROM BatchPersediaan batch
            WHERE (CAST(:dapurId AS String) IS NULL OR batch.dapur.id = :dapurId)
            ORDER BY batch.dapur.id
            """)
    List<DapurOption> findDapurOptions(@Param("dapurId") String dapurId);

    interface DapurOption {
        String getId();
        String getNama();
    }

    @Query("""
            SELECT DISTINCT batch.bahanBaku.kategori
            FROM BatchPersediaan batch
            WHERE (CAST(:dapurId AS String) IS NULL OR batch.dapur.id = :dapurId)
            ORDER BY batch.bahanBaku.kategori
            """)
    List<String> findCategoryOptions(@Param("dapurId") String dapurId);
}
