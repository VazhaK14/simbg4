package apap.ti._6.simbg_2406495911_be;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import apap.ti._6.simbg_2406495911_be.dto.requests.batchpersediaan.KeluarkanPersediaanRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.mutasistok.CreatePenyesuaianStokRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.penerimaanbarang.CatatDetailPenerimaanRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.penerimaanbarang.CatatPenerimaanRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.pesananpembelian.CreateDetailPesananRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.pesananpembelian.CreatePesananRequest;
import apap.ti._6.simbg_2406495911_be.dto.requests.pesananpembelian.UpdatePesananRequest;
import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.enums.bahanbaku.Satuan;
import apap.ti._6.simbg_2406495911_be.enums.batchpersediaan.StatusMasaSimpan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Alasan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Jenis;
import apap.ti._6.simbg_2406495911_be.enums.pesananpembelian.StatusPesanan;
import apap.ti._6.simbg_2406495911_be.exceptions.pemasok.InvalidPemasokStateException;
import apap.ti._6.simbg_2406495911_be.exceptions.penerimaanbarang.UnprocessablePenerimaanRequestException;
import apap.ti._6.simbg_2406495911_be.exceptions.pesananpembelian.InvalidPesananRequestException;
import apap.ti._6.simbg_2406495911_be.exceptions.pesananpembelian.InvalidPesananStateException;
import apap.ti._6.simbg_2406495911_be.models.BahanBaku;
import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;
import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.models.DetailPesananPembelian;
import apap.ti._6.simbg_2406495911_be.models.MutasiStok;
import apap.ti._6.simbg_2406495911_be.models.Pemasok;
import apap.ti._6.simbg_2406495911_be.models.PesananPembelian;
import apap.ti._6.simbg_2406495911_be.repositories.BahanBakuRepository;
import apap.ti._6.simbg_2406495911_be.repositories.BatchPersediaanRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DapurRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DetailPesananPembelianRepository;
import apap.ti._6.simbg_2406495911_be.repositories.MutasiStokRepository;
import apap.ti._6.simbg_2406495911_be.services.BatchPersediaanService;
import apap.ti._6.simbg_2406495911_be.services.PemasokService;
import apap.ti._6.simbg_2406495911_be.services.PenerimaanBarangService;
import apap.ti._6.simbg_2406495911_be.services.PesananPembelianService;
import apap.ti._6.simbg_2406495911_be.services.mutasistok.MutasiStokService;
import apap.ti._6.simbg_2406495911_be.utils.MasaSimpanUtil;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@AutoConfigureMockMvc
class SimbgBusinessFlowTests {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private EntityManager entityManager;
    @Autowired private DapurRepository dapurRepository;
    @Autowired private BahanBakuRepository bahanBakuRepository;
    @Autowired private DetailPesananPembelianRepository detailPesananPembelianRepository;
    @Autowired private BatchPersediaanRepository batchPersediaanRepository;
    @Autowired private MutasiStokRepository mutasiStokRepository;
    @Autowired private PemasokService pemasokService;
    @Autowired private PesananPembelianService pesananPembelianService;
    @Autowired private PenerimaanBarangService penerimaanBarangService;
    @Autowired private BatchPersediaanService batchPersediaanService;
    @Autowired private MutasiStokService mutasiStokService;

    private Dapur dapur;
    private Pemasok pemasok;
    private BahanBaku beras;
    private BahanBaku telur;

    @BeforeEach
    void setUp() {
        dapur =
                dapurRepository.save(
                        Dapur.builder()
                                .id("DPR0001")
                                .nama("SPPG Test")
                                .lokasi("Depok")
                                .status(Status.AKTIF)
                                .build());
        pemasok =
                pemasokService.addPemasok(
                        apap.ti._6.simbg_2406495911_be.dto.requests.pemasok.CreatePemasokRequest
                                .builder()
                                .nama("Pemasok Test")
                                .alamat("Depok")
                                .telepon("08123456789")
                                .email("test@example.com")
                                .build());
        beras = saveBahan("BAH0001", "Beras", Satuan.KG, Status.AKTIF);
        telur = saveBahan("BAH0002", "Telur", Satuan.PCS, Status.AKTIF);
    }

    @Test
    void createPesananCalculatesTotalAndRejectsDuplicateOrInactiveReferences() {
        PesananPembelian pesanan = createPesanan(10, 10);
        assertEquals(StatusPesanan.DIPESAN, pesanan.getStatus());
        assertEquals(350_000, pesanan.getTotalPesanan());
        assertEquals(
                2, detailPesananPembelianRepository.findAllByPesananId(pesanan.getId()).size());

        CreatePesananRequest duplicateRequest =
                basePesananRequest(
                        List.of(detail(beras.getId(), 1, 1), detail(beras.getId(), 2, 2)));
        assertThrows(
                InvalidPesananRequestException.class,
                () -> pesananPembelianService.createPesanan(duplicateRequest));

        telur.setStatus(Status.TIDAK_AKTIF);
        assertThrows(
                InvalidPesananRequestException.class,
                () ->
                        pesananPembelianService.createPesanan(
                                basePesananRequest(List.of(detail(telur.getId(), 1, 1)))));
    }

    @Test
    void createPesananEndpointPersistsExactLongAmounts() throws Exception {
        String request = """
                {
                  "dapurId": "%s",
                  "pemasokId": "%s",
                  "tanggalPesanan": "2026-11-24",
                  "estimasiTanggalTiba": "2026-11-24",
                  "detail": [
                    {"bahanBakuId": "%s", "jumlahDipesan": 1, "hargaSatuan": 9007199254740993},
                    {"bahanBakuId": "%s", "jumlahDipesan": 2, "hargaSatuan": 5}
                  ]
                }
                """.formatted(dapur.getId(), pemasok.getId(), beras.getId(), telur.getId());

        var response = mockMvc.perform(
                        post("/pesanan/create").contentType("application/json").content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.data[0].status").value("DIPESAN"))
                .andReturn().getResponse();
        var order = objectMapper.readTree(response.getContentAsString()).path("data").get(0);
        String id = order.path("id").asText();
        assertTrue(id.matches("PO\\d{4}"));
        assertEquals(9_007_199_254_741_003L, order.path("totalPesanan").asLong());

        entityManager.flush();
        entityManager.clear();
        PesananPembelian savedOrder = pesananPembelianService.findById(id);
        assertEquals(9_007_199_254_741_003L, savedOrder.getTotalPesanan());
        var subtotals = getDetails(savedOrder).stream()
                .map(DetailPesananPembelian::getSubtotal).sorted().toList();
        assertEquals(List.of(10L, 9_007_199_254_741_003L - 10), subtotals);
    }

    @Test
    void createPesananEndpointRejectsInvalidDatesAndOverflow() throws Exception {
        var invalidDate = basePesananRequest(List.of(detail(beras.getId(), 1, 1)));
        invalidDate.setEstimasiTiba(invalidDate.getTanggalPesanan().minusDays(1));
        var subtotalOverflow = basePesananRequest(List.of(detail(beras.getId(), 2, Long.MAX_VALUE)));
        var totalOverflow = basePesananRequest(List.of(
                detail(beras.getId(), 1, Long.MAX_VALUE), detail(telur.getId(), 1, 1)));

        for (CreatePesananRequest request : List.of(invalidDate, subtotalOverflow, totalOverflow)) {
            mockMvc.perform(post("/pesanan/create")
                            .contentType("application/json")
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400));
        }
        assertTrue(pesananPembelianService.findAll(null, null, null, null, null, null).isEmpty());
    }

    @Test
    void legacyOrderRemainsReadableWithoutStoredAmounts() {
        String id = createPesanan(10, 10).getId();
        entityManager.flush();
        entityManager.createNativeQuery("UPDATE pesanan_pembelian SET total_pesanan = NULL")
                .executeUpdate();
        entityManager.createNativeQuery("UPDATE detail_pesanan_pembelian SET subtotal = NULL")
                .executeUpdate();
        entityManager.clear();

        var response = pesananPembelianService.getDetailPesanan(id);
        assertEquals(350_000L, response.getPesanan().getTotalPesanan());
        assertEquals(List.of(100_000L, 250_000L), response.getDetailPesanan().stream()
                .map(detail -> detail.getSubtotal()).sorted().toList());
    }

    @Test
    void updateAndCancelAreBlockedAfterReceiving() {
        PesananPembelian pesanan = createPesanan(10, 10);
        List<DetailPesananPembelian> details = getDetails(pesanan);
        receive(
                pesanan,
                LocalDateTime.now().minusMinutes(1),
                List.of(received(details.getFirst(), 2, LocalDate.now().plusDays(10))));

        UpdatePesananRequest update =
                UpdatePesananRequest.builder()
                        .pemasokId(pemasok.getId())
                        .estimasiTiba(LocalDate.now().plusDays(2))
                        .createDetailPesananRequest(List.of(detail(beras.getId(), 5, 20_000)))
                        .build();
        assertThrows(
                InvalidPesananStateException.class,
                () -> pesananPembelianService.updatePesanan(update, pesanan.getId()));
        assertThrows(
                InvalidPesananStateException.class,
                () -> pesananPembelianService.deletePesanan(pesanan.getId()));
    }

    @Test
    void partialReceivingCreatesBatchesMutationsAndCompletesOrder() {
        PesananPembelian pesanan = createPesanan(10, 10);
        List<DetailPesananPembelian> details = getDetails(pesanan);
        receive(
                pesanan,
                LocalDateTime.now().minusMinutes(2),
                List.of(
                        received(details.get(0), 5, LocalDate.now().plusDays(3)),
                        rejected(details.get(1), 2)));

        assertEquals(StatusPesanan.SEBAGIAN_DITERIMA, pesanan.getStatus());
        assertEquals(1, batchPersediaanRepository.count());
        assertEquals(1, mutasiStokRepository.count());

        receive(
                pesanan,
                LocalDateTime.now().minusMinutes(1),
                List.of(
                        received(details.get(0), 5, LocalDate.now().plusDays(4)),
                        received(details.get(1), 10, LocalDate.now().plusDays(8))));

        assertEquals(StatusPesanan.SELESAI, pesanan.getStatus());
        assertEquals(3, batchPersediaanRepository.count());
        assertEquals(3, mutasiStokRepository.count());
        assertTrue(
                pesananPembelianService
                        .getDetailPesanan(pesanan.getId())
                        .getDetailPesanan()
                        .stream()
                        .allMatch(detail -> detail.getSisaJumlah() == 0));
    }

    @Test
    void rejectedOnlyReceivingDoesNotCreateStock() {
        PesananPembelian pesanan = createPesanan(10, 10);
        DetailPesananPembelian detail = getDetails(pesanan).getFirst();
        receive(pesanan, LocalDateTime.now().minusMinutes(1), List.of(rejected(detail, 3)));

        assertEquals(StatusPesanan.DIPESAN, pesanan.getStatus());
        assertEquals(0, batchPersediaanRepository.count());
        assertEquals(0, mutasiStokRepository.count());
    }

    @Test
    void receivingRejectsOverReceiveWrongExpiryAndFutureDate() {
        PesananPembelian pesanan = createPesanan(10, 10);
        DetailPesananPembelian detail = getDetails(pesanan).getFirst();
        assertThrows(
                UnprocessablePenerimaanRequestException.class,
                () ->
                        receive(
                                pesanan,
                                LocalDateTime.now().minusMinutes(1),
                                List.of(received(detail, 11, LocalDate.now().plusDays(2)))));
        assertThrows(
                UnprocessablePenerimaanRequestException.class,
                () ->
                        receive(
                                pesanan,
                                LocalDateTime.now().minusMinutes(1),
                                List.of(received(detail, 1, LocalDate.now().minusDays(1)))));
        assertThrows(
                UnprocessablePenerimaanRequestException.class,
                () ->
                        receive(
                                pesanan,
                                LocalDateTime.now().plusDays(1),
                                List.of(received(detail, 1, LocalDate.now().plusDays(2)))));
    }

    @Test
    void adjustmentMaintainsAuditTrailAndRecomputesStatus() {
        PesananPembelian pesanan = createPesanan(10, 10);
        DetailPesananPembelian detail = getDetails(pesanan).getFirst();
        receive(
                pesanan,
                LocalDateTime.now().minusMinutes(1),
                List.of(received(detail, 5, LocalDate.now().plusDays(10))));
        BatchPersediaan batch = batchPersediaanRepository.findAll().getFirst();

        MutasiStok keluar =
                mutasiStokService.createPenyesuaianStok(
                        adjustment(batch, Jenis.KELUAR, 5, "Koreksi stok fisik"));
        assertEquals(0, batch.getStokTersedia());
        assertEquals(StatusMasaSimpan.HABIS, batch.getStatusMasaSimpan());
        assertNull(keluar.getReferensiId());
        assertEquals(Alasan.PENYESUAIAN, keluar.getAlasan());

        mutasiStokService.createPenyesuaianStok(
                adjustment(batch, Jenis.MASUK, 2, "Stok ditemukan kembali"));
        assertEquals(2, batch.getStokTersedia());
        assertEquals(StatusMasaSimpan.AMAN, batch.getStatusMasaSimpan());
    }

    @Test
    void expiredStockCanBeRemovedAndIsExcludedFromSummary() {
        PesananPembelian pesanan = createPesanan(10, 10);
        DetailPesananPembelian detail = getDetails(pesanan).getFirst();
        receive(
                pesanan,
                LocalDateTime.now().minusDays(1),
                List.of(received(detail, 5, LocalDate.now().minusDays(1))));
        BatchPersediaan batch = batchPersediaanRepository.findAll().getFirst();

        assertEquals(
                0,
                batchPersediaanService
                        .findAll(dapur.getId(), null, null)
                        .getFirst()
                        .getTotalStokTersedia());
        batchPersediaanService.keluarkanStokKadaluarsa(
                batch.getId(),
                KeluarkanPersediaanRequest.builder()
                        .jumlahKeluar(5)
                        .keterangan("Dimusnahkan")
                        .build());

        assertEquals(0, batch.getStokTersedia());
        assertEquals(StatusMasaSimpan.HABIS, batch.getStatusMasaSimpan());
        MutasiStok lastMutation = mutasiStokRepository.findAll().getLast();
        assertEquals(Alasan.KADALUWARSA, lastMutation.getAlasan());
        assertEquals(Jenis.KELUAR, lastMutation.getJenis());
    }

    @Test
    void closeRequiresPartialOrderWithRemainingQuantity() {
        PesananPembelian pesanan = createPesanan(10, 10);
        assertThrows(
                InvalidPesananStateException.class,
                () -> pesananPembelianService.closePesanan(pesanan.getId()));
        receive(
                pesanan,
                LocalDateTime.now().minusMinutes(1),
                List.of(received(getDetails(pesanan).getFirst(), 5, LocalDate.now().plusDays(10))));
        pesananPembelianService.closePesanan(pesanan.getId());
        assertEquals(StatusPesanan.DITUTUP, pesanan.getStatus());
    }

    @Test
    void supplierCannotBeDeactivatedTwice() {
        pemasokService.deactivatePemasok(pemasok.getId());
        assertEquals(Status.TIDAK_AKTIF, pemasok.getStatus());
        assertThrows(
                InvalidPemasokStateException.class,
                () -> pemasokService.deactivatePemasok(pemasok.getId()));
    }

    @Test
    void masaSimpanBoundaryMatchesSpecification() {
        LocalDate today = LocalDate.of(2026, 10, 22);
        assertEquals(
                StatusMasaSimpan.HABIS,
                MasaSimpanUtil.determineStatus(0, today.plusDays(10), today));
        assertEquals(StatusMasaSimpan.KADALUWARSA, MasaSimpanUtil.determineStatus(1, today, today));
        assertEquals(
                StatusMasaSimpan.MENDEKATI_KADALUWARSA,
                MasaSimpanUtil.determineStatus(1, today.plusDays(1), today));
        assertEquals(
                StatusMasaSimpan.MENDEKATI_KADALUWARSA,
                MasaSimpanUtil.determineStatus(1, today.plusDays(7), today));
        assertEquals(
                StatusMasaSimpan.AMAN, MasaSimpanUtil.determineStatus(1, today.plusDays(8), today));
    }

    @Test
    void createEndpointReturnsActualCreatedStatus() throws Exception {
        var request =
                apap.ti._6.simbg_2406495911_be.dto.requests.pemasok.CreatePemasokRequest.builder()
                        .nama("Pemasok HTTP")
                        .alamat("Jakarta")
                        .telepon("081111111")
                        .email("http@example.com")
                        .build();
        mockMvc.perform(
                        post("/pemasok/create")
                                .contentType("application/json")
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.data[0].status").value("AKTIF"));
    }

    @Test
    void invalidNestedOrderRequestReturnsBadRequest() throws Exception {
        String request =
                """
                {
                  "dapurId": "DPR0001",
                  "pemasokId": "SUP0001",
                  "tanggalPesanan": "2026-10-22",
                  "estimasiTiba": "2026-10-23",
                  "createDetailPesananRequest": [
                    {"bahanBakuId": "BAH0001", "jumlahDipesan": 0, "hargaSatuan": 1000}
                  ]
                }
                """;
        mockMvc.perform(post("/pesanan/create").contentType("application/json").content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void homeEndpointReturnsRequiredStatisticsAndJakartaOffset() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(
                        jsonPath("$.timestamp")
                                .value(org.hamcrest.Matchers.containsString("+07:00")))
                .andExpect(jsonPath("$.data[0].jumlahPemasokAktif").isNumber())
                .andExpect(jsonPath("$.data[0].jumlahPesananBerjalan").isNumber())
                .andExpect(jsonPath("$.data[0].jumlahPenerimaanHariIni").isNumber())
                .andExpect(jsonPath("$.data[0].jumlahBatchMendekatiKadaluarsa").isNumber())
                .andExpect(jsonPath("$.data[0].jumlahBatchKadaluarsa").isNumber());
    }

    private BahanBaku saveBahan(String id, String nama, Satuan satuan, Status status) {
        return bahanBakuRepository.save(
                BahanBaku.builder()
                        .id(id)
                        .nama(nama)
                        .kategori("Test")
                        .satuan(satuan)
                        .stokMinimum(3)
                        .status(status)
                        .build());
    }

    private PesananPembelian createPesanan(double jumlahBeras, double jumlahTelur) {
        return pesananPembelianService.createPesanan(
                basePesananRequest(
                        List.of(
                                detail(beras.getId(), (long) jumlahBeras, 25_000),
                                detail(telur.getId(), (long) jumlahTelur, 10_000))));
    }

    private CreatePesananRequest basePesananRequest(List<CreateDetailPesananRequest> details) {
        return CreatePesananRequest.builder()
                .dapurId(dapur.getId())
                .pemasokId(pemasok.getId())
                .tanggalPesanan(LocalDate.now().minusDays(1))
                .estimasiTiba(LocalDate.now().plusDays(1))
                .catatan("Pesanan test")
                .createDetailPesananRequest(details)
                .build();
    }

    private CreateDetailPesananRequest detail(String bahanId, long jumlah, long hargaSatuan) {
        return CreateDetailPesananRequest.builder()
                .bahanBakuId(bahanId)
                .jumlahDipesan(jumlah)
                .hargaSatuan(hargaSatuan)
                .build();
    }

    private List<DetailPesananPembelian> getDetails(PesananPembelian pesanan) {
        return detailPesananPembelianRepository.findAllByPesananId(pesanan.getId());
    }

    private void receive(
            PesananPembelian pesanan,
            LocalDateTime tanggal,
            List<CatatDetailPenerimaanRequest> details) {
        assertNotNull(
                penerimaanBarangService.catatPenerimaan(
                        CatatPenerimaanRequest.builder()
                                .pesananId(pesanan.getId())
                                .tanggalPenerimaan(tanggal)
                                .nomorDokumen("SJ-TEST")
                                .detailPenerimaan(details)
                                .build()));
    }

    private CatatDetailPenerimaanRequest received(
            DetailPesananPembelian detail, double jumlah, LocalDate expiry) {
        return CatatDetailPenerimaanRequest.builder()
                .detailPesananId(detail.getId())
                .jumlahDiterima(jumlah)
                .jumlahDitolak(0)
                .kodeBatch("LOT-" + detail.getId() + "-" + System.nanoTime())
                .tanggalKadaluarsa(expiry)
                .build();
    }

    private CatatDetailPenerimaanRequest rejected(DetailPesananPembelian detail, double jumlah) {
        return CatatDetailPenerimaanRequest.builder()
                .detailPesananId(detail.getId())
                .jumlahDiterima(0)
                .jumlahDitolak(jumlah)
                .alasanPenolakan("Tidak layak")
                .build();
    }

    private CreatePenyesuaianStokRequest adjustment(
            BatchPersediaan batch, Jenis jenis, double jumlah, String keterangan) {
        return CreatePenyesuaianStokRequest.builder()
                .dapurId(batch.getDapur().getId())
                .bahanId(batch.getBahanBaku().getId())
                .batchId(batch.getId())
                .jenisPenyesuaian(jenis)
                .jumlah(jumlah)
                .keterangan(keterangan)
                .build();
    }
}
