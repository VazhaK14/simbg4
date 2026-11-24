package apap.ti._6.simbg_2406495911_be.models;

import apap.ti._6.simbg_2406495911_be.enums.pemakaian.StatusPemakaian;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter
@SuperBuilder
@NoArgsConstructor
@Table(
        name = "pemakaian_bahan",
        indexes =
                @Index(
                        name = "idx_pemakaian_bahan_dapur_menu",
                        columnList = "dapur_id, menu_siklus_id"))
public class PemakaianBahan extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dapur_id", nullable = false)
    private Dapur dapur;

    @Column(name = "menu_siklus_id", nullable = false)
    private String menuSiklusId;

    private String namaMenu;
    private LocalDate tanggalProduksi;
    private Integer jumlahPorsi;
    private String dibuatOleh;
    private String namaPembuat;
    private String dikonfirmasiOleh;
    private String namaPengonfirmasi;
    private LocalDateTime dikonfirmasiAt;

    @Column(columnDefinition = "text")
    private String alasanPembatalan;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPemakaian status;

    public void konfirmasi(String pelakuId, String namaPelaku, LocalDateTime waktu) {
        finalisasi(StatusPemakaian.DIKONFIRMASI, pelakuId, namaPelaku, waktu);
    }

    public void batalkan(String alasan, String pelakuId, String namaPelaku, LocalDateTime waktu) {
        alasanPembatalan = alasan;
        finalisasi(StatusPemakaian.DIBATALKAN, pelakuId, namaPelaku, waktu);
    }

    private void finalisasi(
            StatusPemakaian statusBaru, String pelakuId, String namaPelaku, LocalDateTime waktu) {
        status = statusBaru;
        dikonfirmasiOleh = pelakuId;
        namaPengonfirmasi = namaPelaku;
        dikonfirmasiAt = waktu;
    }
}
