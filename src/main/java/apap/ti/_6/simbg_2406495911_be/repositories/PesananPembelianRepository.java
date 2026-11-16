package apap.ti._6.simbg_2406495911_be.repositories;

import apap.ti._6.simbg_2406495911_be.models.PesananPembelian;
import apap.ti._6.simbg_2406495911_be.enums.pesananpembelian.StatusPesanan;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PesananPembelianRepository extends JpaRepository<PesananPembelian, String> {

    public long count();

    public List<PesananPembelian> findAll();

    public List<PesananPembelian> findAllByPemasokId(String pemasokId);

    public Optional<PesananPembelian> findTopByOrderByIdDesc();

    public long countByStatusIn(List<StatusPesanan> status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM PesananPembelian p WHERE p.id = :id")
    public Optional<PesananPembelian> findByIdForUpdate(@Param("id") String id);
}
