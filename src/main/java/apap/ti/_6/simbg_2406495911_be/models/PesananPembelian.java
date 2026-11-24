package apap.ti._6.simbg_2406495911_be.models;

import apap.ti._6.simbg_2406495911_be.dto.responses.pesananpembelian.PesananPembelianResponse;
import apap.ti._6.simbg_2406495911_be.enums.pesananpembelian.StatusPesanan;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import org.hibernate.annotations.Formula;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "pesanan_pembelian")
public class PesananPembelian extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pemasok_id", nullable = false)
    private Pemasok pemasok;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dapur_id", nullable = false)
    private Dapur dapur;

    @Column(name = "tanggal_pesan", nullable = false)
    private LocalDate tanggalPesan;

    @Column(
            name = "estimasi_tiba",
            nullable = false,
            check =
                    @CheckConstraint(
                            name = "estimasi_tiba_cannot_above_tanggal_pesan",
                            constraint = "estimasi_tiba >= tanggal_pesan"))
    private LocalDate estimasiTiba;

    @Column(name = "total_pesanan")
    private Long totalPesanan;

    // Pesanan lama belum memiliki kolom total saat dibuat.
    @Formula(
            """
                CASE WHEN total_pesanan IS NULL THEN
                    (SELECT COALESCE(SUM(dp.jumlah_dipesan * dp.harga_satuan), 0)
                     FROM detail_pesanan_pembelian dp
                     WHERE dp.pesanan_id = id)
                END
            """)
    private Long totalPesananLama;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPesanan status;

    @Column(nullable = true, length = 255)
    private String catatan;

    public long getTotalPesanan() {
        if (totalPesanan != null) {
            return totalPesanan;
        }
        return totalPesananLama == null ? 0 : totalPesananLama;
    }

    public PesananPembelianResponse toResponse() {
        return PesananPembelianResponse.builder()
                .id(id)
                .pemasok(pemasok.toResponse())
                .dapur(dapur.toResponse())
                .tanggalPesan(tanggalPesan)
                .estimasiTiba(estimasiTiba)
                .totalPesanan(getTotalPesanan())
                .status(status)
                .catatan(catatan)
                .build();
    }

    public void updatePesanan(Pemasok newPemasok, LocalDate newEstimasiTiba, String newCatatan) {
        this.setPemasok(newPemasok);
        this.setEstimasiTiba(newEstimasiTiba);
        this.setCatatan(newCatatan);
        this.setUpdatedAt(LocalDateTime.now());
    }
}
