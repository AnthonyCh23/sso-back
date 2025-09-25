package org.core.otass.infrastructure.persistence.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor 
@AllArgsConstructor
@Entity
@Table(name = "MaestroEstado")
public class MaestroEstadoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nMaestroEstadoId")
    private Integer id;

    @Column(name = "nEpsId")
    private Integer epsId;

    @Column(name = "cNombre")
    private String nombre;

    @Column(name = "cCodigo")
    private String codigo;

    @Column(name = "cDescripcion")
    private String descripcion;

    @Column(name = "cColor")
    private String color;

    @Column(name = "cSonido")
    private String sonido;

    @Column(name = "cIdentificador")
    private String identificador;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @Column(name = "bHabilitaReasignacion")
    private Boolean esHabilitaReasignacion;

    @Column(name = "dFechaCreacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

    public MaestroEstadoEntity(Integer id) {
        this.id = id;
    }
    
}
