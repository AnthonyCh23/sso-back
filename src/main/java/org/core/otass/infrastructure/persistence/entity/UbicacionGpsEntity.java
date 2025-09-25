package org.core.otass.infrastructure.persistence.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "UbicacionGps")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class UbicacionGpsEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nUbicacionGpsId")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nDispositivoId")
    private DispositivoMovilEntity dispositivo;

    @Column(name = "nLatitud", precision = 10, scale = 8, nullable = false)
    private BigDecimal latitud;

    @Column(name = "nLongitud", precision = 11, scale = 8, nullable = false)
    private BigDecimal longitud;

    @Column(name = "nVelocidad", precision = 10, scale = 2)
    private BigDecimal velocidad;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

}
