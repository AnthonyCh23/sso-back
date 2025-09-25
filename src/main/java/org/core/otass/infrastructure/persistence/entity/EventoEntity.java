package org.core.otass.infrastructure.persistence.entity;

import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "Evento")
@Schema(description = "Entidad Evento que representa los eventos de una alarma")
public class EventoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID único del Evento", example = "1")
    @Column(name = "nEventoId")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "nEpsId", referencedColumnName = "nEpsId")
    private EpsEntity eps;

    @Column(name = "cNombre")
    private String nombre;

    @Column(name = "cCodigo")
    private String codigo;

    @Column(name = "cDescripcion")
    private String descripcion;

    @Column(name = "cIdentificador")
    private String identificador;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @Column(name = "dFechaCreacion")
    private LocalDateTime feachaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

    @ManyToOne
    @JoinColumn(name = "nMaestroTipoId", referencedColumnName = "nMaestroTipoId")
    private MaestroTipoEntity tipoAlarma;
    
    @Column(name = "bHabilitaCambioEstado")
    private Boolean habilitaCambioEstado;
}