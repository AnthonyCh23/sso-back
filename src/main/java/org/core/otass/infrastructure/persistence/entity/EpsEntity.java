package org.core.otass.infrastructure.persistence.entity;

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

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

@Getter
@Setter
@NoArgsConstructor 
@AllArgsConstructor
@Entity
@Table(name = "Eps")
@Schema(description = "Entidad EPS que representa Empresas Prestadoras de Salud")
public class EpsEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID único de la EPS", example = "1")
    @Column(name = "nEpsId")
    private Integer id;

    @Column(name =  "cNombre", nullable = false, length = 255)
    @Schema(description = "Nombre de la EPS", example = "Salud Total")
    private String nombre;

    @Column(name = "cCodigo", nullable = false, length = 4, unique = true)
    @Schema(description = "Código de la EPS", example = "ST01")
    private String codigo;

    @Column(name = "cSigla", length = 20)
    @Schema(description = "Sigla de la EPS", example = "ST")
    private String sigla;

    @Column(name = "cLogo", length = 50)
    @Schema(description = "URL del logo", example = "https://example.com/logo.png")
    private String logo;

    @Column(name = "nUsuarioRegistraId")
    @Schema(description = "ID del usuario que registró", example = "1001")
    private Integer usuarioRegistraId;

    @Column(name = "nUsuarioModificaId")
    @Schema(description = "ID del usuario que modificó", example = "1002")
    private Integer usuarioModificaId;

    @Column(name = "bEsEliminado")
    @Schema(description = "Indica si la EPS está eliminada", example = "false")
    private Boolean esEliminado;

    @Column(name = "dFechaCreacion", nullable = false)
    @Schema(description = "Fecha de creación", example = "2025-04-02T12:00:00")
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    @Schema(description = "Fecha de modificación", example = "2025-04-02T15:30:00")
    private LocalDateTime fechaModificacion;

    @Column(name = "cRepresentante")
    private String representante;

    @Column(name = "cDireccionFiscal")
    private String direccionFiscal;

    @Column(name = "cDireccionComercial")
    private String direccionComercial;

    @Column(name = "cTelefono")
    private String telefono;

    @Column(name = "cWebsite")
    private String website;

    @Column(name = "cEmail")
    private String email;

    @Column(name = "cImagen")
    private String imagen;

    @Column(name = "cLogoMini")
    private String logoMini;

    @Column(name = "cPaleta")
    private String paleta;

    public EpsEntity(String nombre, String codigo, String sigla, String logo,
                     Integer usuarioRegistraId, Integer usuarioModificaId, Boolean esEliminado,
                     LocalDateTime fechaCreacion, LocalDateTime fechaModificacion) {
        this.nombre = nombre;
        this.codigo = codigo;
        this.sigla = sigla;
        this.logo = logo;
        this.usuarioRegistraId = usuarioRegistraId;
        this.usuarioModificaId = usuarioModificaId;
        this.esEliminado = esEliminado;
        this.fechaCreacion = fechaCreacion;
        this.fechaModificacion = fechaModificacion;
    }

    public EpsEntity(Integer id) {
        this.id = id;
    }
    
}
