package apap.ti._6.simbg_2406495911_be.repositories;

import apap.ti._6.simbg_2406495911_be.models.DetailPemakaianBahan;
import apap.ti._6.simbg_2406495911_be.models.PemakaianBahan;

import java.util.List;

public interface PemakaianBahanInsertRepository {
    void insertDraft(PemakaianBahan pemakaian, List<DetailPemakaianBahan> detail);
}
