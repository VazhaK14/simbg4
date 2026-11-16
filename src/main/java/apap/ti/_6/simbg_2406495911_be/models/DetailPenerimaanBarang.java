package apap.ti._6.simbg_2406495911_be.models;

import apap.ti._6.simbg_2406495911_be.dto.responses.penerimaanbarang.DetailPenerimaanBarangResponse;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.PositiveOrZero;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Entity
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "detail_penerimaan_barang")
public class DetailPenerimaanBarang extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "penerimaan_id")
    private PenerimaanBarang penerimaan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "detail_pesanan_id")
    private DetailPesananPembelian detailPesanan;

    @Column(
            nullable = false,
            name = "jumlah_diterima",
            check =
                    @CheckConstraint(
                            name = "jumlah_diterima_cannot_negative",
                            constraint = "jumlah_diterima >= 0"))
    @PositiveOrZero(message = "jumlah diterima tidak boleh negative")
    private double jumlahDiterima;

    @Column(
            nullable = false,
            name = "jumlah_ditolak",
            check =
                    @CheckConstraint(
                            name = "jumlah_ditolak_cannot_negative",
                            constraint = "jumlah_ditolak >= 0"))
    @PositiveOrZero(message = "jumlah ditolak tidak boleh negative")
    private double jumlahDitolak;

    @Column(
            nullable = true,
            name = "alasan_penolakan",
            check =
                    @CheckConstraint(
                            name = "alasan_penolakan_required_if_jumlah_ditolak_not_zero",
                            constraint = "jumlah_ditolak <= 0 OR alasan_penolakan IS NOT NULL"))
    private String alasanPenolakan;

    @Column(
            nullable = true,
            name = "kode_batch",
            check =
                    @CheckConstraint(
                            name = "kode_batch_required_if_jumlah_diterima_not_zero",
                            constraint = "jumlah_diterima <= 0 OR kode_batch IS NOT NULL"))
    private String kodeBatch;

    @Column(
            nullable = true,
            name = "tanggal_kadaluarsa",
            check =
                    @CheckConstraint(
                            name = "tanggal_kadaluarsa_required_if_jumlah_diterima_not_zero",
                            constraint = "jumlah_diterima <= 0 OR tanggal_kadaluarsa IS NOT NULL"))
    private LocalDate tanggalKadaluarsa;

    public DetailPenerimaanBarangResponse toResponse() {
        return DetailPenerimaanBarangResponse.builder()
                .id(id)
                .detailPesananId(detailPesanan.getId())
                .bahanBaku(detailPesanan.getBahanBaku().toResponse())
                .jumlahDiterima(jumlahDiterima)
                .jumlahDitolak(jumlahDitolak)
                .alasanPenolakan(alasanPenolakan)
                .kodeBatch(kodeBatch)
                .tanggalKadaluarsa(tanggalKadaluarsa)
                .batchId(null)
                .build();
    }
}
