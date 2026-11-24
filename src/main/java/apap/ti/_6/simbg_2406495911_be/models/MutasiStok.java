package apap.ti._6.simbg_2406495911_be.models;

import apap.ti._6.simbg_2406495911_be.dto.responses.mutasistok.MutasiStokResponse;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Alasan;
import apap.ti._6.simbg_2406495911_be.enums.mutasistok.Jenis;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import org.hibernate.annotations.Immutable;

import java.time.LocalDateTime;

@Entity
@Immutable
@Getter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "mutasi_stok")
public class MutasiStok extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "batch_id")
    private BatchPersediaan batchPersediaan;

    @Column(nullable = false, name = "tanggal_mutasi")
    private LocalDateTime tanggalMutasi;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Jenis jenis;

    @Column(
            nullable = false,
            check = @CheckConstraint(name = "jumlah_should_more_than_0", constraint = "jumlah > 0"))
    @Positive(message = "Jumlah harus positif")
    private double jumlah;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Alasan alasan;

    @Column(nullable = false, name = "stok_sebelum")
    @PositiveOrZero(message = "Stok sebelum tidak boleh negative")
    private double stokSebelum;

    @PositiveOrZero(message = "Stok sesudah tidak boleh negative")
    @Column(
            nullable = false,
            name = "stok_sesudah",
            check =
                    @CheckConstraint(
                            name = "stok_sesudah_should_more_than_0",
                            constraint = "stok_sesudah >= 0"))
    private double stokSesudah;

    @Column(nullable = true, name = "referensi_id")
    private String referensiId;

    @Column(nullable = true)
    private String keterangan;

    @Column(name = "dilakukan_oleh")
    private String dilakukanOleh;

    @Column(name = "nama_pelaku")
    private String namaPelaku;

    public MutasiStokResponse toResponse() {
        return MutasiStokResponse.builder()
                .id(id)
                .batchId(batchPersediaan.getId())
                .dapurId(batchPersediaan.getDapur().getId())
                .namaDapur(batchPersediaan.getDapur().getNama())
                .bahanBakuId(batchPersediaan.getBahanBaku().getId())
                .namaBahan(batchPersediaan.getBahanBaku().getNama())
                .tanggalMutasi(tanggalMutasi)
                .jenis(jenis)
                .jumlah(jumlah)
                .alasan(alasan)
                .stokSebelum(stokSebelum)
                .stokSesudah(stokSesudah)
                .referensiId(referensiId)
                .keterangan(keterangan)
                .dilakukanOleh(dilakukanOleh)
                .namaPelaku(namaPelaku)
                .build();
    }
}
