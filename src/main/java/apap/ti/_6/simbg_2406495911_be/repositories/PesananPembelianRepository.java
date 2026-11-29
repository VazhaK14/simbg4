package apap.ti._6.simbg_2406495911_be.repositories;

import apap.ti._6.simbg_2406495911_be.models.PesananPembelian;
import apap.ti._6.simbg_2406495911_be.enums.pesananpembelian.StatusPesanan;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PesananPembelianRepository extends JpaRepository<PesananPembelian, String> {

    public long count();

    public List<PesananPembelian> findAll();

    public List<PesananPembelian> findAllByPemasokId(String pemasokId);

    public List<PesananPembelian> findAllByDapurId(String dapurId);

    @EntityGraph(attributePaths = "pemasok")
    @Query("""
            SELECT p FROM PesananPembelian p
            WHERE p.status IN :statuses
              AND (CAST(:dapurId AS String) IS NULL OR p.dapur.id = :dapurId)
              AND (CAST(:tanggalMulai AS LocalDate) IS NULL OR p.tanggalPesan >= :tanggalMulai)
              AND (CAST(:tanggalSelesai AS LocalDate) IS NULL OR p.tanggalPesan <= :tanggalSelesai)
            ORDER BY p.tanggalPesan DESC, p.id DESC
            """)
    List<PesananPembelian> findPesananInternal(
            @Param("statuses") List<StatusPesanan> statuses,
            @Param("dapurId") String dapurId,
            @Param("tanggalMulai") LocalDate tanggalMulai,
            @Param("tanggalSelesai") LocalDate tanggalSelesai);

    @EntityGraph(attributePaths = "pemasok")
    Optional<PesananPembelian> findByIdAndStatusIn(String id, List<StatusPesanan> statuses);

    public List<PesananPembelian> findAllByPemasokIdAndDapurId(String pemasokId, String dapurId);

    public Optional<PesananPembelian> findTopByOrderByIdDesc();

    public long countByStatusIn(List<StatusPesanan> status);

    public long countByDapurIdAndStatusIn(String dapurId, List<StatusPesanan> status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM PesananPembelian p WHERE p.id = :id")
    public Optional<PesananPembelian> findByIdForUpdate(@Param("id") String id);

    @EntityGraph(attributePaths = {"pemasok", "dapur"})
    @Query("""
            SELECT p FROM PesananPembelian p JOIN p.pemasok pemasok
            WHERE (CAST(:dapurId AS String) IS NULL OR p.dapur.id = :dapurId)
              AND (CAST(:pemasokId AS String) IS NULL OR pemasok.id = :pemasokId)
              AND (:status IS NULL OR p.status = :status)
              AND (CAST(:tanggalMulai AS LocalDate) IS NULL OR p.tanggalPesan >= :tanggalMulai)
              AND (CAST(:tanggalSelesai AS LocalDate) IS NULL OR p.tanggalPesan <= :tanggalSelesai)
              AND (:search = '' OR LOCATE(:search, LOWER(p.id)) > 0 OR LOCATE(:search, LOWER(pemasok.nama)) > 0)
            ORDER BY p.tanggalPesan DESC, p.id DESC
            """)
    Page<PesananPembelian> findPage(
            @Param("search") String search,
            @Param("status") StatusPesanan status,
            @Param("dapurId") String dapurId,
            @Param("pemasokId") String pemasokId,
            @Param("tanggalMulai") LocalDate tanggalMulai,
            @Param("tanggalSelesai") LocalDate tanggalSelesai,
            Pageable pageable);
}
