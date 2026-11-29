package apap.ti._6.simbg_2406495911_be.services;

import apap.ti._6.simbg_2406495911_be.dto.requests.pemasok.CreatePemasokRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.pemasok.UpdatePemasokRequest;
import apap.ti._6.simbg_2406495911_be.dto.responses.pemasok.PemasokDetailResponse;
import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.enums.TipeModel;
import apap.ti._6.simbg_2406495911_be.exceptions.pemasok.InvalidPemasokStateException;
import apap.ti._6.simbg_2406495911_be.exceptions.pemasok.PemasokNotFoundException;
import apap.ti._6.simbg_2406495911_be.models.Pemasok;
import apap.ti._6.simbg_2406495911_be.models.PesananPembelian;
import apap.ti._6.simbg_2406495911_be.repositories.PemasokRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PesananPembelianRepository;
import apap.ti._6.simbg_2406495911_be.security.DapurScope;
import apap.ti._6.simbg_2406495911_be.utils.IdFactory;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class PemasokServiceImpl implements PemasokService {
    private final PemasokRepository pemasokRepository;
    private final PesananPembelianRepository pesananPembelianRepository;

    public PemasokServiceImpl(
            PemasokRepository pemasokRepository,
            PesananPembelianRepository pesananPembelianRepository) {
        this.pemasokRepository = pemasokRepository;
        this.pesananPembelianRepository = pesananPembelianRepository;
    }

    public List<Pemasok> findAll(String search, Status status) {
        String normalizedSearch = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        return this.pemasokRepository.findAll().stream()
                .filter(pemasok -> status == null || pemasok.getStatus() == status)
                .filter(
                        pemasok ->
                                normalizedSearch.isBlank()
                                        || pemasok.getNama().toLowerCase(Locale.ROOT).contains(normalizedSearch))
                .sorted(Comparator.comparing(Pemasok::getId))
                .toList();
    }

    public Pemasok findById(String id) {
        return this.pemasokRepository
                .findById(id)
                .orElseThrow(() -> new PemasokNotFoundException(id));
    }

    public Pemasok findByIdForUpdate(String id) {
        return pemasokRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new PemasokNotFoundException(id));
    }

    public PemasokDetailResponse getDetail(String id) {
        Pemasok pemasok = findById(id);
        String dapurId = DapurScope.current().dapurId();
        List<PesananPembelian> histori = dapurId == null
                ? pesananPembelianRepository.findAllByPemasokId(id)
                : pesananPembelianRepository.findAllByPemasokIdAndDapurId(id, dapurId);
        return PemasokDetailResponse.builder()
                .pemasok(pemasok.toResponse())
                .historiPesanan(
                        histori.stream()
                                .sorted(Comparator.comparing(PesananPembelian::getTanggalPesan).reversed())
                                .map(pesanan -> pesanan.toResponse())
                                .toList())
                .build();
    }

    public Pemasok addPemasok(CreatePemasokRequest request) {
        String lastId = pemasokRepository.findTopByOrderByIdDesc().map(Pemasok::getId).orElse(null);
        Pemasok pemasok =
                Pemasok.builder()
                        .id(IdFactory.generateNextId(TipeModel.PEMASOK, lastId))
                        .nama(request.getNama().trim())
                        .telepon(request.getTelepon().trim())
                        .alamat(request.getAlamat().trim())
                        .email(normalizeNullable(request.getEmail()))
                        .status(Status.AKTIF)
                        .build();
        return pemasokRepository.save(pemasok);
    }

    public void updatePemasok(UpdatePemasokRequest request, String id) {
        Pemasok pemasok = findByIdForUpdate(id);
        pemasok.updatePemasok(
                request.getNama().trim(),
                request.getTelepon().trim(),
                request.getAlamat().trim(),
                normalizeNullable(request.getEmail()));
    }

    public void deactivatePemasok(String id) {
        Pemasok pemasok = findByIdForUpdate(id);
        if (pemasok.getStatus() == Status.TIDAK_AKTIF) {
            throw new InvalidPemasokStateException("Pemasok sudah berstatus tidak aktif!");
        }
        pemasok.deactivatePemasok();
    }

    private String normalizeNullable(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    @Override
    public Page<Pemasok> findPage(
            String search, Status status, Pageable pageable) {
        String normalizedSearch = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        return pemasokRepository.findPage(normalizedSearch, status, pageable);
    }
}
