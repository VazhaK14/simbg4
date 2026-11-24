package apap.ti._6.simbg_2406495911_be.services.pesananpembelian;

import apap.ti._6.simbg_2406495911_be.dto.responses.internal.PesananSelesaiResponse;

import java.time.LocalDate;
import java.util.List;

public interface PesananInternalService {
    List<PesananSelesaiResponse> findAll(
            String dapurId, LocalDate tanggalMulai, LocalDate tanggalSelesai);

    PesananSelesaiResponse findById(String id);
}
