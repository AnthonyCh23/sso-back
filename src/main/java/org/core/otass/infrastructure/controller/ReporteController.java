package org.core.otass.infrastructure.controller;

import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.List;

import org.core.otass.application.dto.EpsIdRequestDTO;
import org.core.otass.application.dto.ListarOrdenRequestDTO;
import org.core.otass.application.dto.MessageDTO;
import org.core.otass.application.dto.catastro.CatastroActivoFiltroDTO;
import org.core.otass.application.dto.materiales.ValorMaterialFiltroDTO;
import org.core.otass.application.dto.reportes.AnexosRequestDTO;
import org.core.otass.application.dto.reportes.EstadoActualOrdenDTO;
import org.core.otass.application.dto.reportes.LeyendaIncidenciaResponseDTO;
import org.core.otass.application.dto.reportes.ReporteCalorRequestDTO;
import org.core.otass.application.dto.reportes.ReporteDetalladoFiltroDTO;
import org.core.otass.application.dto.reportes.ReporteGeneradoDTO;
import org.core.otass.application.dto.reportes.ReporteTrabajoCanceladoDTO;
import org.core.otass.application.dto.reportes.ReporteTrabajoDTO;
import org.core.otass.application.dto.reportes.ReporteTrabajoRequestDTO;
import org.core.otass.application.dto.reportes.ReporteTrasladoUnidadDTO;
import org.core.otass.application.dto.reportes.ReporteValoracionPeriodosDTO;
import org.core.otass.application.dto.reportes.TiempoAtencionOrdenDTO;
import org.core.otass.application.dto.reportes.ValorMaterialReporteDTO;
import org.core.otass.application.service.ReporteService;
import org.core.otass.application.util.Constantes;
import org.core.otass.domain.exception.ReportGenerationException;
import org.core.otass.infrastructure.config.security.JwtAuthenticatedUser;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reportes")
public class ReporteController {

    private final ReporteService reporteService;

    @PostMapping("/ordenes")
    @Operation(summary = "Generar reporte de órdenes",
            description = "Genera y descarga el reporte de órdenes en formato PDF.")
    public ResponseEntity<byte[]> generar(@RequestBody ListarOrdenRequestDTO request) {
        try {
            byte[] pdf = reporteService.generarReporteOrdenes(request);
            return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, Constantes.HEADER_ORDENES_PDF)
                    .body(pdf);
        } catch (ReportGenerationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    (String.format(Constantes.ERROR_GENERAR_REPORTE, e.getMessage())).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }
    }

    @PostMapping("/anexo-unificado")
    @Operation(summary = "Generar reporte de anexo unificado",
            description = "Genera y descarga el reporte de anexo unificado en formato PDF.")
    public ResponseEntity<byte[]> generarReporteAnexoUnificado(
            @RequestBody AnexosRequestDTO request) {
        try {
            ReporteGeneradoDTO reporte = reporteService.generarReporteAnexoUnificado(request, null);
            return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, String
                            .format(Constantes.HEADER_ANEXO_UNIFICADO, reporte.getNombreArchivo()))
                    .body(reporte.getContenido());
        } catch (ReportGenerationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    (String.format(Constantes.ERROR_GENERAR_REPORTE, e.getMessage())).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }
    }

    @PostMapping("/reporte-detallado")
    @Operation(summary = "Generar reporte detallado",
            description = "Genera y descarga el reporte detallado en formato PDF.")
    public ResponseEntity<byte[]> generarReporteDetallado(
            @RequestBody ReporteDetalladoFiltroDTO filtro) {
        try {
            ReporteGeneradoDTO reporte = reporteService.generarReporteDetallado(filtro);
            return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, String.format(
                            Constantes.HEADER_REPORTE_DETALLADO, reporte.getNombreArchivo()))
                    .body(reporte.getContenido());
        } catch (ReportGenerationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    (String.format(Constantes.ERROR_GENERAR_REPORTE, e.getMessage())).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }
    }

    @PostMapping("/reporte-detallado/excel")
    @Operation(summary = "Descargar reporte detallado en Excel",
            description = "Genera y descarga el reporte detallado en formato Excel.")
    public ResponseEntity<byte[]> descargarReporteDetalladoExcel(
            @RequestBody ReporteDetalladoFiltroDTO filtro) {
        try {
            byte[] excel = reporteService.exportarReporteDetalladoExcel(filtro);
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(Constantes.CONTENT_TYPE_EXCEL))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            Constantes.HEADER_REPORTE_DETALLADO_EXCEL)
                    .body(excel);
        } catch (ReportGenerationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    (String.format(Constantes.ERROR_GENERAR_EXCEL, e.getMessage())).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }
    }

    @PostMapping("/resolucion-averias")
    @Operation(summary = "Generar reporte de resolución de averías",
            description = "Genera y descarga el reporte de resolución de averías en formato PDF.")
    public ResponseEntity<?> generarReporteResolucionAverias(
            @RequestBody ReporteDetalladoFiltroDTO filtro) {
        try {
            ReporteGeneradoDTO reporte = reporteService.generarReporteResolucionAverias(filtro);
            if (reporte == null) {
                return ResponseEntity
                        .ok(new MessageDTO(Constantes.REGISTROS_NO_ENCONTRADO_CON_FILTRO));
            }
            return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, String.format(
                            Constantes.HEADER_RESOLUCION_AVERIAS, reporte.getNombreArchivo()))
                    .body(reporte.getContenido());
        } catch (ReportGenerationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    (String.format(Constantes.ERROR_GENERAR_REPORTE, e.getMessage())).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }
    }

    @PostMapping("/resolucion-averias/excel")
    @Operation(summary = "Descargar reporte de resolución de averías en Excel",
            description = "Genera y descarga el reporte de resolución de averías en formato Excel.")
    public ResponseEntity<?> descargarReporteResolucionAveriasExcel(
            @RequestBody ReporteDetalladoFiltroDTO filtro) {
        try {
            byte[] excel = reporteService.exportarReporteResolucionAveriasExcel(filtro);
            if (excel == null || excel.length == 0) {
                return ResponseEntity
                        .ok(new MessageDTO(Constantes.REGISTROS_NO_ENCONTRADO_CON_FILTRO));
            }
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(Constantes.CONTENT_TYPE_EXCEL))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            Constantes.HEADER_RESOLUCION_AVERIAS_EXCEL)
                    .body(excel);
        } catch (ReportGenerationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    (String.format(Constantes.ERROR_GENERAR_EXCEL, e.getMessage())).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }
    }

    @PostMapping("/eficiencia-cuadrilla/pdf")
    @Operation(summary = "Generar reporte de eficiencia de cuadrilla en PDF",
            description = "Genera y descarga el reporte de eficiencia de cuadrilla en formato PDF.")
    public ResponseEntity<?> descargarReporteEficienciaCuadrillaPdf(
            @RequestBody ReporteDetalladoFiltroDTO filtro) {
        try {
            String usuario = JwtAuthenticatedUser.getUsername();
            byte[] pdf = reporteService.exportarReporteEficienciaCuadrillaPdf(filtro, usuario);
            if (pdf == null || pdf.length == 0) {
                return ResponseEntity
                        .ok(new MessageDTO(Constantes.REGISTROS_NO_ENCONTRADO_CON_FILTRO));
            }
            return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            Constantes.HEADER_EFICIENCIA_CUADRILLA_PDF)
                    .body(pdf);
        } catch (ReportGenerationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    (String.format(Constantes.ERROR_GENERAR_REPORTE, e.getMessage())).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }
    }

    @PostMapping("/eficiencia-cuadrilla/excel")
    @Operation(summary = "Descargar reporte de eficiencia de cuadrilla en Excel",
            description = "Genera y descarga el reporte de eficiencia de cuadrilla en formato Excel.")
    public ResponseEntity<?> descargarReporteEficienciaCuadrillaExcel(
            @RequestBody ReporteDetalladoFiltroDTO filtro) {
        try {
            String usuario = JwtAuthenticatedUser.getUsername();
            byte[] excel = reporteService.exportarReporteEficienciaCuadrillaExcel(filtro, usuario);
            if (excel == null || excel.length == 0) {
                return ResponseEntity
                        .ok(new MessageDTO(Constantes.REGISTROS_NO_ENCONTRADO_CON_FILTRO));
            }
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(Constantes.CONTENT_TYPE_EXCEL))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            Constantes.HEADER_EFICIENCIA_CUADRILLA_EXCEL)
                    .body(excel);
        } catch (ReportGenerationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    (String.format(Constantes.ERROR_GENERAR_EXCEL, e.getMessage())).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }
    }

    @PostMapping("/alarmas-gestionadas/pdf")
    @Operation(summary = "Generar reporte de alarmas gestionadas en PDF",
            description = "Genera y descarga el reporte de alarmas gestionadas en formato PDF.")
    public ResponseEntity<?> descargarReporteAlarmasGestionadasPdf(
            @RequestBody ReporteDetalladoFiltroDTO filtro) {
        try {
            String usuario = JwtAuthenticatedUser.getUsername();
            byte[] pdf = reporteService.exportarReporteAlarmasGestionadasPdf(filtro, usuario);
            if (pdf == null || pdf.length == 0) {
                return ResponseEntity
                        .ok(new MessageDTO(Constantes.REGISTROS_NO_ENCONTRADO_CON_FILTRO));
            }
            return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            Constantes.HEADER_ALARMAS_GESTIONADAS_PDF)
                    .body(pdf);
        } catch (ReportGenerationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    (String.format(Constantes.ERROR_GENERAR_REPORTE, e.getMessage())).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }
    }

    @PostMapping("/alarmas-gestionadas/excel")
    @Operation(summary = "Descargar reporte de alarmas gestionadas en Excel",
            description = "Genera y descarga el reporte de alarmas gestionadas en formato Excel.")
    public ResponseEntity<?> descargarReporteAlarmasGestionadasExcel(
            @RequestBody ReporteDetalladoFiltroDTO filtro) {
        try {
            String usuario = JwtAuthenticatedUser.getUsername();
            byte[] excel = reporteService.exportarReporteAlarmasGestionadasExcel(filtro, usuario);
            if (excel == null || excel.length == 0) {
                return ResponseEntity
                        .ok(new MessageDTO(Constantes.REGISTROS_NO_ENCONTRADO_CON_FILTRO));
            }
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(Constantes.CONTENT_TYPE_EXCEL))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            Constantes.HEADER_ALARMAS_GESTIONADAS_EXCEL)
                    .body(excel);
        } catch (ReportGenerationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    (String.format(Constantes.ERROR_GENERAR_EXCEL, e.getMessage())).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }
    }

    @PostMapping("/cierre-orden/pdf")
    @Operation(summary = "Generar reporte de cierre de orden en PDF",
            description = "Genera y descarga el reporte de cierre de orden en formato PDF.")
    public ResponseEntity<?> descargarReporteCierreOrdenPdf(
            @RequestBody ReporteDetalladoFiltroDTO filtro) {
        try {
            String usuario = JwtAuthenticatedUser.getUsername();
            byte[] pdf = reporteService.exportarReporteCierreOrdenPdf(filtro, usuario);
            if (pdf == null || pdf.length == 0) {
                return ResponseEntity
                        .ok(new MessageDTO(Constantes.REGISTROS_NO_ENCONTRADO_CON_FILTRO));
            }
            return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, Constantes.HEADER_CIERRE_ORDEN_PDF)
                    .body(pdf);
        } catch (ReportGenerationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    (String.format(Constantes.ERROR_GENERAR_REPORTE, e.getMessage())).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }
    }

    @PostMapping("/cierre-orden/excel")
    @Operation(summary = "Descargar reporte de cierre de orden en Excel",
            description = "Genera y descarga el reporte de cierre de orden en formato Excel.")
    public ResponseEntity<?> descargarReporteCierreOrdenExcel(
            @RequestBody ReporteDetalladoFiltroDTO filtro) {
        try {
            String usuario = JwtAuthenticatedUser.getUsername();
            byte[] excel = reporteService.exportarReporteCierreOrdenExcel(filtro, usuario);
            if (excel == null || excel.length == 0) {
                return ResponseEntity
                        .ok(new MessageDTO(Constantes.REGISTROS_NO_ENCONTRADO_CON_FILTRO));
            }
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(Constantes.CONTENT_TYPE_EXCEL))
                    .header(HttpHeaders.CONTENT_DISPOSITION, Constantes.HEADER_CIERRE_ORDEN_EXCEL)
                    .body(excel);
        } catch (ReportGenerationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    (String.format(Constantes.ERROR_GENERAR_EXCEL, e.getMessage())).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }
    }

    @PostMapping("/trabajos/pdf")
    @Operation(summary = "Generar reporte de trabajos en PDF",
            description = "Genera y descarga el reporte detallado de trabajos en formato PDF.")
    public ResponseEntity<?> exportarReporteTrabajosPdf(
            @RequestBody ReporteTrabajoRequestDTO filtro) {
        try {
            String usuario = JwtAuthenticatedUser.getUsername();
            List<ReporteTrabajoDTO> data = reporteService.generarReporteTrabajos(filtro);
            if (data.isEmpty()) {
                return ResponseEntity
                        .ok(new MessageDTO(Constantes.REGISTROS_NO_ENCONTRADO_CON_FILTRO));
            }
            byte[] pdf = reporteService.generarPdfReporteTrabajos(data, filtro, usuario);
            return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, Constantes.HEADER_TRABAJOS_PDF)
                    .body(pdf);
        } catch (ReportGenerationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    (String.format(Constantes.ERROR_GENERAR_REPORTE, e.getMessage())).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }
    }

    @PostMapping("/trabajos/excel")
    @Operation(summary = "Descargar reporte de trabajos en Excel",
            description = "Genera y descarga el reporte detallado de trabajos en formato Excel.")
    public ResponseEntity<?> descargarReporteTrabajosExcel(
            @RequestBody ReporteTrabajoRequestDTO filtro) {
        try {
            String usuario = JwtAuthenticatedUser.getUsername();
            List<ReporteTrabajoDTO> data = reporteService.generarReporteTrabajos(filtro);
            if (data.isEmpty()) {
                return ResponseEntity
                        .ok(new MessageDTO(Constantes.REGISTROS_NO_ENCONTRADO_CON_FILTRO));
            }
            byte[] excel = reporteService.exportarReporteTrabajosExcel(data, filtro, usuario);
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(Constantes.CONTENT_TYPE_EXCEL))
                    .header(HttpHeaders.CONTENT_DISPOSITION, Constantes.HEADER_TRABAJOS_EXCEL)
                    .body(excel);
        } catch (ReportGenerationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    (String.format(Constantes.ERROR_GENERAR_EXCEL, e.getMessage())).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }
    }

    @PostMapping("/trabajos-cancelados/pdf")
    @Operation(summary = "Generar reporte de trabajos cancelados en PDF",
            description = "Genera y descarga el reporte de trabajos cancelados en formato PDF.")
    public ResponseEntity<?> descargarReporteTrabajosCanceladosPdf(
            @RequestBody ReporteTrabajoRequestDTO filtro) {
        try {
            String usuario = JwtAuthenticatedUser.getUsername();
            List<ReporteTrabajoCanceladoDTO> data =
                    reporteService.generarReporteTrabajosCancelados(filtro);
            if (data.isEmpty()) {
                return ResponseEntity
                        .ok(new MessageDTO(Constantes.REGISTROS_NO_ENCONTRADO_CON_FILTRO));
            }
            byte[] pdf = reporteService.exportarReporteTrabajosCanceladosPdf(data, filtro, usuario);
            return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            Constantes.HEADER_TRABAJOS_CANCELADOS_PDF)
                    .body(pdf);
        } catch (ReportGenerationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    (String.format(Constantes.ERROR_GENERAR_REPORTE, e.getMessage())).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }
    }

    @PostMapping("/trabajos-cancelados/excel")
    @Operation(summary = "Descargar reporte de trabajos cancelados en Excel",
            description = "Genera y descarga el reporte de trabajos cancelados en formato Excel.")
    public ResponseEntity<?> descargarReporteTrabajosCanceladosExcel(
            @RequestBody ReporteTrabajoRequestDTO filtro) {
        try {
            String usuario = JwtAuthenticatedUser.getUsername();
            List<ReporteTrabajoCanceladoDTO> data =
                    reporteService.generarReporteTrabajosCancelados(filtro);
            if (data.isEmpty()) {
                return ResponseEntity
                        .ok(new MessageDTO(Constantes.REGISTROS_NO_ENCONTRADO_CON_FILTRO));
            }
            byte[] excel =
                    reporteService.exportarReporteTrabajosCanceladosExcel(data, filtro, usuario);
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(Constantes.CONTENT_TYPE_EXCEL))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            Constantes.HEADER_TRABAJOS_CANCELADOS_EXCEL)
                    .body(excel);
        } catch (ReportGenerationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    (String.format(Constantes.ERROR_GENERAR_EXCEL, e.getMessage())).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }
    }

    @PostMapping("/trabajos-TiempoAtencion/pdf")
    @Operation(summary = "Generar reporte de tiempo de atención en PDF",
            description = "Genera y descarga el reporte de tiempo de atención en formato PDF.")
    public ResponseEntity<?> descargarReporteTrabajosTiempoAtencionPdf(
            @RequestBody ReporteTrabajoRequestDTO filtro) {
        try {
            String usuario = JwtAuthenticatedUser.getUsername();
            List<TiempoAtencionOrdenDTO> data = reporteService.generarReporteTiempoAtencion(filtro);
            if (data.isEmpty()) {
                return ResponseEntity
                        .ok(new MessageDTO(Constantes.REGISTROS_NO_ENCONTRADO_CON_FILTRO));
            }
            byte[] pdf =
                    reporteService.exportarReporteTrabajosTiempoAtencionPdf(data, filtro, usuario);
            return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, Constantes.HEADER_TIEMPO_ATENCION_PDF)
                    .body(pdf);
        } catch (ReportGenerationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    (String.format(Constantes.ERROR_GENERAR_REPORTE, e.getMessage())).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }
    }

    @PostMapping("/trabajos-TiempoAtencion/excel")
    @Operation(summary = "Descargar reporte de tiempo de atención en Excel",
            description = "Genera y descarga el reporte de tiempo de atención en formato Excel.")
    public ResponseEntity<?> descargarReporteTrabajosTiempoAtencionExcel(
            @RequestBody ReporteTrabajoRequestDTO filtro) {
        try {
            String usuario = JwtAuthenticatedUser.getUsername();
            List<TiempoAtencionOrdenDTO> data = reporteService.generarReporteTiempoAtencion(filtro);
            if (data.isEmpty()) {
                return ResponseEntity
                        .ok(new MessageDTO(Constantes.REGISTROS_NO_ENCONTRADO_CON_FILTRO));
            }
            byte[] excel = reporteService.exportarReporteTrabajosTiempoAtencionExcel(data, filtro,
                    usuario);
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(Constantes.CONTENT_TYPE_EXCEL))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            Constantes.HEADER_TIEMPO_ATENCION_EXCEL)
                    .body(excel);
        } catch (ReportGenerationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    (String.format(Constantes.ERROR_GENERAR_EXCEL, e.getMessage())).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }
    }

    @PostMapping("/traslado-unidad/pdf")
    @Operation(summary = "Generar reporte de traslado de unidad en PDF",
            description = "Genera y descarga el reporte de traslado de unidad en formato PDF.")
    public ResponseEntity<?> descargarReporteTrasladoUnidadPdf(
            @RequestBody ReporteTrabajoRequestDTO filtro) {
        try {
            String usuario = JwtAuthenticatedUser.getUsername();
            List<ReporteTrasladoUnidadDTO> data =
                    reporteService.generarReporteTiempoTrasladoUnidad(filtro);
            if (data.isEmpty()) {
                return ResponseEntity
                        .ok(new MessageDTO(Constantes.REGISTROS_NO_ENCONTRADO_CON_FILTRO));
            }
            byte[] pdf = reporteService.exportarReporteTrasladoUnidadesPdf(data, filtro, usuario);
            return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, Constantes.HEADER_TRASLADO_UNIDAD_PDF)
                    .body(pdf);
        } catch (ReportGenerationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    (String.format(Constantes.ERROR_GENERAR_REPORTE, e.getMessage())).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }
    }

    @PostMapping("/traslado-unidad/excel")
    @Operation(summary = "Descargar reporte de traslado de unidad en Excel",
            description = "Genera y descarga el reporte de traslado de unidad en formato Excel.")
    public ResponseEntity<?> descargarReporteTrasladoUnidadExcel(
            @RequestBody ReporteTrabajoRequestDTO filtro) {
        try {
            String usuario = JwtAuthenticatedUser.getUsername();
            List<ReporteTrasladoUnidadDTO> data =
                    reporteService.generarReporteTiempoTrasladoUnidad(filtro);
            if (data.isEmpty()) {
                return ResponseEntity
                        .ok(new MessageDTO(Constantes.REGISTROS_NO_ENCONTRADO_CON_FILTRO));
            }
            byte[] excel =
                    reporteService.exportarReporteTrasladoUnidadesExcel(data, filtro, usuario);
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(Constantes.CONTENT_TYPE_EXCEL))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            Constantes.HEADER_TRASLADO_UNIDAD_EXCEL)
                    .body(excel);
        } catch (ReportGenerationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    (String.format(Constantes.ERROR_GENERAR_EXCEL, e.getMessage())).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }
    }

    @PostMapping("/leyendas")
    public ResponseEntity<?> obtenerLeyendasPorEps(@RequestBody EpsIdRequestDTO filtro) {
        LeyendaIncidenciaResponseDTO resultado = reporteService.obtenerLeyendaPorEps(filtro.getEpsId());
        return ResponseEntity.ok(resultado);
    }

    @PostMapping("/ordenes/estado-actual")
    public ResponseEntity<List<EstadoActualOrdenDTO>> obtenerEstadosActuales(
            @RequestBody ReporteCalorRequestDTO filtro) {
        var estados = reporteService.obtenerEstadoActualPorEps(filtro);
        return ResponseEntity.ok(estados);
    }

    @PostMapping("/valoracion/pdf")
    public ResponseEntity<?> descargarReporteValoracionPdf(
            @RequestBody ReporteDetalladoFiltroDTO filtro) throws Exception {

        try {

            byte[] excel = reporteService.generarInformeValoracionOrdenes(filtro);
            if (excel == null || excel.length == 0) {
                return ResponseEntity
                        .ok(new MessageDTO(Constantes.REGISTROS_NO_ENCONTRADO_CON_FILTRO));
            }
            return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, Constantes.HEADER_VALORACION_PDF)
                    .body(excel);
        } catch (ReportGenerationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    (String.format(Constantes.ERROR_GENERAR_REPORTE, e.getMessage())).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }

    }

    @PostMapping("/valoracion/excel")
    public ResponseEntity<?> descargarReporteValoracionExcel(
            @RequestBody ReporteDetalladoFiltroDTO filtro) throws Exception {
        try {

            byte[] excel = reporteService.exportarInformeValoracionOrdenesExcel(filtro);
            if (excel == null || excel.length == 0) {
                return ResponseEntity
                        .ok(new MessageDTO(Constantes.REGISTROS_NO_ENCONTRADO_CON_FILTRO));
            }
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(Constantes.CONTENT_TYPE_EXCEL))
                    .header(HttpHeaders.CONTENT_DISPOSITION, Constantes.HEADER_VALORACION_EXCEL)
                    .body(excel);
        } catch (ReportGenerationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    (String.format(Constantes.ERROR_GENERAR_REPORTE, e.getMessage())).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }

    }

    @PostMapping("/valoracion/detalle/pdf")
    public ResponseEntity<?> descargarReporteValoracionDetallePdf(
            @RequestBody ReporteDetalladoFiltroDTO filtro) {
        try {
            String usuario = JwtAuthenticatedUser.getUsername();
            byte[] pdf = reporteService.generarReporteDetalladoValorOrdenes(filtro, usuario);
            if (pdf == null || pdf.length == 0) {
                return ResponseEntity
                        .ok(new MessageDTO(Constantes.REGISTROS_NO_ENCONTRADO_CON_FILTRO));
            }
            return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            Constantes.HEADER_VALORACION_DETALLE_PDF)
                    .body(pdf);
        } catch (ReportGenerationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    (String.format(Constantes.ERROR_GENERAR_REPORTE, e.getMessage())).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }
    }

    @PostMapping("/valoracion/detalle/excel")
    public ResponseEntity<?> descargarReporteValoracionDetalleExcel(
            @RequestBody ReporteDetalladoFiltroDTO filtro) {
        try {
            byte[] excel = reporteService.generarReporteDetalladoValorOrdenesExcel(filtro);
            if (excel == null || excel.length == 0) {
                return ResponseEntity
                        .ok(new MessageDTO(Constantes.REGISTROS_NO_ENCONTRADO_CON_FILTRO));
            }
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(Constantes.CONTENT_TYPE_EXCEL))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            Constantes.HEADER_VALORACION_DETALLE_EXCEL)
                    .body(excel);
        } catch (ReportGenerationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    (String.format(Constantes.ERROR_GENERAR_REPORTE, e.getMessage())).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }
    }

    @PostMapping("/valoracion/periodos/pdf")
    public ResponseEntity<?> descargarReporteValoracionPeriodosPdf(
            @RequestBody ReporteValoracionPeriodosDTO filtro) {
        try {
            byte[] pdf = reporteService.exportarReporteValoracionPeriodosPdf(filtro);
            if (pdf == null || pdf.length == 0) {
                return ResponseEntity
                        .ok(new MessageDTO(Constantes.REGISTROS_NO_ENCONTRADO_CON_FILTRO));
            }
            return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            Constantes.HEADER_VALORACION_PERIODOS_PDF)
                    .body(pdf);
        } catch (ReportGenerationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    (String.format(Constantes.ERROR_GENERAR_REPORTE, e.getMessage())).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }
    }

    @PostMapping("/valoracion/periodos/excel")
    public ResponseEntity<?> descargarReporteValoracionPeriodosExcel(
            @RequestBody ReporteValoracionPeriodosDTO filtro) {
        try {
            byte[] pdf = reporteService.exportarReporteValoracionPeriodosExcel(filtro);
            if (pdf == null || pdf.length == 0) {
                return ResponseEntity
                        .ok(new MessageDTO(Constantes.REGISTROS_NO_ENCONTRADO_CON_FILTRO));
            }
            return ResponseEntity.ok().contentType(MediaType.parseMediaType(Constantes.CONTENT_TYPE_EXCEL))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            Constantes.HEADER_VALORACION_PERIODOS_EXCEL)
                    .body(pdf);
        } catch (ReportGenerationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    (String.format(Constantes.ERROR_GENERAR_REPORTE, e.getMessage())).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }
    }

    @PostMapping("/ordenes-pendientes-turno/pdf")
    @Operation(summary = "Generar reporte de órdenes pendientes por turno en PDF",
            description = "Genera y descarga el reporte de órdenes pendientes por turno en formato PDF.")
    public ResponseEntity<?> descargarReporteOrdenesPendientesTurnoPdf(
            @RequestBody ReporteDetalladoFiltroDTO filtro) {
        try {
            String usuario = JwtAuthenticatedUser.getUsername();
            byte[] pdf = reporteService.exportarReporteOrdenesPendientesTurnoPdf(filtro, usuario);
            if (pdf == null || pdf.length == 0) {
                return ResponseEntity
                        .ok(new MessageDTO(Constantes.REGISTROS_NO_ENCONTRADO_CON_FILTRO));
            }
            return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            Constantes.HEADER_ORDENES_PENDIENTES_TURNO_PDF)
                    .body(pdf);
        } catch (ReportGenerationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    (String.format(Constantes.ERROR_GENERAR_REPORTE, e.getMessage())).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }
    }



    @PostMapping("/ordenes-pendientes-turno/excel")
    @Operation(summary = "Descargar reporte de órdenes pendientes por turno en Excel",
            description = "Genera y descarga el reporte de órdenes pendientes por turno en formato Excel.")
    public ResponseEntity<?> descargarReporteOrdenesPendientesTurnoExcel(
            @RequestBody ReporteDetalladoFiltroDTO filtro) {
        try {
            String usuario = JwtAuthenticatedUser.getUsername();
            byte[] excel =
                    reporteService.exportarReporteOrdenesPendientesTurnoExcel(filtro, usuario);
            if (excel == null || excel.length == 0) {
                return ResponseEntity
                        .ok(new MessageDTO(Constantes.REGISTROS_NO_ENCONTRADO_CON_FILTRO));
            }
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(Constantes.CONTENT_TYPE_EXCEL))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            Constantes.HEADER_ORDENES_PENDIENTES_TURNO_EXCEL)
                    .body(excel);
        } catch (ReportGenerationException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    (String.format(Constantes.ERROR_GENERAR_EXCEL, e.getMessage())).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }
    }

    @PostMapping("/catastro-activo/excel")
    @Operation(summary = "Exportar reporte de catastro activo en Excel", description = "Genera y descarga el reporte de catastro activo en formato Excel.")
    public ResponseEntity<?> exportarCatastroActivoExcel(@RequestBody CatastroActivoFiltroDTO filtro) {
        try {
                String usuario = JwtAuthenticatedUser.getUsername();
                byte[] excel = reporteService.exportarCatastroActivoExcel(filtro, usuario);
                if (excel == null || excel.length == 0) {
                return ResponseEntity.ok(new MessageDTO(Constantes.REGISTROS_NO_ENCONTRADO_CON_FILTRO));
                }
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(Constantes.CONTENT_TYPE_EXCEL))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=catastro_activo.xlsx")
                        .body(excel);
        } catch (ReportGenerationException e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body((String.format(Constantes.ERROR_GENERAR_EXCEL, e.getMessage())).getBytes());
        } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body((String.format(Constantes.ERROR_INESPERADO, e.getMessage())).getBytes());
        }
    }

    @PostMapping("/valor-material")
    @Operation(summary = "Reporte de valor material", description = "Obtiene el reporte de valor material por fechas y EPS.")
    public ResponseEntity<List<ValorMaterialReporteDTO>> obtenerValorMaterial(@RequestBody ValorMaterialFiltroDTO filtro) {
        try {
                List<ValorMaterialReporteDTO> resultado = reporteService.obtenerValorMaterialPorFechasYEps(filtro);
                return ResponseEntity.ok(resultado);
        } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(null);
        }
        }

        @GetMapping("/fuentes")
    public List<String> listarFuentes() {
        return Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()
        );
    }
}
