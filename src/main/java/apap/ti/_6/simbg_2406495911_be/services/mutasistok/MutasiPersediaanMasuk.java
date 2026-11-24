package apap.ti._6.simbg_2406495911_be.services.mutasistok;

import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service("MASUK")
public class MutasiPersediaanMasuk implements MutasiPersediaan {
    public double hitungStokSesudah(BatchPersediaan persediaan, double jumlah) {
        return BigDecimal.valueOf(persediaan.getStokTersedia())
                .add(BigDecimal.valueOf(jumlah)).doubleValue();
    }
}
