package apap.ti._6.simbg_2406495911_be.services;

import apap.ti._6.simbg_2406495911_be.dto.requests.penerimaanbarang.CatatPenerimaanRequest;
import apap.ti._6.simbg_2406495911_be.dto.responses.penerimaanbarang.PenerimaanBarangResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.penerimaanbarang.PenerimaanDetailResponse;
import apap.ti._6.simbg_2406495911_be.models.PenerimaanBarang;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface PenerimaanBarangService {
    public List<PenerimaanBarangResponse> findAll(
            String pemasokId, String dapurId, LocalDate tanggalMulai, LocalDate tanggalSelesai);

    public List<PenerimaanBarangResponse> findAllByPesananId(String pesananId);

    public PenerimaanBarang findById(String id);

    public PenerimaanDetailResponse getDetail(String id);

    public PenerimaanBarangResponse catatPenerimaan(CatatPenerimaanRequest request);

    Page<PenerimaanBarangResponse> findPage(String pemasokId, String dapurId, LocalDate tanggalMulai, LocalDate tanggalSelesai, Pageable pageable);
}
