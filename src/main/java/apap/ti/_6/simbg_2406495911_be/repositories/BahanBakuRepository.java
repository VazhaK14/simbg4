package apap.ti._6.simbg_2406495911_be.repositories;

import apap.ti._6.simbg_2406495911_be.models.BahanBaku;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BahanBakuRepository extends JpaRepository<BahanBaku, String> {

    public long count();

    public List<BahanBaku> findAll();

    public Optional<BahanBaku> findTopByOrderByIdDesc();
}
