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

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "AdjuntoOrdenTrabajoCuadrilla")
public class AdjuntoOrdenTrabajoCuadrillaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nAdjuntoOrdenTrabajoCuadrillaId")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nOrdenTrabajoId", nullable = false)
    private OrdenTrabajoEntity ordenTrabajo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nCuadrillaId", nullable = false)
    private CuadrillaOrdenEntity cuadrilla;

    @Column(name = "cFormato", length = 4)
    private String formato;

    @Column(name = "cArchivo", length = 25)
    private String archivo;

    @Column(name = "cNombreOriginalArchivo", length = 255)
    private String nombreOriginalArchivo;

    @Column(name = "nCorrelativo")
    private Integer correlativo;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;
    
    @Column(name = "bEsFilePadron")
    private boolean esFilePadron;
}
