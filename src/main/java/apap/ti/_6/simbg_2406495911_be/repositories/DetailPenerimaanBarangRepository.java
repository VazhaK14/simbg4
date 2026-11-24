package apap.ti._6.simbg_2406495911_be.repositories;

import apap.ti._6.simbg_2406495911_be.models.DetailPenerimaanBarang;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface DetailPenerimaanBarangRepository
        extends JpaRepository<DetailPenerimaanBarang, String> {

    public long count();

    public List<DetailPenerimaanBarang> findAllByPenerimaanId(String penerimaanId);

    List<DetailPenerimaanBarang> findAllByDetailPesananIdIn(List<String> detailPesananIds);

    public List<DetailPenerimaanBarang> findAllByDetailPesananId(String detailPesananId);

    public long countByPenerimaanIdAndJumlahDiterimaGreaterThan(String penerimaanId, double jumlah);

    public default BigDecimal sumJumlahDiterima(String detailPesananId) {
        return findAllByDetailPesananId(detailPesananId).stream()
                .map(detail -> BigDecimal.valueOf(detail.getJumlahDiterima()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Optional<DetailPenerimaanBarang> findTopByOrderByIdDesc();
}
