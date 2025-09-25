package org.core.otass.infrastructure.persistence.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import java.util.ArrayList;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "Formulario")
public class FormularioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nFormularioId")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nEpsId", nullable = false)
    private EpsEntity eps;

    @Column(name = "cTitulo", nullable = false, length = 150)
    private String titulo;

    @Column(name = "cDescripcion", columnDefinition = "text")
    private String descripcion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nUsuarioRegistraId")
    private UsuarioEntity usuarioRegistraId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nUsuarioModificaId")
    private UsuarioEntity usuarioModifica;

    @Column(name = "cVersion", nullable = false, length = 25)
    private String version;

    @Column(name = "nCantidadSecciones")
    private Integer cantidadSecciones;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

    @Column(name = "nTipoVista")
    private Integer tipoVista;

    @Column(name = "cCodigo")
    private String codigo;

    // Constructor con solo el ID (opcional, útil para relaciones)
    public FormularioEntity(Integer id) {
        this.id = id;
    }

    @OneToMany(mappedBy = "formulario", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SeccionEntity> secciones = new ArrayList<>();

    public void setSecciones(List<SeccionEntity> secciones) {
        this.secciones = secciones;
    }
}
