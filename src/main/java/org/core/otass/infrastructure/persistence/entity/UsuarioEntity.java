package org.core.otass.infrastructure.persistence.entity;


import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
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
@Table(name = "Usuario")
public class UsuarioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nUsuarioId")
    private Integer id;
 
    @Column(name = "nDepartamentoId")
    private Integer departamentoId;
 
    @Column(name = "nEpsId", nullable = false)
    private Integer epsId;
 
    @Column(name = "nUsuarioRegistraId", nullable = false)
    private Integer usuarioRegistraId;
 
    @Column(name = "nUsuarioModificaId", nullable = false)
    private Integer usuarioModificaId;
 
    @Column(name = "cNombre", length = 150, nullable = false)
    private String nombre;
 
    @Column(name = "cApellidoPaterno", length = 150, nullable = false)
    private String apellidoPaterno;

    @Column(name = "cApellidoMaterno", length = 150, nullable = false)
    private String apellidoMaterno;
 
    @Column(name = "cDni", length = 12, nullable = false)
    private String dni;
 
    @Column(name = "cEmail", length = 255, nullable = false)
    private String email;
 
    @Column(name = "cPassword", length = 255, nullable = false)
    private String password;
 
    @Column(name = "bAccesoMobil", nullable = false)
    private Boolean accesoMobil;
 
    @Column(name = "dUltimoAcceso")
    private LocalDateTime ultimoAcceso;
 
    @Column(name = "bEsEliminado", nullable = false)
    private Boolean esEliminado;

    @Column(name = "bEstaBloqueado", nullable = false)
    private Boolean estaBloqueado;
 
    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;
 
    @Column(name = "dFechaModificacion", nullable = false)
    private LocalDateTime fechaModificacion;
 
    @Column(name = "cNombreUsuario", length = 150, nullable = false)
    private String nombreUsuario;
 
    @Column(name = "nIntentos", nullable = false)
    private Integer intentos;
 
    @Column(name = "dFechaModificacionContrasenia")
    private LocalDateTime fechaModificacionContrasenia;
 
    @Column(name = "cCodigoRecuperacion", length = 5, nullable = false)
    private String codigoRecuperacion;
 
    @Column(name = "dFechaEnvioCodigo")
    private LocalDateTime fechaEnvioCodigo;

    @Column(name = "cFotoPerfil")
    private String fotoPerfil;

    @Column(name = "nCuadrillaId")
    private Integer cuadrillaId; 

    @OneToMany(mappedBy = "usuario" , fetch = FetchType.LAZY)
    private List<UsuarioPorPerfilEntity> perfiles;

    @OneToMany(mappedBy = "usuario" , fetch = FetchType.LAZY)
    private List<UsuarioRolEntity> roles;

    @Column(name = "cTokenFcm")
    private String tokenFcm; 
}
