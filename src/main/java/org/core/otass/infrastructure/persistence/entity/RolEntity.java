package org.core.otass.infrastructure.persistence.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
@Table(name = "Rol")
public class RolEntity {

     @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nRolId")
    private Integer id;

    @Column(name = "nEpsId", nullable = false)
    private Integer epsId;

    @Column(name = "cNombre", length = 150, nullable = false)
    private String nombre;

    @Column(name = "cCodigo", length = 10, nullable = false)
    private String codigo;

    @Column(name = "cDescripcion", length = 255)
    private String descripcion;

    @Column(name = "bEsEliminado", nullable = false)
    private Boolean esEliminado;

    @Column(name = "nUsuarioRegistraId", nullable = false)
    private Integer usuarioRegistraId;

    @Column(name = "nUsuarioModificaId", nullable = false)
    private Integer usuarioModificaId;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion", nullable = false)
    private LocalDateTime fechaModificacion; 

    @Column(name = "nSistemaId", nullable = false)
    private Integer sistemaId; 

}
