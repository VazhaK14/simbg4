package apap.ti._6.simbg_2406495911_be.models;

import apap.ti._6.simbg_2406495911_be.dto.responses.pesananpembelian.DetailPesananPembelianResponse;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Positive;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Entity
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "detail_pesanan_pembelian")
public class DetailPesananPembelian extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "pesanan_id")
    private PesananPembelian pesanan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "bahan_baku_id")
    private BahanBaku bahanBaku;

    @Column(
            nullable = false,
            name = "jumlah_dipesan",
            check =
                    @CheckConstraint(
                            name = "jumlah_dipesan_more_than_zero",
                            constraint = "jumlah_dipesan > 0"))
    @Positive(message = "Jumlah dipesan harus bilangan positif")
    private double jumlahDipesan;

    @Column(
            nullable = false,
            name = "harga_satuan",
            check =
                    @CheckConstraint(
                            name = "harga_satuan_more_than_zero",
                            constraint = "harga_satuan > 0"))
    @Positive(message = "harga satuan harus bilangan positif")
    private long hargaSatuan;

    @Column(name = "subtotal")
    private Long subtotal;

    public long getSubtotal() {
        return subtotal == null ? (long) (jumlahDipesan * hargaSatuan) : subtotal;
    }

    public DetailPesananPembelianResponse toResponse() {
        return DetailPesananPembelianResponse.builder()
                .id(id)
                .bahanBaku(bahanBaku.toResponse())
                .jumlahDipesan(jumlahDipesan)
                .hargaSatuan(hargaSatuan)
                .subtotal(getSubtotal())
                .jumlahDiterima(0)
                .sisaJumlah(jumlahDipesan)
                .build();
    }
}
