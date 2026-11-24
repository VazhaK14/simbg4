package apap.ti._6.simbg_2406495911_be.repositories;

import apap.ti._6.simbg_2406495911_be.models.DetailPesananPembelian;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DetailPesananPembelianRepository
        extends JpaRepository<DetailPesananPembelian, String> {

    public long count();

    public List<DetailPesananPembelian> findAllByPesananId(String pesananId);

    @EntityGraph(attributePaths = "bahanBaku")
    List<DetailPesananPembelian> findAllByPesananIdInOrderByIdAsc(List<String> pesananIds);

    public Optional<DetailPesananPembelian> findTopByOrderByIdDesc();
}
