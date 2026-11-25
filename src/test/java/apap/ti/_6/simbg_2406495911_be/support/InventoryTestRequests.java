package apap.ti._6.simbg_2406495911_be.support;

import apap.ti._6.simbg_2406495911_be.dto.requests.mutasistok.CreatePenyesuaianStokRequest;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Jenis;
import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;

public final class InventoryTestRequests {
    private InventoryTestRequests() {}

    public static CreatePenyesuaianStokRequest adjustment(
            BatchPersediaan batch, Jenis jenis, double jumlah, String keterangan) {
        return CreatePenyesuaianStokRequest.builder()
                .dapurId(batch.getDapur().getId())
                .bahanId(batch.getBahanBaku().getId())
                .batchId(batch.getId())
                .jenisPenyesuaian(jenis)
                .jumlah(jumlah)
                .keterangan(keterangan)
                .build();
    }
}
