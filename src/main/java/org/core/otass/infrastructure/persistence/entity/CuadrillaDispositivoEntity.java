package org.core.otass.infrastructure.persistence.entity;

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
@Table(name = "CuadrillaDispositivo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CuadrillaDispositivoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nCuadrillaDispositivoId")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nCuadrillaId")
    private CuadrillaOrdenEntity cuadrilla;

    @Column(name = "nUsuarioEncargadoId")
    private Integer usuarioEncargadoId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nDispositivoId")
    private DispositivoMovilEntity dispositivo;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;
}
