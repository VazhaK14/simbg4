package apap.ti._6.simbg_2406495911_be.dto.requests.penerimaanbarang;

import com.fasterxml.jackson.annotation.JsonAlias;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Builder.Default;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CatatDetailPenerimaanRequest {
    @NotBlank(message = "Detail pesanan tidak boleh kosong")
    private String detailPesananId;

    @PositiveOrZero(message = "Jumlah diterima tidak boleh negatif")
    @Default
    private double jumlahDiterima = 0;

    @PositiveOrZero(message = "Jumlah ditolak tidak boleh negatif")
    @Default
    private double jumlahDitolak = 0;

    @Size(max = 255, message = "Alasan penolakan maksimal 255 karakter")
    private String alasanPenolakan;

    @Size(max = 255, message = "Kode batch maksimal 255 karakter")
    private String kodeBatch;

    @JsonAlias("tanggalKedaluwarsa")
    private LocalDate tanggalKadaluarsa;
}
