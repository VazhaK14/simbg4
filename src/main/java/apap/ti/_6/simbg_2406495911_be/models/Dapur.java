package apap.ti._6.simbg_2406495911_be.models;

import apap.ti._6.simbg_2406495911_be.dto.responses.dapur.DapurResponse;
import apap.ti._6.simbg_2406495911_be.enums.Status;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import org.hibernate.annotations.DynamicUpdate;

@Entity
@DynamicUpdate
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "dapur")
public class Dapur extends BaseEntity {

    @Column(nullable = false)
    private String nama;

    @Column(nullable = false)
    private String lokasi;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @Column(name = "direplikasi_simbg3")
    private Boolean direplikasiSimbg3;

    public DapurResponse toResponse() {
        return DapurResponse.builder()
                .id(id).nama(nama).lokasi(lokasi).status(status).updatedAt(updatedAt).build();
    }
}
