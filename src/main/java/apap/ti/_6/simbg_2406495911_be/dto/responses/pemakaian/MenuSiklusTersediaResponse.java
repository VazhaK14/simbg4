package apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian;

import java.time.LocalDate;

public record MenuSiklusTersediaResponse(
        String menuSiklusId,
        String namaMenu,
        LocalDate tanggal,
        String sekolahId,
        String namaSekolah,
        Integer targetPenerima) {}
