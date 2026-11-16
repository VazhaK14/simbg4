package apap.ti._6.simbg_2406495911_be.services;

import apap.ti._6.simbg_2406495911_be.exceptions.dapur.DapurNotFoundException;
import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.repositories.DapurRepository;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class DapurServiceImpl implements DapurService {
    private final DapurRepository dapurRepository;

    public DapurServiceImpl(DapurRepository dapurRepository) {
        this.dapurRepository = dapurRepository;
    }

    public List<Dapur> findAll(Status status) {
        return this.dapurRepository.findAll().stream()
                .filter(dapur -> status == null || dapur.getStatus() == status)
                .toList();
    }

    public Dapur findById(String id) {
        return this.dapurRepository.findById(id).orElseThrow(() -> new DapurNotFoundException(id));
    }
}
