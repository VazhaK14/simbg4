package apap.ti._6.simbg_2406495911_be.repositories;

import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.models.Dapur;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DapurRepository extends JpaRepository<Dapur, String> {

    public long count();

    public List<Dapur> findAll();

    List<Dapur> findAllByDireplikasiSimbg3TrueOrderByIdAsc();

    Optional<Dapur> findByIdAndDireplikasiSimbg3True(String id);

    public Optional<Dapur> findTopByOrderByIdDesc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT dapur FROM Dapur dapur WHERE dapur.id = :id")
    Optional<Dapur> findByIdForUpdate(@Param("id") String id);

    @Query("""
            SELECT d FROM Dapur d
            WHERE d.direplikasiSimbg3 = true
              AND (CAST(:dapurId AS String) IS NULL OR d.id = :dapurId)
              AND (:status IS NULL OR d.status = :status)
            ORDER BY d.id
            """)
    Page<Dapur> findPage(
            @Param("dapurId") String dapurId,
            @Param("status") Status status,
            Pageable pageable);
}
