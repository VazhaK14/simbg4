package apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian;

import apap.ti._6.simbg_2406495911_be.enums.bahanbaku.Satuan;
import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PemakaianBahanResponse(
        String id, String dapurId, String namaDapur, String menuSiklusId, String namaMenu,
        LocalDate tanggalProduksi, int jumlahPorsi, StatusPemakaian status, String dibuatOleh,
        String namaPembuat, List<Detail> detail) {

    public record Detail(
            String id, String bahanBakuId, String namaBahan, BigDecimal jumlahKebutuhan,
            double jumlahDipakai, Satuan satuan, BigDecimal stokLayak, BigDecimal kekurangan) {}
}
