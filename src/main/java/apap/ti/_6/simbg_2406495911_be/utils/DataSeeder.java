package apap.ti._6.simbg_2406495911_be.utils;

import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.enums.TipeModel;
import apap.ti._6.simbg_2406495911_be.enums.bahanbaku.Satuan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Alasan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Jenis;
import apap.ti._6.simbg_2406495911_be.enums.pesananpembelian.StatusPesanan;
import apap.ti._6.simbg_2406495911_be.models.BahanBaku;
import apap.ti._6.simbg_2406495911_be.models.BatchPersediaan;
import apap.ti._6.simbg_2406495911_be.models.Dapur;
import apap.ti._6.simbg_2406495911_be.models.DetailPenerimaanBarang;
import apap.ti._6.simbg_2406495911_be.models.DetailPesananPembelian;
import apap.ti._6.simbg_2406495911_be.models.MutasiStok;
import apap.ti._6.simbg_2406495911_be.models.Pemasok;
import apap.ti._6.simbg_2406495911_be.models.PenerimaanBarang;
import apap.ti._6.simbg_2406495911_be.models.PesananPembelian;
import apap.ti._6.simbg_2406495911_be.repositories.BahanBakuRepository;
import apap.ti._6.simbg_2406495911_be.repositories.BatchPersediaanRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DapurRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DetailPenerimaanBarangRepository;
import apap.ti._6.simbg_2406495911_be.repositories.DetailPesananPembelianRepository;
import apap.ti._6.simbg_2406495911_be.repositories.MutasiStokRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PemasokRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PenerimaanBarangRepository;
import apap.ti._6.simbg_2406495911_be.repositories.PesananPembelianRepository;

import jakarta.transaction.Transactional;

import net.datafaker.Faker;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements CommandLineRunner {
    private final DapurRepository dapurRepository;
    private final PemasokRepository pemasokRepository;
    private final PesananPembelianRepository pesananPembelianRepository;
    private final BahanBakuRepository bahanBakuRepository;
    private final DetailPesananPembelianRepository detailPesananPembelianRepository;
    private final PenerimaanBarangRepository penerimaanBarangRepository;
    private final DetailPenerimaanBarangRepository detailPenerimaanBarangRepository;
    private final BatchPersediaanRepository batchPersediaanRepository;
    private final MutasiStokRepository mutasiStokRepository;

    public DataSeeder(
            DapurRepository dapurRepository,
            PemasokRepository pemasokRepository,
            PesananPembelianRepository pesananPembelianRepository,
            BahanBakuRepository bahanBakuRepository,
            DetailPesananPembelianRepository detailPesananPembelianRepository,
            PenerimaanBarangRepository penerimaanBarangRepository,
            DetailPenerimaanBarangRepository detailPenerimaanBarangRepository,
            BatchPersediaanRepository batchPersediaanRepository,
            MutasiStokRepository mutasiStokRepository) {
        this.dapurRepository = dapurRepository;
        this.pemasokRepository = pemasokRepository;
        this.pesananPembelianRepository = pesananPembelianRepository;
        this.bahanBakuRepository = bahanBakuRepository;
        this.detailPesananPembelianRepository = detailPesananPembelianRepository;
        this.penerimaanBarangRepository = penerimaanBarangRepository;
        this.detailPenerimaanBarangRepository = detailPenerimaanBarangRepository;
        this.batchPersediaanRepository = batchPersediaanRepository;
        this.mutasiStokRepository = mutasiStokRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (dapurRepository.count() > 0
                || pemasokRepository.count() > 0
                || bahanBakuRepository.count() > 0
                || pesananPembelianRepository.count() > 0) {
            return;
        }

        Faker faker = new Faker(Locale.of("id"));
        List<Dapur> dapur = seedDapur(faker);
        List<Pemasok> pemasok = seedPemasok(faker);
        List<BahanBaku> bahan = seedBahanBaku(faker);
        seedTransaksi(dapur.getFirst(), pemasok.getFirst(), bahan);
    }

    private List<Dapur> seedDapur(Faker faker) {
        List<Dapur> result = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Dapur dapur =
                    Dapur.builder()
                            .id(IdFactory.generateId(TipeModel.DAPUR, i))
                            .nama("SPPG " + faker.address().cityName())
                            .lokasi(faker.address().fullAddress())
                            .status(i == 5 ? Status.TIDAK_AKTIF : Status.AKTIF)
                            .build();
            result.add(dapurRepository.save(dapur));
        }
        return result;
    }

    private List<Pemasok> seedPemasok(Faker faker) {
        List<Pemasok> result = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Pemasok pemasok =
                    Pemasok.builder()
                            .id(IdFactory.generateId(TipeModel.PEMASOK, i))
                            .nama(faker.company().name())
                            .alamat(faker.address().fullAddress())
                            .telepon(faker.phoneNumber().phoneNumber())
                            .email(faker.internet().emailAddress())
                            .status(i == 5 ? Status.TIDAK_AKTIF : Status.AKTIF)
                            .build();
            result.add(pemasokRepository.save(pemasok));
        }
        return result;
    }

    private List<BahanBaku> seedBahanBaku(Faker faker) {
        List<BahanBaku> result = new ArrayList<>();
        for (int i = 1; i <= 8; i++) {
            BahanBaku bahan =
                    BahanBaku.builder()
                            .id(IdFactory.generateId(TipeModel.BAHAN_BAKU, i))
                            .nama(faker.food().ingredient())
                            .kategori(i % 2 == 0 ? "Protein" : "Karbohidrat")
                            .satuan(Satuan.values()[(i - 1) % Satuan.values().length])
                            .stokMinimum(15)
                            .status(i == 8 ? Status.TIDAK_AKTIF : Status.AKTIF)
                            .build();
            result.add(bahanBakuRepository.save(bahan));
        }
        return result;
    }

    private void seedTransaksi(Dapur dapur, Pemasok pemasok, List<BahanBaku> bahan) {
        PesananPembelian pesanan =
                PesananPembelian.builder()
                        .id("PO0001")
                        .dapur(dapur)
                        .pemasok(pemasok)
                        .tanggalPesan(LocalDate.now().minusDays(2))
                        .estimasiTiba(LocalDate.now())
                        .totalPesanan(1_200_000L)
                        .status(StatusPesanan.SEBAGIAN_DITERIMA)
                        .catatan("Pesanan contoh partial receiving")
                        .build();
        pesanan = pesananPembelianRepository.save(pesanan);

        List<DetailPesananPembelian> details = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            DetailPesananPembelian detail =
                    DetailPesananPembelian.builder()
                            .id(IdFactory.generateId(TipeModel.DETAIL_PESANAN_PEMBELIAN, i))
                            .pesanan(pesanan)
                            .bahanBaku(bahan.get(i - 1))
                            .jumlahDipesan(20)
                            .hargaSatuan(20_000)
                            .subtotal(400_000L)
                            .build();
            details.add(detailPesananPembelianRepository.save(detail));
        }

        PenerimaanBarang penerimaan =
                PenerimaanBarang.builder()
                        .id("RCV0001")
                        .pesanan(pesanan)
                        .tanggalTerima(LocalDateTime.now().minusHours(1))
                        .nomorDokumen("SJ-CONTOH-001")
                        .catatan("Penerimaan contoh")
                        .build();
        penerimaan = penerimaanBarangRepository.save(penerimaan);

        LocalDate[] expiries =
                new LocalDate[] {
                    LocalDate.now().minusDays(1),
                    LocalDate.now().plusDays(3),
                    LocalDate.now().plusDays(10)
                };
        for (int i = 1; i <= 3; i++) {
            DetailPenerimaanBarang detailPenerimaan =
                    DetailPenerimaanBarang.builder()
                            .id(IdFactory.generateId(TipeModel.DETAIL_PENERIMAAN_BARANG, i))
                            .penerimaan(penerimaan)
                            .detailPesanan(details.get(i - 1))
                            .jumlahDiterima(10)
                            .jumlahDitolak(0)
                            .kodeBatch(String.format("LOT-%03d", i))
                            .tanggalKadaluarsa(expiries[i - 1])
                            .build();
            detailPenerimaan = detailPenerimaanBarangRepository.save(detailPenerimaan);

            BatchPersediaan batch =
                    BatchPersediaan.builder()
                            .id(IdFactory.generateId(TipeModel.BATCH_PERSEDIAAN, i))
                            .dapur(dapur)
                            .bahanBaku(details.get(i - 1).getBahanBaku())
                            .detailPenerimaanBarang(detailPenerimaan)
                            .kodeBatch(detailPenerimaan.getKodeBatch())
                            .tanggalMasuk(penerimaan.getTanggalTerima())
                            .tanggalKadaluarsa(expiries[i - 1])
                            .stokAwal(10)
                            .stokTersedia(10)
                            .statusMasaSimpan(
                                    MasaSimpanUtil.determineStatus(
                                            10, expiries[i - 1], LocalDate.now()))
                            .build();
            batch = batchPersediaanRepository.save(batch);

            MutasiStok mutasi =
                    MutasiStok.builder()
                            .id(IdFactory.generateId(TipeModel.MUTASI_STOK, i))
                            .batchPersediaan(batch)
                            .tanggalMutasi(penerimaan.getTanggalTerima())
                            .jenis(Jenis.MASUK)
                            .jumlah(10)
                            .alasan(Alasan.PENERIMAAN)
                            .stokSebelum(0)
                            .stokSesudah(10)
                            .referensiId(detailPenerimaan.getId())
                            .keterangan("Penerimaan barang")
                            .dilakukanOleh("SISTEM")
                            .namaPelaku("SISTEM")
                            .build();
            mutasiStokRepository.save(mutasi);
        }
    }
}
