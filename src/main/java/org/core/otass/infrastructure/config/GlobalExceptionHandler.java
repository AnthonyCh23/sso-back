package org.core.otass.infrastructure.config;

import java.time.LocalDateTime;
import java.util.List;

import org.core.otass.application.dto.ApiResponseDTO;
import org.core.otass.domain.exception.AdjuntoOrdenTrabajoCuadrillaException;
import org.core.otass.domain.exception.AlmacenException;
import org.core.otass.domain.exception.CuadrillaException;
import org.core.otass.domain.exception.DispositivoMovilException;
import org.core.otass.domain.exception.EmailException;
import org.core.otass.domain.exception.FormularioPendienteException;
import org.core.otass.domain.exception.HistorialEventoOrdenTrabajoException;
import org.core.otass.domain.exception.InfoClienteAlnException;
import org.core.otass.domain.exception.InventarioException;
import org.core.otass.domain.exception.MaestroGeneralException;
import org.core.otass.domain.exception.MantenimientoException;
import org.core.otass.domain.exception.MaterialException;
import org.core.otass.domain.exception.MovimientoAlmacenException;
import org.core.otass.domain.exception.OrdenTrabajoException;
import org.core.otass.domain.exception.PersonalException;
import org.core.otass.domain.exception.UbicacionGpsException;
import org.core.otass.domain.exception.UsuarioException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.persistence.EntityNotFoundException;

@Hidden
@ControllerAdvice
public class GlobalExceptionHandler {

        @ExceptionHandler(Exception.class)
        public ResponseEntity<ApiResponseDTO<String>> handleException(Exception ex) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new ApiResponseDTO<>(LocalDateTime.now(), 500,
                                                "Error interno en el servidor. Por favor, intente más tarde.",
                                                ex.getMessage()));
        }

        @ExceptionHandler(RuntimeException.class)
        public ResponseEntity<ApiResponseDTO<String>> handleRuntimeException(RuntimeException ex) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new ApiResponseDTO<>(LocalDateTime.now(), 500,
                                                "Se produjo un error inesperado. Contacte al soporte.",
                                                ex.getMessage()));
        }

        @ExceptionHandler(EntityNotFoundException.class)
        public ResponseEntity<ApiResponseDTO<String>> handleEntityNotFoundException(EntityNotFoundException ex) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body(new ApiResponseDTO<>(LocalDateTime.now(), 404,
                                                "Recurso no encontrado.", ex.getMessage()));
        }

        @ExceptionHandler(DataIntegrityViolationException.class)
        public ResponseEntity<ApiResponseDTO<String>> handleDataIntegrityViolationException(
                        DataIntegrityViolationException ex) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ApiResponseDTO<>(LocalDateTime.now(), 400,
                                                "Error de integridad de datos. Verifique que los datos relacionados existan.",
                                                ex.getMessage()));
        }

        @ExceptionHandler(IncorrectResultSizeDataAccessException.class)
        public ResponseEntity<ApiResponseDTO<String>> handleIncorrectResultSizeException(
                        IncorrectResultSizeDataAccessException ex) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body(new ApiResponseDTO<>(LocalDateTime.now(), 409,
                                                "Se esperaban menos resultados de base de datos. Verifique datos duplicados o filtros.",
                                                ex.getMessage()));
        }

        @ExceptionHandler(CuadrillaException.class)
        public ResponseEntity<ApiResponseDTO<String>> handleCuadrillaException(CuadrillaException ex) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ApiResponseDTO<>(LocalDateTime.now(), 400,
                                                "Error relacionado con la operación de cuadrillas.", ex.getMessage()));
        }

        @ExceptionHandler(MaestroGeneralException.class)
        public ResponseEntity<ApiResponseDTO<String>> handleMaestroGeneralException(MaestroGeneralException ex) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ApiResponseDTO<>(LocalDateTime.now(), 400,
                                                "Error relacionado con maestro general.", ex.getMessage()));
        }

        @ExceptionHandler(OrdenTrabajoException.class)
        public ResponseEntity<ApiResponseDTO<String>> handleOrdenTrabajoException(OrdenTrabajoException ex) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ApiResponseDTO<>(LocalDateTime.now(), 400,
                                                "Error relacionado con orden de trabajo.", ex.getMessage()));
        }

        @ExceptionHandler(EmailException.class)
        public ResponseEntity<ApiResponseDTO<String>> handleEmailException(EmailException ex) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new ApiResponseDTO<>(LocalDateTime.now(), 500,
                                                "Error al enviar el correo electrónico.", ex.getMessage()));
        }

        @ExceptionHandler(UsuarioException.class)
        public ResponseEntity<ApiResponseDTO<String>> handleUsuarioException(UsuarioException ex) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ApiResponseDTO<>(LocalDateTime.now(), 400,
                                                "Error al registrar al usuario.", ex.getMessage()));
        }

        @ExceptionHandler(AdjuntoOrdenTrabajoCuadrillaException.class)
        public ResponseEntity<ApiResponseDTO<String>> handleAdjuntoOrdenTrabajoCuadrillaException(
                        AdjuntoOrdenTrabajoCuadrillaException ex) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ApiResponseDTO<>(LocalDateTime.now(), 400,
                                                "Error relacionado con adjuntos de orden de trabajo y cuadrilla.",
                                                ex.getMessage()));
        }

        @ExceptionHandler(MantenimientoException.class)
        public ResponseEntity<ApiResponseDTO<String>> handleMantenimientoException(MantenimientoException ex) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ApiResponseDTO<>(LocalDateTime.now(), 400,
                                                "Error relacionado con mantenimiento.", ex.getMessage()));
        }

        @ExceptionHandler(FormularioPendienteException.class)
        public ResponseEntity<ApiResponseDTO<List<String>>> handleFormularioPendienteException(
                        FormularioPendienteException ex) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body(new ApiResponseDTO<>(LocalDateTime.now(), 409, ex.getMessage(),
                                                ex.getOrdenesPendientes()));
        }

        @ExceptionHandler(DispositivoMovilException.class)
        public ResponseEntity<ApiResponseDTO<String>> handleDispositivoMovilException(DispositivoMovilException ex) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ApiResponseDTO<>(LocalDateTime.now(), 400,
                                                "Error relacionado con dispositivo móvil.", ex.getMessage()));
        }

        @ExceptionHandler(PersonalException.class)
        public ResponseEntity<ApiResponseDTO<String>> handlePersonalException(PersonalException ex) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ApiResponseDTO<>(LocalDateTime.now(), 400,
                                                "Error relacionado con personal.", ex.getMessage()));
        }

        @ExceptionHandler(UbicacionGpsException.class)
        public ResponseEntity<ApiResponseDTO<String>> handleUbicacionGpsException(UbicacionGpsException ex) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ApiResponseDTO<>(LocalDateTime.now(), 400,
                                                "Error relacionado con ubicación GPS.", ex.getMessage()));
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ApiResponseDTO<List<String>>> handleMethodArgumentNotValidException(
                        MethodArgumentNotValidException ex) {
                List<String> errors = ex.getBindingResult().getFieldErrors().stream()
                                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                                .toList();
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ApiResponseDTO<>(LocalDateTime.now(), 400,
                                                "Errores de validación en los datos de entrada.", errors));
        }

        @ExceptionHandler(MovimientoAlmacenException.class)
        public ResponseEntity<ApiResponseDTO<String>> handleMovimientoAlmacenException(MovimientoAlmacenException ex) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ApiResponseDTO<>(LocalDateTime.now(), 400,
                                                "Error relacionado con movimiento de almacén.", ex.getMessage()));
        }

        @ExceptionHandler(MaterialException.class)
        public ResponseEntity<ApiResponseDTO<String>> handleMaterialException(MaterialException ex) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ApiResponseDTO<>(LocalDateTime.now(), 400,
                                                "Error relacionado con material.", ex.getMessage()));
        }

        @ExceptionHandler(AlmacenException.class)
        public ResponseEntity<ApiResponseDTO<String>> handleAlmacenException(AlmacenException ex) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ApiResponseDTO<>(LocalDateTime.now(), 400,
                                                "Error relacionado con almacén.", ex.getMessage()));
        }

        @ExceptionHandler(InventarioException.class)
        public ResponseEntity<ApiResponseDTO<String>> handleInventarioException(InventarioException ex) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ApiResponseDTO<>(LocalDateTime.now(), 400,
                                                "Error relacionado con inventario.", ex.getMessage()));
        }

        @ExceptionHandler(InfoClienteAlnException.class)
        public ResponseEntity<ApiResponseDTO<String>> handleInfoClienteAlnException(InfoClienteAlnException ex) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ApiResponseDTO<>(LocalDateTime.now(), 400,
                                                "Error relacionado con información del cliente ALN.", ex.getMessage()));
        }

        @ExceptionHandler(HistorialEventoOrdenTrabajoException.class)
        public ResponseEntity<ApiResponseDTO<String>> handleHistorialEventoOrdenTrabajoException(
                        HistorialEventoOrdenTrabajoException ex) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ApiResponseDTO<>(LocalDateTime.now(), 400,
                                                "Error relacionado con historial de eventos de orden de trabajo.",
                                                ex.getMessage()));
        }
}
