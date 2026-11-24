package apap.ti._6.simbg_2406495911_be.models;

import apap.ti._6.simbg_2406495911_be.enums.bahanbaku.Satuan;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "detail_pemakaian_bahan")
public class DetailPemakaianBahan extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pemakaian_id", nullable = false)
    private PemakaianBahan pemakaianBahan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bahan_baku_id", nullable = false)
    private BahanBaku bahanBaku;

    @Column(nullable = false)
    private double jumlahKebutuhan;

    @Column(nullable = false)
    private double jumlahDipakai;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Satuan satuan;
}
