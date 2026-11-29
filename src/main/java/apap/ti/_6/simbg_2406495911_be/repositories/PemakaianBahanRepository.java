package apap.ti._6.simbg_2406495911_be.repositories;

import apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian.PemakaianBahanSummaryResponse;
import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;
import apap.ti._6.simbg_2406495911_be.models.PemakaianBahan;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface PemakaianBahanRepository
        extends JpaRepository<PemakaianBahan, String>, PemakaianBahanInsertRepository {
    long countByStatus(StatusPemakaian status);

    long countByDapurIdAndStatus(String dapurId, StatusPemakaian status);

    boolean existsByDapurIdAndMenuSiklusIdAndStatusNot(
            String dapurId, String menuSiklusId, StatusPemakaian status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT pemakaian FROM PemakaianBahan pemakaian WHERE pemakaian.id = :id")
    Optional<PemakaianBahan> findByIdForUpdate(@Param("id") String id);

    String SUMMARIES = """
            SELECT new apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian.PemakaianBahanSummaryResponse(
                pemakaian.id, dapur.nama, pemakaian.namaMenu, pemakaian.tanggalProduksi,
                pemakaian.jumlahPorsi, pemakaian.status, pemakaian.namaPembuat)
            FROM PemakaianBahan pemakaian JOIN pemakaian.dapur dapur
            WHERE (:dapurId IS NULL OR dapur.id = :dapurId)
                AND (:status IS NULL OR pemakaian.status = :status)
                AND (CAST(:tanggalMulai AS LocalDate) IS NULL OR pemakaian.tanggalProduksi >= :tanggalMulai)
                AND (CAST(:tanggalSelesai AS LocalDate) IS NULL OR pemakaian.tanggalProduksi <= :tanggalSelesai)
            ORDER BY pemakaian.tanggalProduksi DESC NULLS LAST, pemakaian.createdAt DESC, pemakaian.id DESC
            """;

    @Query(SUMMARIES)
    List<PemakaianBahanSummaryResponse> findSummaries(
            @Param("dapurId") String dapurId,
            @Param("status") StatusPemakaian status,
            @Param("tanggalMulai") LocalDate tanggalMulai,
            @Param("tanggalSelesai") LocalDate tanggalSelesai);

    @Query(SUMMARIES)
    Page<PemakaianBahanSummaryResponse> findSummaries(
            @Param("dapurId") String dapurId,
            @Param("status") StatusPemakaian status,
            @Param("tanggalMulai") LocalDate tanggalMulai,
            @Param("tanggalSelesai") LocalDate tanggalSelesai,
            Pageable pageable);

    @Query(
            """
            SELECT DISTINCT pemakaian.menuSiklusId FROM PemakaianBahan pemakaian
            WHERE pemakaian.dapur.id = :dapurId
                AND pemakaian.menuSiklusId IN :menuSiklusIds
                AND pemakaian.status <> :status
            """)
    Set<String> findMenuSiklusIdsWithStatusOtherThan(
            @Param("dapurId") String dapurId,
            @Param("menuSiklusIds") Collection<String> menuSiklusIds,
            @Param("status") StatusPemakaian status);
}
