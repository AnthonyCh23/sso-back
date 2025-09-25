package org.core.otass.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "DTO para registrar una nueva orden de trabajo")
public class RegistrarOrdenTrabajoDTO {

    @NotNull(message = "El ID de EPS es obligatorio")
    @Schema(example = "1")
    private Integer epsId;

    @Size(max = 255, message = "El número de orden no puede exceder 255 caracteres")
    @Schema(example = "20250000001")
    private String numeroOrden;

    @NotNull
    @Schema(example = "2")
    private Integer tipoOrdenId;

    @NotNull
    @Schema(example = "1")
    private Integer estadoOrdenTrabajoId;

    @Schema(example = "3")
    private Integer prioridad;

    @Schema(example = "true")
    private Boolean esIncidente;

    @Schema(example = "123")
    private Integer supervisorId;

    @Schema(example = "C-123456")
    private String numeroConexion;

    @Schema(example = "Juan Pérez")
    private String cliente;

    @Schema(example = "Circuito Norte")
    private String circuito;

    @Schema(example = "Grupo A")
    private String grupoFacturacion;

    @Schema(example = "Activa")
    private String situacionConexion;

    @Schema(example = "Regular")
    private String condicionConexion;

    @Schema(example = "150.50")
    private BigDecimal saldoActual;

    @Schema(example = "Av. Siempre Viva 123")
    private String direccion;

    @Schema(example = "Frente a la plaza")
    private String referencia;

    @Schema(example = "Carlos García")
    private String usuarioReporta;

    @Size(max = 12, message = "El número de documento no puede exceder 12 caracteres")
    @Schema(example = "12345678")
    private String numeroDocumento;

    @Size(max = 12, message = "El teléfono residencial no puede exceder 12 caracteres")
    @Schema(example = "0123456789")
    private String telefonoResidencial;

    @Size(max = 12, message = "El teléfono celular no puede exceder 12 caracteres")
    @Schema(example = "987654321")
    private String telefonoCelular;

    @Schema(example = "1")
    private Integer departamento;

    @Schema(example = "1")
    private Integer provincia;

    @Schema(example = "1")
    private Integer distrito;

    @Schema(example = "1")
    private Integer circuitoId;

    @Schema(example = "Datos omplementarios de la dirección")
    private String datosComplementariosDireccion;

    @Schema(example = "0001")
    private Integer tipoServicioId;

    @Schema(example = "0001")
    private Integer servicioId;

    @Schema(example = "-12.04318")
    private BigDecimal latitud;

    @Schema(example = "-77.02824")
    private BigDecimal longitud;

    @Schema(example = "Texto descriptivo del problema")
    private String descripcion;

    @Schema(example = "2025-04-07T08:00:00")
    private LocalDateTime fechaInicio;

    @Schema(example = "2025-04-07T17:00:00")
    private LocalDateTime fechaFinalizacion;

    @NotNull
    @Schema(example = "10")
    private Integer usuarioCreacionId;

    @Schema(example = "20")
    private Integer usuarioModificaId;

    @Schema(example = "false")
    private Boolean esEliminado;

    @Schema(example = "false")
    private Boolean esCorreoNotificacion;

    @Schema(example = "nombre@correo.com")
    private String correoNotificacion;

    @Schema(example = "100152012")
    private String numeroMedidor;

    @Schema(example = "268")
    private Integer modalidadAtencionId;

    // Campos para la notificación
    @Schema(description = "Variable para el envío de correo asignación", example = "Cuadrilla 02")
    private String nombreCuadrilla;

    @Schema(description = "Variable para el envío de correo asignación", example = "CAMIÓN")
    private String tipoMovilidad;

    @Schema(description = "Variable para el envío de correo asignación", example = "EAC-410")
    private String numeroPlaca;

}
