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
import java.util.List;
import java.util.Optional;

@Repository
public interface BatchPersediaanRepository extends JpaRepository<BatchPersediaan, String> {

    public List<BatchPersediaan> findAllByDapurId(String dapurId);

    public List<BatchPersediaan> findAllByDapurIdAndBahanBakuId(String dapurId, String bahanBakuId);

    @Modifying
    @Query(
            "UPDATE BatchPersediaan bp SET bp.statusMasaSimpan = 'KADALUWARSA' "
                    + "WHERE bp.statusMasaSimpan = 'AMAN' AND bp.tanggalKadaluarsa <= :now")
    public void perbaruiStatusKadaluarsa(@Param("now") LocalDate now);

    @Modifying
    @Query(
            "UPDATE BatchPersediaan bp SET bp.statusMasaSimpan = "
                    + "'MENDEKATI_KADALUWARSA' "
                    + "WHERE bp.stokTersedia > 0 "
                    + "AND bp.tanggalKadaluarsa > :startDate "
                    + "AND bp.tanggalKadaluarsa < :endDate")
    public void perbaruiStatusMendekatiKadaluwarsa(
            @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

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
