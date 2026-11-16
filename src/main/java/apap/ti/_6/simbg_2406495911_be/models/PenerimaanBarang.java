package apap.ti._6.simbg_2406495911_be.models;

import apap.ti._6.simbg_2406495911_be.dto.responses.penerimaanbarang.PenerimaanBarangResponse;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Entity
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "penerimaan_barang")
public class PenerimaanBarang extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pesanan_id", nullable = false)
    private PesananPembelian pesanan;

    @Column(name = "tanggal_terima", nullable = false)
    private LocalDateTime tanggalTerima;

    @Column(name = "nomor_dokumen", nullable = true)
    private String nomorDokumen;

    @Column(nullable = true, length = 255)
    private String catatan;

    public PenerimaanBarangResponse toResponse() {
        return PenerimaanBarangResponse.builder()
                .id(id)
                .pesananId(pesanan.getId())
                .namaPemasok(pesanan.getPemasok().getNama())
                .namaDapur(pesanan.getDapur().getNama())
                .tanggalTerima(tanggalTerima)
                .nomorDokumen(nomorDokumen)
                .catatan(catatan)
                .jumlahJenisDiterima(0)
                .build();
    }
}
