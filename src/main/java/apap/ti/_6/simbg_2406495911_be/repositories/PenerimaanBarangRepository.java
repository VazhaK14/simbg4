package apap.ti._6.simbg_2406495911_be.repositories;

import apap.ti._6.simbg_2406495911_be.models.PenerimaanBarang;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PenerimaanBarangRepository extends JpaRepository<PenerimaanBarang, String> {

    public long count();

    public List<PenerimaanBarang> findAll();

    public List<PenerimaanBarang> findAllByPesanan_DapurId(String dapurId);

    public List<PenerimaanBarang> findAllByPesananId(String pesananId);

    public boolean existsByPesananId(String pesananId);

    public Optional<PenerimaanBarang> findById(String id);

    public Optional<PenerimaanBarang> findTopByOrderByIdDesc();

    @Query(
            """
            SELECT COUNT(penerimaan) FROM PenerimaanBarang penerimaan
            WHERE penerimaan.tanggalTerima >= :start AND penerimaan.tanggalTerima < :end
                AND (:dapurId IS NULL OR penerimaan.pesanan.dapur.id = :dapurId)
            """)
    long countByTanggalTerima(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            @Param("dapurId") String dapurId);

    @EntityGraph(attributePaths = {"pesanan", "pesanan.dapur", "pesanan.pemasok"})
    @Query("""
            SELECT p FROM PenerimaanBarang p JOIN p.pesanan pesanan
            WHERE (CAST(:dapurId AS String) IS NULL OR pesanan.dapur.id = :dapurId)
              AND (CAST(:pemasokId AS String) IS NULL OR pesanan.pemasok.id = :pemasokId)
              AND (CAST(:awal AS LocalDateTime) IS NULL OR p.tanggalTerima >= :awal)
              AND (CAST(:akhir AS LocalDateTime) IS NULL OR p.tanggalTerima < :akhir)
            ORDER BY p.tanggalTerima DESC, p.id DESC
            """)
    Page<PenerimaanBarang> findPage(
            @Param("dapurId") String dapurId,
            @Param("pemasokId") String pemasokId,
            @Param("awal") LocalDateTime awal,
            @Param("akhir") LocalDateTime akhir,
            Pageable pageable);
}
