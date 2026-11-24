package apap.ti._6.simbg_2406495911_be.exceptions.pemakaian;

import apap.ti._6.simbg_2406495911_be.dto.responses.pemakaian.KekuranganBahanResponse;

import lombok.Getter;

import java.util.List;

@Getter
public class StokPemakaianTidakCukupException extends PemakaianConflictException {
    private final List<KekuranganBahanResponse> kekurangan;

    public StokPemakaianTidakCukupException(List<KekuranganBahanResponse> kekurangan) {
        super("Stok layak tidak mencukupi untuk konfirmasi pemakaian bahan");
        this.kekurangan = List.copyOf(kekurangan);
    }
}
