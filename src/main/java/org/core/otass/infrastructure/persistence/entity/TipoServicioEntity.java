package org.core.otass.infrastructure.persistence.entity;

import java.time.LocalDateTime;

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
@Table(name = "TipoServicio")
public class TipoServicioEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nTipoServicioId")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "nEpsId", referencedColumnName = "nEpsId")
    private EpsEntity epsEntity;

    @Column(name = "cNombre")
    private String nombre;

    @Column(name = "cCodigo", nullable = false, length = 4)
    private String codigo;

    @Column(name = "cDescripcion")
    private String descripcion;

    @ManyToOne
    @JoinColumn(name = "nTipoCuadrillaId", referencedColumnName = "nMaestroTipoId")
    private MaestroTipoEntity tipoCuadrilla;

    @Column(name = "cFormato")
    private String formato;

    @ManyToOne
    @JoinColumn(name = "cFormulario", referencedColumnName = "nFormularioId")
    private FormularioEntity formulario;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

}
