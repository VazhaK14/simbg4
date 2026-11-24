package apap.ti._6.simbg_2406495911_be.dto.requests.mutasistok;

import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Jenis;

import com.fasterxml.jackson.annotation.JsonAlias;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePenyesuaianStokRequest {
    @NotBlank(message = "Dapur name can't be blank")
    private String dapurId;

    @NotBlank(message = "Bahan can't be blank")
    @JsonAlias("bahanBakuId")
    private String bahanId;

    @NotBlank(message = "Batch address can't be blank")
    private String batchId;

    @NotNull(message = "Jenis penyesuaian tidak boleh kosong")
    @JsonAlias("jenis")
    private Jenis jenisPenyesuaian;

    @Positive(message = "Jumlah harus lebih dari 0")
    private double jumlah;

    @NotBlank(message = "Keterangan tidak boleh kosong")
    @Size(max = 255, message = "Keterangan maksimal 255 karakter")
    private String keterangan;
}
