package apap.ti._6.simbg_2406495911_be.services.pesananpembelian;

import apap.ti._6.simbg_2406495911_be.dto.requests.pesananpembelian.CreatePesananRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.pesananpembelian.UpdatePesananRequest;
import apap.ti._6.simbg_2406495911_be.dto.responses.pesananpembelian.PesananDetailResponse;
import apap.ti._6.simbg_2406495911_be.enums.pesananpembelian.StatusPesanan;
import apap.ti._6.simbg_2406495911_be.models.PesananPembelian;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface PesananPembelianService {
    public List<PesananPembelian> findAll(
            String search,
            StatusPesanan status,
            String dapurId,
            String pemasokId,
            LocalDate tanggalMulai,
            LocalDate tanggalSelesai);

    public List<PesananPembelian> findAllByPemasokId(String pemasokId);

    public PesananPembelian findById(String id);

    public PesananDetailResponse getDetailPesanan(String id);

    public PesananPembelian createPesanan(CreatePesananRequest request);

    public void updatePesanan(UpdatePesananRequest request, String id);

    public void deletePesanan(String id);

    public void closePesanan(String id);

    Page<PesananPembelian> findPage(String search, StatusPesanan status, String dapurId, String pemasokId, LocalDate tanggalMulai, LocalDate tanggalSelesai, Pageable pageable);
}
