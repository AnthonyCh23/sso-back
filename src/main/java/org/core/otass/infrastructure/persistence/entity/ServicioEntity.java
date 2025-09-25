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
@Table(name = "Servicio")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ServicioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nServicioId")
    private Integer id;

    @Column(name = "cNombre")
    private String nombre;

    @Column(name = "cCodigo")
    private String codigo;

    @Column(name = "cDescripcion")
    private String descripcion;

    @ManyToOne
    @JoinColumn(name = "nTipoServicioId", referencedColumnName = "nTipoServicioId")
    private TipoServicioEntity tipoServicio;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

    @Column(name = "cTiempoEstimadoAtencion")
    private String tiempoEstimadoAtencion; 

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nModoServicioId", referencedColumnName = "nModoServicioId")
    private ModoServicioEntity modoServicio; 
}
