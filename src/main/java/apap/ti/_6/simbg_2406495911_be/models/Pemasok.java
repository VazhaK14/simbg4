package apap.ti._6.simbg_2406495911_be.models;

import apap.ti._6.simbg_2406495911_be.dto.responses.pemasok.PemasokResponse;
import apap.ti._6.simbg_2406495911_be.enums.Status;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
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
@Table(name = "pemasok")
public class Pemasok extends BaseEntity {

    @Column(nullable = false)
    private String nama;

    @Column(nullable = false)
    private String alamat;

    @Column(nullable = false)
    private String telepon;

    @Column(nullable = true)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private Status status = Status.AKTIF;

    public PemasokResponse toResponse() {
        return PemasokResponse.builder()
                .id(id)
                .nama(nama)
                .alamat(alamat)
                .telepon(telepon)
                .email(email)
                .status(status)
                .build();
    }

    public void deactivatePemasok() {
        this.setStatus(Status.TIDAK_AKTIF);
        this.setUpdatedAt(LocalDateTime.now());
    }

    public void updatePemasok(
            String newNama, String newTelepon, String newAlamat, String newEmail) {
        this.setNama(newNama);
        this.setTelepon(newTelepon);
        this.setAlamat(newAlamat);
        this.setEmail(newEmail);
        this.setUpdatedAt(LocalDateTime.now());
    }
}
