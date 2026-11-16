package apap.ti._6.simbg_2406495911_be.models;

import apap.ti._6.simbg_2406495911_be.dto.responses.bahanbaku.BahanBakuResponse;
import apap.ti._6.simbg_2406495911_be.enums.Status;
import apap.ti._6.simbg_2406495911_be.enums.bahanbaku.Satuan;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.validation.constraints.PositiveOrZero;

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
@Table(name = "bahan_baku")
public class BahanBaku extends BaseEntity {

    @Column(nullable = false)
    private String nama;

    @Column(nullable = false)
    private String kategori;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Satuan satuan;

    @Column(
            nullable = false,
            name = "stok_minimum",
            check =
                    @CheckConstraint(
                            name = "stok_minimun_cannot_negative",
                            constraint = "stok_minimum >= 0"))
    @PositiveOrZero(message = "Stok minimum tidak boleh negative")
    private double stokMinimum;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    public BahanBakuResponse toResponse() {
        return BahanBakuResponse.builder()
                .id(id)
                .nama(nama)
                .kategori(kategori)
                .status(status)
                .stokMinimum(stokMinimum)
                .satuan(satuan)
                .build();
    }
}
