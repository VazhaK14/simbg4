package apap.ti._6.simbg_2406495911_be.repositories;

import apap.ti._6.simbg_2406495911_be.enums.TipeModel;
import apap.ti._6.simbg_2406495911_be.models.DetailPemakaianBahan;
import apap.ti._6.simbg_2406495911_be.models.PemakaianBahan;
import apap.ti._6.simbg_2406495911_be.utils.IdFactory;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@DependsOn("initializePemakaianBahanSequences")
public class PemakaianBahanInsertRepositoryImpl implements PemakaianBahanInsertRepository {
    @PersistenceContext private EntityManager entityManager;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void insertDraft(PemakaianBahan pemakaian, List<DetailPemakaianBahan> detail) {
        pemakaian.setId(nextId(TipeModel.PEMAKAIAN_BAHAN, "pemakaian_bahan_id_seq"));
        entityManager.persist(pemakaian);
        for (DetailPemakaianBahan bahan : detail) {
            bahan.setId(nextId(TipeModel.DETAIL_PEMAKAIAN_BAHAN, "detail_pemakaian_bahan_id_seq"));
            entityManager.persist(bahan);
        }
    }

    private String nextId(TipeModel tipe, String sequence) {
        Number value =
                (Number)
                        entityManager
                                .createNativeQuery("SELECT nextval('" + sequence + "')")
                                .getSingleResult();
        return IdFactory.generateId(tipe, value.longValue());
    }
}
