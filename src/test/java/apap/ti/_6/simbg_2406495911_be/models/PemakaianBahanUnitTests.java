package apap.ti._6.simbg_2406495911_be.models;

import static org.junit.jupiter.api.Assertions.assertEquals;

import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

class PemakaianBahanUnitTests {

    @Test
    void recordsCancellationReasonAndActor() {
        PemakaianBahan usage = PemakaianBahan.builder().status(StatusPemakaian.DRAFT).build();
        LocalDateTime waktu = LocalDateTime.of(2026, 11, 24, 10, 0);

        usage.batalkan("Produksi ditunda", "akun-uji", "Petugas", waktu);

        assertEquals(StatusPemakaian.DIBATALKAN, usage.getStatus());
        assertEquals("Produksi ditunda", usage.getAlasanPembatalan());
        assertEquals("akun-uji", usage.getDikonfirmasiOleh());
        assertEquals("Petugas", usage.getNamaPengonfirmasi());
        assertEquals(waktu, usage.getDikonfirmasiAt());
    }
}
