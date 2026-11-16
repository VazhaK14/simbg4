package apap.ti._6.simbg_2406495911_be.utils;

import apap.ti._6.simbg_2406495911_be.enums.batchpersediaan.StatusMasaSimpan;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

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
}
