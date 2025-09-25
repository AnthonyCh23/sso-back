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
@Table(name = "CamposPorTipoActivo")
public class CamposPorTipoActivoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nCamposTipoActividadId")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "nTipoActivoId")
    private MaestroTipoActivoEntity tipoActivo;

    @ManyToOne
    @JoinColumn(name = "nIdCampoCatastro")
    private MaestroTipoActivoEntity campoCatastro;

    @Column(name = "bAplica")
    private Boolean aplica;

    @Column(name = "bEsObligatorio")
    private Boolean esObligatorio;

    @Column(name = "cCodigo")
    private String codigo;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @Column(name = "dFechaCreacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;
}
