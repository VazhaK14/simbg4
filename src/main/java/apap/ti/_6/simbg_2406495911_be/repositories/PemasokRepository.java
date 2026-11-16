package apap.ti._6.simbg_2406495911_be.repositories;

import apap.ti._6.simbg_2406495911_be.models.Pemasok;
import apap.ti._6.simbg_2406495911_be.enums.Status;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PemasokRepository extends JpaRepository<Pemasok, String> {

    public long count();

    public List<Pemasok> findAll();

    public Optional<Pemasok> findById(String id);

    public Optional<Pemasok> findTopByOrderByIdDesc();

    public long countByStatus(Status status);
}
