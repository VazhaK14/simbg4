package apap.ti._6.simbg_2406495911_be.dto.requests.penerimaanbarang;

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

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CatatPenerimaanRequest {
    @NotBlank(message = "Pesanan tidak boleh kosong")
    private String pesananId;

    @NotNull(message = "Tanggal penerimaan tidak boleh kosong")
    private LocalDateTime tanggalPenerimaan;

    @Size(max = 255, message = "Nomor dokumen maksimal 255 karakter")
    private String nomorDokumen;

    @Size(max = 255, message = "Catatan maksimal 255 karakter")
    private String catatan;

    @Valid
    @NotEmpty(message = "Minimal terdapat satu detail penerimaan")
    @JsonAlias("detail")
    private List<@NotNull(message = "Detail penerimaan tidak boleh kosong") CatatDetailPenerimaanRequest>
            detailPenerimaan;
}
