package apap.ti._6.simbg_2406495911_be.services;

import apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan.PersediaanFilterOptionsResponse;
import apap.ti._6.simbg_2406495911_be.dto.requests.batchpersediaan.KeluarkanPersediaanRequest;
import apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan.BatchPersediaanResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan.MasaSimpanResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan.PersediaanDetailResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan.PersediaanSummaryResponse;
import apap.ti._6.simbg_2406495911_be.dto.responses.internal.StokLayakResponse;
import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface BatchPersediaanService {
    public List<PersediaanSummaryResponse> findAll(
            String dapurId, String kategori, String kondisi);

    List<StokLayakResponse> findStokLayak(String dapurId, String bahanBakuId);

    public PersediaanDetailResponse findDetail(String dapurId, String bahanId);

    public BatchPersediaan findById(String id);

    public List<MasaSimpanResponse> findAllPersediaanByMasaSimpan();

    public BatchPersediaanResponse findExpiredBatchById(String id);

    public void keluarkanStokKadaluarsa(String id, KeluarkanPersediaanRequest request);

    Page<PersediaanSummaryResponse> findPage(String dapurId, String kategori, String kondisi, Pageable pageable);
    Page<MasaSimpanResponse> findMasaSimpanPage(Pageable pageable);

    PersediaanFilterOptionsResponse findFilterOptions();
}
