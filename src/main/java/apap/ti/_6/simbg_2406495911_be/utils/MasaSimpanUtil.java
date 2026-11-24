package apap.ti._6.simbg_2406495911_be.utils;

import apap.ti._6.simbg_2406495911_be.enums.batchpersediaan.StatusMasaSimpan;
import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MasaSimpanUtil {
    private MasaSimpanUtil() {}

    public static StatusMasaSimpan determineStatus(
            double stokTersedia, LocalDate tanggalKadaluarsa, LocalDate today) {
        if (stokTersedia <= 0) {
            return StatusMasaSimpan.HABIS;
        }

        if (!tanggalKadaluarsa.isAfter(today)) {
            return StatusMasaSimpan.KADALUWARSA;
        }

        long sisaHari = ChronoUnit.DAYS.between(today, tanggalKadaluarsa);
        if (sisaHari <= 7) {
            return StatusMasaSimpan.MENDEKATI_KADALUWARSA;
        }

        return StatusMasaSimpan.AMAN;
    }

    public static Map<String, BigDecimal> totalStokPerBahan(List<BatchPersediaan> batches) {
        Map<String, BigDecimal> total = new HashMap<>();
        for (BatchPersediaan batch : batches) {
            total.merge(
                    batch.getBahanBaku().getId(),
                    BigDecimal.valueOf(batch.getStokTersedia()),
                    BigDecimal::add);
        }
        return total;
    }
}
