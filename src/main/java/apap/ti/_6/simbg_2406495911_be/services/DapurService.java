package apap.ti._6.simbg_2406495911_be.services;

import apap.ti._6.simbg_2406495911_be.dto.responses.sinkronisasi.SinkronisasiResponse;
import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.enums.Status;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface DapurService {
    public List<Dapur> findAll(Status status);

    public Dapur findById(String id);

    SinkronisasiResponse sinkronisasi();

    Page<Dapur> findPage(Status status, Pageable pageable);
}
