package apap.ti._6.simbg_2406495911_be.repositories;

import apap.ti._6.simbg_2406495911_be.enums.TipeModel;
import apap.ti._6.simbg_2406495911_be.models.MutasiStok;
import apap.ti._6.simbg_2406495911_be.utils.IdFactory;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Repository
@DependsOn("initializeMutasiStokSchema")
public class MutasiStokInsertRepositoryImpl implements MutasiStokInsertRepository {
    @PersistenceContext private EntityManager entityManager;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public MutasiStok insert(MutasiStok mutasi) {
        Number nextNumber = (Number) entityManager
                .createNativeQuery("SELECT nextval('mutasi_stok_id_seq')")
                .getSingleResult();
        mutasi.setId(IdFactory.generateId(TipeModel.MUTASI_STOK, nextNumber.longValue()));
        entityManager.persist(mutasi);
        return mutasi;
    }
}
