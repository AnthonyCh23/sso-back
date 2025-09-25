package org.core.otass.infrastructure.persistence.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "PlantillaCorreo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlantillaCorreoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nPlantillaCorreoId")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nEpsId", referencedColumnName = "nEpsId", nullable = false)
    private EpsEntity eps;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nTipoMensajeId", referencedColumnName = "nMaestroTipoId")
    private MaestroTipoEntity tipoMensaje;

    @Column(name = "cCodigo", nullable = false)
    private String codigo;          // clave única para buscar la plantilla

    @Column(name = "cAsunto", nullable = false)
    private String asunto;
    
    @Lob
    @Column(name = "cCuerpoHtml", columnDefinition = "TEXT")
    private String cuerpoHtml;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;
}

