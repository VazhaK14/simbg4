package apap.ti._6.simbg_2406495911_be.services;

import apap.ti._6.simbg_2406495911_be.dto.integration.simbg3.DapurMbg3;
import apap.ti._6.simbg_2406495911_be.dto.responses.sinkronisasi.SinkronisasiResponse;
import apap.ti._6.simbg_2406495911_be.exceptions.dapur.DapurNotFoundException;
import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.repositories.DapurRepository;
import apap.ti._6.simbg_2406495911_be.security.DapurScope;
import apap.ti._6.simbg_2406495911_be.services.clients.Simbg3ApiService;

import org.springframework.stereotype.Service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DapurServiceImpl implements DapurService {
    private final DapurRepository dapurRepository;
    private final Simbg3ApiService simbg3ApiService;
    private final ReplicaSyncService replicaSyncService;

    public DapurServiceImpl(
            DapurRepository dapurRepository, Simbg3ApiService simbg3ApiService, ReplicaSyncService replicaSyncService) {
        this.dapurRepository = dapurRepository;
        this.simbg3ApiService = simbg3ApiService;
        this.replicaSyncService = replicaSyncService;
    }

    @Override
    public List<Dapur> findAll(Status status) {
        String dapurId = DapurScope.current().dapurId();
        List<Dapur> daftarDapur = dapurId == null
                ? dapurRepository.findAllByDireplikasiSimbg3TrueOrderByIdAsc()
                : dapurRepository.findByIdAndDireplikasiSimbg3True(dapurId).stream().toList();
        return daftarDapur.stream()
                .filter(dapur -> status == null || dapur.getStatus() == status)
                .toList();
    }

    @Override
    public Dapur findById(String id) {
        return this.dapurRepository.findById(id).orElseThrow(() -> new DapurNotFoundException(id));
    }

    @Override
    public SinkronisasiResponse sinkronisasi() {
        return replicaSyncService.execute(ReplicaSyncService.Replica.DAPUR, this::perbaruiReplika);
    }

    private SinkronisasiResponse perbaruiReplika() {
        List<DapurMbg3> sumber = simbg3ApiService.findDapur();
        Map<String, Dapur> dapurLokal = dapurRepository.findAllById(
                        sumber.stream().map(DapurMbg3::getId).toList()).stream()
                .collect(Collectors.toMap(Dapur::getId, Function.identity()));
        int baru = 0;
        int diperbarui = 0;
        for (DapurMbg3 item : sumber) {
            Dapur lokal = dapurLokal.get(item.getId());
            if (lokal == null) {
                dapurRepository.save(Dapur.builder().id(item.getId()).nama(item.getNamaDapur())
                        .lokasi(item.getAlamat()).status(Status.AKTIF).direplikasiSimbg3(true).build());
                baru++;
            } else if (!Boolean.TRUE.equals(lokal.getDireplikasiSimbg3())
                    || !lokal.getNama().equals(item.getNamaDapur()) || !lokal.getLokasi().equals(item.getAlamat())) {
                lokal.setNama(item.getNamaDapur());
                lokal.setLokasi(item.getAlamat());
                lokal.setDireplikasiSimbg3(true);
                diperbarui++;
            }
        }
        return new SinkronisasiResponse(baru, diperbarui, OffsetDateTime.now(ZoneId.of("Asia/Jakarta")));
    }

    @Override
    public Page<Dapur> findPage(
            Status status, Pageable pageable) {
        return dapurRepository.findPage(DapurScope.current().dapurId(), status, pageable);
    }
}
