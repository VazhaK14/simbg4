package apap.ti._6.simbg_2406495911_be.dto.responses.internal;

import apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan.PersediaanSummaryResponse;
import apap.ti._6.simbg_2406495911_be.enums.bahanbaku.Satuan;

public record StokLayakResponse(
        String bahanBakuId,
        String namaBahan,
        Satuan satuan,
        double stokLayak,
        double stokMinimum,
        String kondisiStok) {

    public static StokLayakResponse from(PersediaanSummaryResponse stok) {
        return new StokLayakResponse(
                stok.getBahanBakuId(), stok.getNamaBahan(),
                stok.getSatuan(), stok.getTotalStokTersedia(),
                stok.getStokMinimum(), stok.getKondisiStok());
    }
}
