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

import org.hibernate.annotations.DynamicUpdate;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Entity
@DynamicUpdate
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

    @Column(name = "updated_at_mbg1")
    private Instant updatedAtMbg1;

    // PostgreSQL timestamps store microseconds. Keep the remaining nanoseconds for the sync cursor.
    @Column(name = "updated_at_mbg1_nano_remainder")
    private Integer updatedAtMbg1NanoRemainder;

    public void setUpdatedAtMbg1(Instant waktu) {
        updatedAtMbg1 = waktu.truncatedTo(ChronoUnit.MICROS);
        updatedAtMbg1NanoRemainder = waktu.getNano() % 1_000;
    }

    public Instant getUpdatedAtMbg1() {
        return updatedAtMbg1NanoRemainder == null ? updatedAtMbg1
                : updatedAtMbg1.plusNanos(updatedAtMbg1NanoRemainder);
    }

    public Instant batasBawahUpdatedAtMbg1() {
        if (updatedAtMbg1 == null) {
            return null;
        }
        // Older rows may have rounded up. Replay the preceding microsecond until a full sync repairs the cursor.
        return updatedAtMbg1NanoRemainder == null ? updatedAtMbg1.minus(1, ChronoUnit.MICROS) : getUpdatedAtMbg1();
    }

    public BahanBakuResponse toResponse() {
        return BahanBakuResponse.builder()
                .id(id)
                .nama(nama)
                .kategori(kategori)
                .status(status == Status.TIDAK_AKTIF ? "NONAKTIF" : status.name())
                .stokMinimum(stokMinimum)
                .satuan(satuan)
                .build();
    }
}
