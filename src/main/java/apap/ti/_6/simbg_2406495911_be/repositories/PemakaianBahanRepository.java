package apap.ti._6.simbg_2406495911_be.repositories;

import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;
import apap.ti._6.simbg_2406495911_be.models.PemakaianBahan;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Set;

@Repository
public interface PemakaianBahanRepository
        extends JpaRepository<PemakaianBahan, String>, PemakaianBahanInsertRepository {
    boolean existsByDapurIdAndMenuSiklusIdAndStatusNot(
            String dapurId, String menuSiklusId, StatusPemakaian status);

    @Query(
            """
            SELECT DISTINCT pemakaian.menuSiklusId FROM PemakaianBahan pemakaian
            WHERE pemakaian.dapur.id = :dapurId
                AND pemakaian.menuSiklusId IN :menuSiklusIds
                AND pemakaian.status <> :status
            """)
    Set<String> findMenuSiklusIdsWithStatusOtherThan(
            @Param("dapurId") String dapurId,
            @Param("menuSiklusIds") Collection<String> menuSiklusIds,
            @Param("status") StatusPemakaian status);
}
