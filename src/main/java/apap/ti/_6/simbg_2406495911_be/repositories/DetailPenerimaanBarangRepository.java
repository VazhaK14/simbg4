package apap.ti._6.simbg_2406495911_be.repositories;

import apap.ti._6.simbg_2406495911_be.models.DetailPenerimaanBarang;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DetailPenerimaanBarangRepository
        extends JpaRepository<DetailPenerimaanBarang, String> {

    public long count();

    public List<DetailPenerimaanBarang> findAllByPenerimaanId(String penerimaanId);

    public List<DetailPenerimaanBarang> findAllByDetailPesananPesananId(String pesananId);

    public List<DetailPenerimaanBarang> findAllByDetailPesananId(String detailPesananId);

    public Optional<DetailPenerimaanBarang> findTopByOrderByIdDesc();
}
