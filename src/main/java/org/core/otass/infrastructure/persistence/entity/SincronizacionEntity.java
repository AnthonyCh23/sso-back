package org.core.otass.infrastructure.persistence.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "Sincronizacion")
public class SincronizacionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nSincronizacionId")
    private Integer id;

    @Column(name = "cTipo", nullable = false)
    private String tipo; // Ej: "MATERIALES"

    @Column(name = "cEstado", nullable = false)
    private String estado; // PENDIENTE, EN_PROCESO, COMPLETADO, ERROR

    @Column(name = "nUsuarioId")
    private Integer usuarioId;

    @Column(name = "cMensaje")
    private String mensaje; // Detalle opcional

    @Column(name = "dFechaInicio", nullable = false)
    private LocalDateTime fechaInicio;
    
    @Column(name = "dFechaFin")
    private LocalDateTime fechaFin;

    @Column(name = "nTotalRegistros")
    private Integer totalRegistros;

    @Column(name = "nProcesados")
    private Integer procesados;

    @Column(name = "nPorcentaje")
    private Double porcentaje;

}
