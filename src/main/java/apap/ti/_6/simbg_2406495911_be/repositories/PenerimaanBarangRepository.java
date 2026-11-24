package apap.ti._6.simbg_2406495911_be.repositories;

import apap.ti._6.simbg_2406495911_be.models.PenerimaanBarang;

import org.springframework.data.jpa.repository.JpaRepository;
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

    public long countByTanggalTerimaBetween(LocalDateTime start, LocalDateTime end);

    public long countByPesanan_DapurIdAndTanggalTerimaBetween(
            String dapurId, LocalDateTime start, LocalDateTime end);
}
