package org.core.otass.infrastructure.persistence.entity;
import java.time.LocalDateTime;

import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import jakarta.persistence.OneToMany;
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
@Table(name = "sistema")
public class SistemaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nSistemaId")
    private Integer id;

    @Column(name = "cNombre" , length = 50)
    private String nombre;

    @Column(name = "cDescripcion")
    private String descripcion;

    @Column(name = "cCodigo", length = 4)
    private String codigo;

    @Column(name = "cUrl", length = 100)
    private String url;

    @Column(name = "nOrden")
    private Integer orden;
    
    @Column(name = "nTipoVersion")
    private Integer tipoVersion;

    // Remover de la tabla
    @Column(name = "cFormato", length = 4)
    private String formato;

    @Column(name = "cLogo", length = 250)
    private String logo;
    
    @Column(name = "nUsuarioRegistraId")
    private Integer usuarioRegistraId;

    @Column(name = "nUsuarioModificaId")
    private Integer usuarioModificaId;
    
    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @Column(name = "dFechaCreacion")
    private LocalDateTime fechaCreacion;
    
    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

    // Relación con sistemas por usuario
    @OneToMany(mappedBy = "sistema")
    private List<SistemaUsuarioEntity> sistemaUsuarios;  


}
