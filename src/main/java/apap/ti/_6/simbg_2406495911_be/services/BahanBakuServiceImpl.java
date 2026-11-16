package apap.ti._6.simbg_2406495911_be.services;

import apap.ti._6.simbg_2406495911_be.exceptions.bahanbaku.BahanBakuNotFoundException;
import apap.ti._6.simbg_2406495911_be.models.BahanBaku;
import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.repositories.BahanBakuRepository;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class BahanBakuServiceImpl implements BahanBakuService {
    private final BahanBakuRepository bahanBakuRepository;

    public BahanBakuServiceImpl(BahanBakuRepository bahanBakuRepository) {
        this.bahanBakuRepository = bahanBakuRepository;
    }

    public List<BahanBaku> findAll(Status status) {
        return this.bahanBakuRepository.findAll().stream()
                .filter(bahan -> status == null || bahan.getStatus() == status)
                .toList();
    }

    public BahanBaku findById(String id) {
        return this.bahanBakuRepository
                .findById(id)
                .orElseThrow(() -> new BahanBakuNotFoundException(id));
    }
}
