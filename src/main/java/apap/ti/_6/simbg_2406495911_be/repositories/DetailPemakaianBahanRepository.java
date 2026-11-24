package apap.ti._6.simbg_2406495911_be.repositories;

import apap.ti._6.simbg_2406495911_be.models.DetailPemakaianBahan;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DetailPemakaianBahanRepository
        extends JpaRepository<DetailPemakaianBahan, String> {
    @EntityGraph(attributePaths = "bahanBaku")
    List<DetailPemakaianBahan> findAllByPemakaianBahanIdOrderByCreatedAtAscIdAsc(
            String pemakaianId);

    boolean existsByIdAndPemakaianBahanDapurIdAndBahanBakuId(
            String id, String dapurId, String bahanBakuId);
}
