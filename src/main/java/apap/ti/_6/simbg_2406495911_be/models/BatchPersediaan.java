package apap.ti._6.simbg_2406495911_be.models;

import apap.ti._6.simbg_2406495911_be.dto.responses.batchpersediaan.BatchPersediaanResponse;
import apap.ti._6.simbg_2406495911_be.enums.batchpersediaan.StatusMasaSimpan;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "batch_persediaan")
public class BatchPersediaan extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "dapur_id")
    private Dapur dapur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "bahan_baku_id")
    private BahanBaku bahanBaku;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "detail_penerimaan_id")
    private DetailPenerimaanBarang detailPenerimaanBarang;

    @Column(nullable = false, name = "kode_batch")
    private String kodeBatch;

    @Column(nullable = false, name = "tanggal_masuk")
    private LocalDateTime tanggalMasuk;

    @Column(nullable = false, name = "tanggal_kadaluarsa")
    private LocalDate tanggalKadaluarsa;

    @Column(
            nullable = false,
            name = "stok_awal",
            check =
                    @CheckConstraint(
                            name = "stok_awal_more_than_zero",
                            constraint = "stok_awal > 0"))
    @Positive(message = "Stok awal harus lebih dari 0")
    private double stokAwal;

    @Column(
            nullable = false,
            name = "stok_tersedia",
            check =
                    @CheckConstraint(
                            name = "stok_tersedia_cannot_negative",
                            constraint = "stok_tersedia >= 0"))
    @PositiveOrZero(message = "Stok tersedia tidak boleh negative")
    private double stokTersedia;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "status_masa_simpan")
    private StatusMasaSimpan statusMasaSimpan;

    public BatchPersediaanResponse toResponse() {
        return BatchPersediaanResponse.builder()
                .id(id)
                .dapur(dapur.toResponse())
                .bahanBaku(bahanBaku.toResponse())
                .detailPenerimaanId(detailPenerimaanBarang.getId())
                .kodeBatch(kodeBatch)
                .tanggalMasuk(tanggalMasuk)
                .tanggalKadaluarsa(tanggalKadaluarsa)
                .stokAwal(stokAwal)
                .stokTersedia(stokTersedia)
                .statusMasaSimpan(statusMasaSimpan)
                .build();
    }

    public void updateBatchPersediaan(
            Dapur newDapur,
            BahanBaku newBahanBaku,
            DetailPenerimaanBarang newDetailPenerimaanbarang,
            String newKodeBatch,
            LocalDateTime newTanggalMasuk,
            LocalDate newTanggalKadaluarsa,
            double stokAwal,
            double stokTersedia,
            StatusMasaSimpan statusMasaSimpan) {
        this.dapur = newDapur;
        this.bahanBaku = newBahanBaku;
        this.detailPenerimaanBarang = newDetailPenerimaanbarang;
        this.kodeBatch = newKodeBatch;
        this.tanggalMasuk = newTanggalMasuk;
        this.tanggalKadaluarsa = newTanggalKadaluarsa;
        this.stokAwal = stokAwal;
        this.stokTersedia = stokTersedia;
        this.statusMasaSimpan = statusMasaSimpan;
    }
}
