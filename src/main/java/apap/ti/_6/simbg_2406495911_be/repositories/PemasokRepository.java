package apap.ti._6.simbg_2406495911_be.repositories;

import apap.ti._6.simbg_2406495911_be.models.Pemasok;
import apap.ti._6.simbg_2406495911_be.enums.Status;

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
public interface PemasokRepository extends JpaRepository<Pemasok, String> {

    public long count();

    public List<Pemasok> findAll();

    public Optional<Pemasok> findById(String id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Pemasok p WHERE p.id = :id")
    public Optional<Pemasok> findByIdForUpdate(@Param("id") String id);

    public Optional<Pemasok> findTopByOrderByIdDesc();

    public long countByStatus(Status status);

    @Query("""
            SELECT p FROM Pemasok p
            WHERE (:status IS NULL OR p.status = :status)
              AND (:search = '' OR LOCATE(:search, LOWER(p.nama)) > 0)
            ORDER BY p.id
            """)
    Page<Pemasok> findPage(
            @Param("search") String search,
            @Param("status") Status status,
            Pageable pageable);
}
