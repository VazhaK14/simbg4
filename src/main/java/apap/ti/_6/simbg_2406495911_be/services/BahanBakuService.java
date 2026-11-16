package apap.ti._6.simbg_2406495911_be.services;

import apap.ti._6.simbg_2406495911_be.models.BahanBaku;
import apap.ti._6.simbg_2406495911_be.enums.Status;

import java.util.List;

public interface BahanBakuService {
    public List<BahanBaku> findAll(Status status);

    public BahanBaku findById(String id);
}
