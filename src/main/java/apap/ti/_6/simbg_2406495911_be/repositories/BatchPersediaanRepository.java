package apap.ti._6.simbg_2406495911_be.repositories;

import apap.ti._6.simbg_2406495911_be.enums.batchpersediaan.StatusMasaSimpan;
import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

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
}
