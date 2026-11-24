package apap.ti._6.simbg_2406495911_be.services.pemakaian;

import apap.ti._6.simbg_2406495911_be.dto.responses.mutasistok.MutasiStokResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian.Detail;
import apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian.PemakaianBahanResponse;
import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;
import apap.ti._6.simbg_2406495911_be.models.BahanBaku;
import apap.ti._6.simbg_2406495911_be.models.DetailPemakaianBahan;
import apap.ti._6.simbg_2406495911_be.models.MutasiStok;
import apap.ti._6.simbg_2406495911_be.models.PemakaianBahan;
import apap.ti._6.simbg_2406495911_be.repositories.BatchPersediaanRepository;
import apap.ti._6.simbg_2406495911_be.utils.MasaSimpanUtil;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Component
public class PemakaianBahanResponseMapperImpl implements PemakaianBahanResponseMapper {
    private final BatchPersediaanRepository batchPersediaanRepository;

    public PemakaianBahanResponseMapperImpl(BatchPersediaanRepository batchPersediaanRepository) {
        this.batchPersediaanRepository = batchPersediaanRepository;
    }

    @Override
    public PemakaianBahanResponse toResponse(PemakaianBahan pemakaian, List<DetailPemakaianBahan> details) {
        List<String> bahanIds = details.stream().map(detail -> detail.getBahanBaku().getId()).distinct().toList();
        Map<String, BigDecimal> stok = bahanIds.isEmpty()
                ? Map.of()
                : MasaSimpanUtil.totalStokPerBahan(batchPersediaanRepository.findBatchLayak(
                        pemakaian.getDapur().getId(), bahanIds, LocalDate.now()));
        return PemakaianBahanResponse.builder()
                .id(pemakaian.getId())
                .dapurId(pemakaian.getDapur().getId())
                .namaDapur(pemakaian.getDapur().getNama())
                .menuSiklusId(pemakaian.getMenuSiklusId())
                .namaMenu(pemakaian.getNamaMenu())
                .tanggalProduksi(pemakaian.getTanggalProduksi())
                .jumlahPorsi(pemakaian.getJumlahPorsi())
                .status(pemakaian.getStatus())
                .dibuatOleh(pemakaian.getDibuatOleh())
                .namaPembuat(pemakaian.getNamaPembuat())
                .detail(details.stream().map(detail -> toDetail(detail, stok)).toList())
                .build();
    }

    @Override
    public PemakaianBahanResponse toDetailResponse(
            PemakaianBahan pemakaian, List<DetailPemakaianBahan> details, List<MutasiStok> mutasi) {
        PemakaianBahanResponse response = toResponse(pemakaian, details);
        response.setCreatedAt(pemakaian.getCreatedAt());
        response.setUpdatedAt(pemakaian.getUpdatedAt());
        response.setDikonfirmasiOleh(pemakaian.getDikonfirmasiOleh());
        response.setNamaPengonfirmasi(pemakaian.getNamaPengonfirmasi());
        response.setDikonfirmasiAt(pemakaian.getDikonfirmasiAt());
        response.setAlasanPembatalan(pemakaian.getAlasanPembatalan());
        if (pemakaian.getStatus() == StatusPemakaian.DIKONFIRMASI) {
            response.setMutasiStok(mutasi.stream().map(this::toMutasiResponse).toList());
        }
        return response;
    }

    private Detail toDetail(DetailPemakaianBahan detail, Map<String, BigDecimal> stokLayak) {
        BahanBaku bahan = detail.getBahanBaku();
        BigDecimal kebutuhan = BigDecimal.valueOf(detail.getJumlahKebutuhan());
        BigDecimal stok = stokLayak.getOrDefault(bahan.getId(), BigDecimal.ZERO);
        return Detail.builder()
                .id(detail.getId())
                .bahanBakuId(bahan.getId())
                .namaBahan(bahan.getNama())
                .jumlahKebutuhan(kebutuhan)
                .jumlahDipakai(detail.getJumlahDipakai())
                .satuan(detail.getSatuan())
                .stokLayak(stok)
                .kekurangan(kebutuhan.subtract(stok).max(BigDecimal.ZERO))
                .build();
    }

    private MutasiStokResponse toMutasiResponse(MutasiStok mutasi) {
        MutasiStokResponse response = mutasi.toResponse();
        response.setKodeBatch(mutasi.getBatchPersediaan().getKodeBatch());
        response.setTanggalKedaluwarsa(mutasi.getBatchPersediaan().getTanggalKadaluarsa());
        return response;
    }
}
