package apap.ti._6.simbg_2406495911_be.services.mutasistok;

import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Jenis;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class MutasiPersediaanFactoryImpl implements MutasiPersediaanFactory {

    private final Map<String, MutasiPersediaan> listMutasiPersediaan;

    @Override
    public MutasiPersediaan get(Jenis jenis) {
        MutasiPersediaan mutasiPersediaan = listMutasiPersediaan.get(jenis.toString());
        if (Objects.isNull(mutasiPersediaan)) {
            throw new IllegalArgumentException("Jenis mutasi tidak ada");
        }

        return mutasiPersediaan;
    }
}
