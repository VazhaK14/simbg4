package apap.ti._6.simbg_2406495911_be.mapper.mutasistok;

import apap.ti._6.simbg_2406495911_be.dto.responses.mutasistok.MutasiStokResponse;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Alasan;
import apap.ti._6.simbg_2406495911_be.models.MutasiStok;
import apap.ti._6.simbg_2406495911_be.repositories.DetailPemakaianBahanRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DetailPemakaianBahanRepository.ReferensiPemakaian;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class MutasiStokResponseMapperImpl implements MutasiStokResponseMapper {
    private final DetailPemakaianBahanRepository detailRepository;

    public MutasiStokResponseMapperImpl(DetailPemakaianBahanRepository detailRepository) {
        this.detailRepository = detailRepository;
    }

    public List<MutasiStokResponse> toResponses(List<MutasiStok> mutations) {
        List<MutasiStokResponse> responses =
                mutations.stream().map(MutasiStok::toResponse).toList();
        List<String> detailIds =
                responses.stream()
                        .filter(response -> response.getAlasan() == Alasan.PEMAKAIAN)
                        .map(MutasiStokResponse::getReferensiId)
                        .filter(Objects::nonNull)
                        .distinct()
                        .toList();
        if (detailIds.isEmpty()) {
            return responses;
        }

        Map<String, ReferensiPemakaian> references =
                detailRepository.findReferensiPemakaian(detailIds).stream()
                        .collect(
                                Collectors.toMap(
                                        ReferensiPemakaian::getDetailId, Function.identity()));
        for (MutasiStokResponse response : responses) {
            if (response.getAlasan() == Alasan.PEMAKAIAN) {
                ReferensiPemakaian reference = references.get(response.getReferensiId());
                if (reference != null
                        && reference.getDapurId().equals(response.getDapurId())
                        && reference.getBahanId().equals(response.getBahanBakuId())) {
                    response.setPemakaianId(reference.getPemakaianId());
                }
            }
        }
        return responses;
    }
}
