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

@Entity
@Table(name = "Personal")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class PersonalEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nPersonalId")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "nEpsId", referencedColumnName = "nEpsId", nullable = false)
    private EpsEntity eps;

    @ManyToOne
    @JoinColumn(name = "nCargoId", referencedColumnName = "nCargoId")
    private CargoEntity cargo;

    @Column(name = "cPrimerNombre", nullable = false, length = 100)
    private String primerNombre;

    @Column(name = "cSegundoNombre", length = 100)
    private String segundoNombre;

    @Column(name = "cApellidoPaterno", length = 150)
    private String apellidoPaterno;

    @Column(name = "cApellidoMaterno", length = 150)
    private String apellidoMaterno;

    @Column(name = "cSexo", length = 1)
    private String sexo;

    @ManyToOne
    @JoinColumn(name = "nTipDocumento", referencedColumnName = "nMaestroTipoId")
    private MaestroTipoEntity tipoDocumento;

    @Column(name = "cNroDocumento", nullable = false, length = 12)
    private String numeroDocumento;

    @Column(name = "cFoto", length = 25)
    private String foto;

    @Column(name = "cNroTelefono", length = 12)
    private String numeroTelefono;

    @Column(name = "bEsResponsableCuadrilla")
    private Boolean esResponsableCuadrilla;

    @Column(name = "cCorreoNotificacion")
    private String correoNotificacion;

    @Column(name = "cAreaJerarquica")
    private String areaJerarquica;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

    public PersonalEntity(Integer id) {
        this.id = id;
    }

    public String getNombreCompleto() {
        StringBuilder sb = new StringBuilder();

        if (primerNombre != null && !primerNombre.isBlank()) {
            sb.append(primerNombre.trim());
        }
        if (segundoNombre != null && !segundoNombre.isBlank()) {
            sb.append(" ").append(segundoNombre.trim());
        }
        if (apellidoPaterno != null && !apellidoPaterno.isBlank()) {
            sb.append(" ").append(apellidoPaterno.trim());
        }
        if (apellidoMaterno != null && !apellidoMaterno.isBlank()) {
            sb.append(" ").append(apellidoMaterno.trim());
        }

        return sb.toString().trim();
    }

}
