package apap.ti._6.simbg_2406495911_be.repositories;

import apap.ti._6.simbg_2406495911_be.models.DetailPemakaianBahan;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface DetailPemakaianBahanRepository
        extends JpaRepository<DetailPemakaianBahan, String> {
    @EntityGraph(attributePaths = "bahanBaku")
    List<DetailPemakaianBahan> findAllByPemakaianBahanIdOrderByCreatedAtAscIdAsc(
            String pemakaianId);

    interface ReferensiPemakaian {
        String getDetailId();
        String getPemakaianId();
        String getDapurId();
        String getBahanId();
    }

    @Query("""
            SELECT detail.id AS detailId, pemakaian.id AS pemakaianId,
                   pemakaian.dapur.id AS dapurId, detail.bahanBaku.id AS bahanId
            FROM DetailPemakaianBahan detail
            JOIN detail.pemakaianBahan pemakaian
            WHERE detail.id IN :detailIds
            """)
    List<ReferensiPemakaian> findReferensiPemakaian(@Param("detailIds") Collection<String> detailIds);

    boolean existsByIdAndPemakaianBahanDapurIdAndBahanBakuId(
            String id, String dapurId, String bahanBakuId);
}
