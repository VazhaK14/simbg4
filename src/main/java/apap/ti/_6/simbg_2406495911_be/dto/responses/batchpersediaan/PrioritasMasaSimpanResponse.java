package apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan;

import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrioritasMasaSimpanResponse {

    private List<BatchPersediaan> listBatchKadaluarsa;
    private List<BatchPersediaan> listBatchMendekatiKadaluarsa;
    private List<BatchPersediaan> listBatchAman;
    private List<BatchPersediaan> listBatchHabis;
}
