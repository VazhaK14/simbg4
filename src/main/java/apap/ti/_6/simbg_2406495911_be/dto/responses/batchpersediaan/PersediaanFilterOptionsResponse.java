package apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan;

import java.util.List;

public record PersediaanFilterOptionsResponse(List<DapurOption> dapur, List<String> kategori) {
    public record DapurOption(String id, String nama) {}
}
