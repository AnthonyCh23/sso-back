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
@Table(name = "Alarma")
@Schema(description = "Entidad Alarma que representa las alarmas")
public class AlarmaEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nAlarmaId")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "nEpsId", referencedColumnName = "nEpsId")
    private EpsEntity eps;

    @Column(unique = true, name = "cNombre")
    private String nombre;

    @Column(name = "cDescripcion")
    private String descripcion;

    @Column(name = "cAccionesCorrectivas")
    private String accionesCorrectivas;

    @ManyToOne
    @JoinColumn(name = "nTipoAlarmaId", referencedColumnName = "nMaestroTipoId")
    private MaestroTipoEntity tipoAlarma;

    @ManyToOne
    @JoinColumn(name = "nTipoComunicacionId", referencedColumnName = "nMaestroTipoId")
    private MaestroTipoEntity tipoComunicacion;

    @ManyToOne
    @JoinColumn(name = "nEventoAlarmaId", referencedColumnName = "nEventoId")
    private EventoEntity evento;

    @ManyToOne
    @JoinColumn(name = "nEstadoAlarmaId", referencedColumnName = "nMaestroEstadoId")
    private MaestroEstadoEntity estado;

    @ManyToOne
    @JoinColumn(name = "nUsuarioRegistraId", referencedColumnName = "nUsuarioId")
    private UsuarioEntity usuarioRegistra;

    @ManyToOne
    @JoinColumn(name = "nUsuarioActualizaId", referencedColumnName = "nUsuarioId")
    private UsuarioEntity usuarioActualiza;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @Column(name = "dFechaCreacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

    @Column(name = "cNombreInterno")
    private String nombreInterno;
    
    @Column(name = "cCodigo")
    private String codigo;
}
