package apap.ti._6.simbg_2406495911_be.services;

import apap.ti._6.simbg_2406495911_be.dto.requests.pemasok.CreatePemasokRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.pemasok.UpdatePemasokRequest;
import apap.ti._6.simbg_2406495911_be.dto.responses.pemasok.PemasokDetailResponse;
import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.models.Pemasok;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PemasokService {
    public List<Pemasok> findAll(String search, Status status);

    public Pemasok findById(String id);

    public Pemasok findByIdForUpdate(String id);

    public PemasokDetailResponse getDetail(String id);

    public Pemasok addPemasok(CreatePemasokRequest request);

    public void updatePemasok(UpdatePemasokRequest request, String id);

    public void deactivatePemasok(String id);

    Page<Pemasok> findPage(String search, Status status, Pageable pageable);
}
