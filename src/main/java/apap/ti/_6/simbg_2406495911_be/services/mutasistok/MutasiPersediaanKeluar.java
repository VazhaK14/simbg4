package apap.ti._6.simbg_2406495911_be.services.mutasistok;

import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service("KELUAR")
@Transactional
public class MutasiPersediaanKeluar implements MutasiPersediaan {
    public double hitungStokSesudah(BatchPersediaan persediaan, double jumlah) {
        return BigDecimal.valueOf(persediaan.getStokTersedia())
                .subtract(BigDecimal.valueOf(jumlah)).doubleValue();
    }
}
