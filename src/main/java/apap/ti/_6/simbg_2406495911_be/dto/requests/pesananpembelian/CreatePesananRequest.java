package apap.ti._6.simbg_2406495911_be.dto.requests.pesananpembelian;

import com.fasterxml.jackson.annotation.JsonAlias;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePesananRequest {
    @NotBlank(message = "Dapur tidak boleh kosong")
    private String dapurId;

    @NotBlank(message = "Pemasok tidak boleh kosong")
    private String pemasokId;

    @NotNull(message = "Tanggal pesanan tidak boleh kosong")
    private LocalDate tanggalPesanan;

    @NotNull(message = "Estimasi tiba tidak boleh kosong")
    @JsonAlias("estimasiTanggalTiba")
    private LocalDate estimasiTiba;

    @Size(max = 255, message = "Catatan maksimal 255 karakter")
    private String catatan;

    @Valid
    @NotEmpty(message = "Minimal terdapat satu detail pesanan")
    @JsonAlias("detail")
    private List<@NotNull(message = "Detail pesanan tidak boleh kosong") CreateDetailPesananRequest>
            createDetailPesananRequest;
}
