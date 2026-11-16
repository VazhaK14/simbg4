package apap.ti._6.simbg_2406495911_be.repositories;

import apap.ti._6.simbg_2406495911_be.models.Dapur;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DapurRepository extends JpaRepository<Dapur, String> {

    public long count();

    public List<Dapur> findAll();

    public Optional<Dapur> findTopByOrderByIdDesc();
}
