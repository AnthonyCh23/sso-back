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
@Table(name = "MaestroTipoActivo")
public class MaestroTipoActivoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nTipoActivoId")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "nEpsId", nullable = false)
    private EpsEntity eps;

    @Column(name = "cNombre", nullable = false)
    private String nombre;

    @Column(name = "cCodigo", nullable = false, length = 4)
    private String codigo;

    @Column(name = "cDescripcion", nullable = false)
    private String descripcion;

    @Column(name = "cIdentificador", nullable = false, length = 15)
    private String identificador;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nPadreId")
    private MaestroTipoActivoEntity padre;

    @Column(name = "dFechaCreacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

    @Column(name = "cRangoValor")
    private String rangoValor;

    public MaestroTipoActivoEntity(Integer id) {
        this.id = id;
    }
}
