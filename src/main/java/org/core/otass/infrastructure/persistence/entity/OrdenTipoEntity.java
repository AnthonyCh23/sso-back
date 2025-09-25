package org.core.otass.infrastructure.persistence.entity;

import io.swagger.v3.oas.annotations.media.Schema;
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

@Getter
@Setter
@NoArgsConstructor 
@AllArgsConstructor
@Entity
@Table(name = "MaestroTipo")
@Schema(description = "Entidad MaestroTipo que representa los tipos de órdenes de trabajo")
public class OrdenTipoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID único del tipo", example = "1")
    @Column(name = "nMaestroTipoId")
    private Integer id;
    
    @Column(name = "nEpsId", nullable = false)
    @Schema(description = "ID de la EPS relacionada", example = "3")
    private Integer epsId;

    @Column(name = "cNombre", nullable = false, length = 255)
    @Schema(description = "Nombre del tipo de orden de trabajo", example = "Cliente")
    private String nombre;

    @Column(name = "cCodigo", nullable = false, length = 255)
    @Schema(description = "Código identificador del tipo", example = "0001")
    private String codigo;

    @Column(name = "cDescripcion", nullable = false, length = 255)
    @Schema(description = "Descripción del tipo", example = "Descripcion para tipo Cliente")
    private String descripcion;

    @Column(name = "cColor", nullable = false, length = 255)
    @Schema(description = "Color asociado al tipo", example = "#FF0000")
    private String color;

    @Column(name = "cIcono", nullable = false, length = 255)
    @Schema(description = "Ícono representativo", example = "icono-cliente.png")
    private String icono;

    @Column(name = "cIdentificador", nullable = false, length = 255)
    @Schema(description = "Identificador único del tipo", example = "1")
    private String identificador;

    @Column(name = "bEsEliminado", nullable = false)
    @Schema(description = "Indica si el tipo fue eliminado lógicamente", example = "false")
    private Boolean esEliminado;

    @Column(name = "dFechaCreacion", nullable = false)
    @Schema(description = "Fecha de creación del registro", example = "2024-04-01T10:15:30")
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion", nullable = false)
    @Schema(description = "Fecha de última modificación del registro", example = "2024-04-10T18:45:00")
    private LocalDateTime fechaModificacion;

    
}
