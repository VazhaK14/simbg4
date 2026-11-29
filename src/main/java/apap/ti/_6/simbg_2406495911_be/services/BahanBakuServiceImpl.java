package apap.ti._6.simbg_2406495911_be.services;

import apap.ti._6.simbg_2406495911_be.dto.integration.simbg1.BahanBakuMbg1;
import apap.ti._6.simbg_2406495911_be.dto.responses.sinkronisasi.SinkronisasiResponse;
import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.exceptions.bahanbaku.BahanBakuNotFoundException;
import apap.ti._6.simbg_2406495911_be.models.BahanBaku;
import apap.ti._6.simbg_2406495911_be.repositories.BahanBakuRepository;
import apap.ti._6.simbg_2406495911_be.services.clients.Simbg1ApiService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class BahanBakuServiceImpl implements BahanBakuService {
    private final BahanBakuRepository bahanBakuRepository;
    private final Simbg1ApiService simbg1ApiService;
    private final ReplicaSyncService replicaSyncService;

    public BahanBakuServiceImpl(
            BahanBakuRepository bahanBakuRepository,
            Simbg1ApiService simbg1ApiService,
            ReplicaSyncService replicaSyncService) {
        this.bahanBakuRepository = bahanBakuRepository;
        this.simbg1ApiService = simbg1ApiService;
        this.replicaSyncService = replicaSyncService;
    }

    @Override
    public List<BahanBaku> findAll(String kategori, Status status) {
        return bahanBakuRepository.findAll(listFilter(kategori, status), Sort.by("id"));
    }

    private Specification<BahanBaku> listFilter(String kategori, Status status) {
        Specification<BahanBaku> filter =
                (root, query, cb) -> cb.isNotNull(root.get("updatedAtMbg1"));
        if (StringUtils.hasText(kategori)) {
            String kategoriFilter = kategori.trim().toLowerCase(Locale.ROOT);
            filter =
                    filter.and(
                            (root, query, cb) ->
                                    cb.equal(cb.lower(root.get("kategori")), kategoriFilter));
        }
        if (status != null) {
            filter = filter.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        return filter;
    }

    @Override
    public BahanBaku findById(String id) {
        return this.bahanBakuRepository
                .findById(id)
                .orElseThrow(() -> new BahanBakuNotFoundException(id));
    }

    @Override
    @Transactional
    public BahanBaku updateStokMinimum(String id, double stokMinimum) {
        if (bahanBakuRepository.updateStokMinimum(id, stokMinimum) == 0) {
            throw new BahanBakuNotFoundException(id);
        }
        return findById(id);
    }

    @Override
    public SinkronisasiResponse sinkronisasi(boolean penuh) {
        return replicaSyncService.execute(
                ReplicaSyncService.Replica.BAHAN_BAKU, () -> perbaruiReplika(penuh));
    }

    private SinkronisasiResponse perbaruiReplika(boolean penuh) {
        Instant updatedSince =
                penuh
                        ? null
                        : bahanBakuRepository
                                .findBahanTerakhirDisinkron()
                                .map(BahanBaku::batasBawahUpdatedAtMbg1)
                                .orElse(null);
        List<BahanBakuMbg1> sumber = simbg1ApiService.findBahanBaku(updatedSince);
        Map<String, BahanBaku> bahanLokal =
                bahanBakuRepository
                        .findAllById(sumber.stream().map(BahanBakuMbg1::getId).toList())
                        .stream()
                        .collect(Collectors.toMap(BahanBaku::getId, Function.identity()));
        int baru = 0;
        int diperbarui = 0;
        for (BahanBakuMbg1 item : sumber) {
            Instant waktuPerubahan = item.waktuPerubahan();
            Status status = item.statusLokal();
            BahanBaku lokal = bahanLokal.get(item.getId());
            if (lokal == null) {
                BahanBaku baruDariMbg1 =
                        BahanBaku.builder()
                                .id(item.getId())
                                .nama(item.getNama())
                                .kategori(item.getKategori())
                                .satuan(item.getSatuan())
                                .status(status)
                                .stokMinimum(0)
                                .build();
                baruDariMbg1.setUpdatedAtMbg1(waktuPerubahan);
                bahanBakuRepository.save(baruDariMbg1);
                baru++;
            } else if (perluDiperbarui(lokal, item, waktuPerubahan, status)) {
                lokal.setNama(item.getNama());
                lokal.setKategori(item.getKategori());
                lokal.setSatuan(item.getSatuan());
                lokal.setStatus(status);
                lokal.setUpdatedAtMbg1(waktuPerubahan);
                diperbarui++;
            }
        }
        return new SinkronisasiResponse(
                baru, diperbarui, OffsetDateTime.now(ZoneId.of("Asia/Jakarta")));
    }

    private boolean perluDiperbarui(
            BahanBaku lokal, BahanBakuMbg1 item, Instant waktuPerubahan, Status status) {
        Instant batasBawah = lokal.batasBawahUpdatedAtMbg1();
        if (batasBawah != null && batasBawah.isAfter(waktuPerubahan)) {
            return false;
        }
        return lokal.getUpdatedAtMbg1NanoRemainder() == null
                || !waktuPerubahan.equals(lokal.getUpdatedAtMbg1())
                || !lokal.getNama().equals(item.getNama())
                || !lokal.getKategori().equals(item.getKategori())
                || lokal.getSatuan() != item.getSatuan()
                || lokal.getStatus() != status;
    }

    @Override
    public Page<BahanBaku> findPage(String kategori, Status status, Pageable pageable) {
        return bahanBakuRepository.findAll(
                listFilter(kategori, status),
                PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("id")));
    }

    @Override
    public List<String> findCategories() {
        return bahanBakuRepository.findCategories();
    }
}
