package apap.ti._6.simbg_2406495911_be.dto.responses.internal;

import apap.ti._6.simbg_2406495911_be.dto.responses.pemasok.PemasokResponse;
import apap.ti._6.simbg_2406495911_be.enums.pesananpembelian.StatusPesanan;

import java.time.LocalDate;
import java.util.List;

public record PesananSelesaiResponse(
        String id,
        String dapurId,
        PemasokResponse pemasok,
        LocalDate tanggalPesanan,
        StatusPesanan status,
        List<Detail> detail,
        long totalNilaiDiterima) {

    public record Detail(
            String id,
            String bahanBakuId,
            String namaBahan,
            double jumlahDiterima,
            long hargaSatuan,
            long nilaiDiterima) {}
}
