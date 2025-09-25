package org.core.otass.application.service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import javax.imageio.ImageIO;
import org.core.otass.application.dto.*;
import org.core.otass.application.dto.catastro.CatastroActivoFiltroDTO;
import org.core.otass.application.dto.catastro.CatastroActivoReporteDTO;
import org.core.otass.application.dto.eventos.CuadrillaEventoResponseDTO;
import org.core.otass.application.dto.materiales.ValorMaterialFiltroDTO;
import org.core.otass.application.dto.ordenes.OrdenTrabajoToAnexosDTO;
import org.core.otass.application.dto.reportes.AlarmaGestionadaReporteDTO;
import org.core.otass.application.dto.reportes.AnexosRequestDTO;
import org.core.otass.application.dto.reportes.CategoriaIncidenciaDTO;
import org.core.otass.application.dto.reportes.CostosBreakdownDTO;
import org.core.otass.application.dto.reportes.EficienciaCuadrillaSedaparDTO;
import org.core.otass.application.dto.reportes.EstadoActualOrdenDTO;
import org.core.otass.application.dto.reportes.EstadoCalorId;
import org.core.otass.application.dto.reportes.EstadoIncidenciaDTO;
import org.core.otass.application.dto.reportes.LeyendaIncidenciaResponseDTO;
import org.core.otass.application.dto.reportes.ReporteCalorRequestDTO;
import org.core.otass.application.dto.reportes.PieChartDataDTO;
import org.core.otass.application.dto.reportes.ReporteCierreOrdenDTO;
import org.core.otass.application.dto.reportes.ReporteDetalladoDTO;
import org.core.otass.application.dto.reportes.ReporteDetalladoFiltroDTO;
import org.core.otass.application.dto.reportes.ReporteGeneradoDTO;
import org.core.otass.application.dto.reportes.ReporteOrdenesPendientesTurnoDTO;
import org.core.otass.application.dto.reportes.ReporteTrabajoCanceladoDTO;
import org.core.otass.application.dto.reportes.ReporteTrabajoDTO;
import org.core.otass.application.dto.reportes.ReporteTrabajoRequestDTO;
import org.core.otass.application.dto.reportes.ReporteTrasladoUnidadDTO;
import org.core.otass.application.dto.reportes.ReporteValoracionPeriodosDTO;
import org.core.otass.application.dto.reportes.TiempoAtencionOrdenDTO;
import org.core.otass.application.dto.reportes.ValorMaterialReporteDTO;
import org.core.otass.application.dto.reportes.ServicioIdDTO;
import org.core.otass.application.dto.valorizacion.ReporteValorOrdenDTO;
import org.core.otass.application.dto.valorizacion.ReporteValorOrdenDetalleDTO;
import org.core.otass.application.dto.valorizacion.ReporteValorOrdenPeriodoDTO;
import org.core.otass.domain.exception.ReportGenerationException;
import org.core.otass.domain.model.MaestroGeneral;
import org.core.otass.infrastructure.config.security.JwtAuthenticatedUser;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroTipoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaOrdenTrabajoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaAlarmaEjecutadaCuadrillaRepository;
import org.core.otass.infrastructure.persistence.repository.JpaCatastroActivoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaCuadrillaRepository;
import org.core.otass.infrastructure.persistence.repository.JpaEpsRepository;
import org.core.otass.infrastructure.persistence.repository.JpaHistorialEstadoOrdentrabajo;
import org.core.otass.infrastructure.persistence.repository.JpaHistorialEventoOrdenTrabajoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroEstadoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroGeneralRepository;
import org.core.otass.infrastructure.persistence.repository.JpaTipoServicioRepository;
import org.core.otass.infrastructure.persistence.repository.JpaServicioRepository;
import org.core.otass.infrastructure.persistence.repository.JpaUbigeoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaValorOrdenTrabajoDetalleRepository;
import org.core.otass.infrastructure.persistence.repository.JpaValorOrdenTrabajoRepository;
import org.core.otass.infrastructure.persistence.entity.*;
import org.core.otass.application.util.Constantes;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReporteService {

    private final JpaMaestroTipoRepository jpaMaestroTipoRepository;
    private final JpaOrdenTrabajoRepository jpaOrdenTrabajoRepository;
    private final ResourceLoader resourceLoader;
    private final JpaEpsRepository epsRepository;
    private final JpaMaestroEstadoRepository estadoOrdenRepository;
    private final JpaCuadrillaRepository cuadrillaRepository;
    private final JpaUbigeoRepository zonaGeograficaRepository;
    private final JpaValorOrdenTrabajoRepository jpaValorOrdenTrabajoRepository;
    private final JpaValorOrdenTrabajoDetalleRepository jpaValorOrdenTrabajoDetalleRepository;
    private final JpaCatastroActivoRepository jpaCatastroActivoRepository;

    private final JpaHistorialEstadoOrdentrabajo jpaHistorialEstadoOrdentrabajo;
    private final JpaHistorialEventoOrdenTrabajoRepository jpaHistorialEventoOrdenTrabajoRepository;
    private final JpaTipoServicioRepository tipoServicioRepository;
    private final JpaServicioRepository servicioRepository;
    private final JpaAlarmaEjecutadaCuadrillaRepository jpaAlarmaEjecutadaCuadrillaRepository;
    private final JpaMaestroGeneralRepository maestroGeneralRepository;
    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat(Constantes.FORMATO_FECHA_REPORTE);

    // Método auxiliar reutilizable
    private List<Integer> obtenerIdsServicios(List<ServicioIdDTO> servicios) {
        if (servicios != null && !servicios.isEmpty()) {
            return servicios.stream().map(ServicioIdDTO::getServicioId)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    private List<Integer> obtenerIdsEstadosCalor(List<EstadoCalorId> estados) {
        if (estados != null && !estados.isEmpty()) {
            return estados.stream().map(EstadoCalorId::getId)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    private String obtenerNombreUsuario() {
        String nombre = JwtAuthenticatedUser.getUsername();
        return (nombre != null && !nombre.trim().isEmpty()) ? nombre
                : Constantes.USUARIO_REPORTE_NO_DISPONIBLE;
    }

    private String safeString(String value) {
        return (value != null) ? value : Constantes.VALOR_DEFECTO_ESPACIO;
    }

    private String safeString(Object value) {
    return (value != null) ? value.toString() : Constantes.VALOR_DEFECTO_ESPACIO;
    }

    private String formatDate(Date date, String pattern) {
        if (date != null) {
            return new SimpleDateFormat(pattern).format(date);
        }
        return Constantes.VALOR_DEFECTO_ESPACIO;
    }

    private BufferedImage cargarLogo(String logoPath) throws IOException {
        try {
            return ImageIO.read(resourceLoader.getResource(logoPath).getInputStream());
        } catch (IOException e) {
            log.error("Error al cargar logo: {}", logoPath, e);
            throw e;
        }
    }

    private String rellenarCerosSiNull(String valor, Integer epsId, String codigo) {
        int cantidadCeros = 7; // valor por defecto
        if (epsId != null && codigo != null) {
            Optional<MaestroGeneral> result = maestroGeneralRepository
                    .findByEpsIdAndItemAndCodigoAndEsEliminado(epsId, 2, codigo, false);
            if (result.isPresent()) {
                try {
                    cantidadCeros = Integer.parseInt(result.get().getValor());
                } catch (NumberFormatException e) {
                    log.error(codigo, e);
                }
            }
        }
        if (valor == null || valor.trim().isEmpty()) {
            String format = String.format("%%0%dd", cantidadCeros);
            return String.format(format, 0);
        }
        return valor;
    }

    private void ajustarRangoTodoElDia(ReporteTrabajoRequestDTO filtro) {
    if (filtro.getFechaDesde() != null) {
        filtro.setFechaDesde(filtro.getFechaDesde().toLocalDate().atStartOfDay());
    }
    if (filtro.getFechaHasta() != null) {
        filtro.setFechaHasta(filtro.getFechaHasta().toLocalDate().atTime(23, 59, 59, 999_000_000));
    }
}
    private void ajustarRangoTodoElDia(ReporteDetalladoFiltroDTO filtro) {
    if (filtro.getFechaDesde() != null &&
        filtro.getFechaDesde().toLocalTime().equals(LocalTime.MIDNIGHT)) {
        filtro.setFechaDesde(filtro.getFechaDesde().toLocalDate().atStartOfDay());
    }
    if (filtro.getFechaHasta() != null &&
        filtro.getFechaHasta().toLocalTime().equals(LocalTime.MIDNIGHT)) {
        filtro.setFechaHasta(filtro.getFechaHasta().toLocalDate().atTime(23, 59, 59, 999_000_000));
    }
}
    private void ajustarRangoTodoElDia(ReporteValoracionPeriodosDTO filtro) {
    if (filtro.getFechaDesde() != null &&
        filtro.getFechaDesde().toLocalTime().equals(LocalTime.MIDNIGHT)) {
        filtro.setFechaDesde(filtro.getFechaDesde().toLocalDate().atStartOfDay());
    }
    if (filtro.getFechaHasta() != null &&
        filtro.getFechaHasta().toLocalTime().equals(LocalTime.MIDNIGHT)) {
        filtro.setFechaHasta(filtro.getFechaHasta().toLocalDate().atTime(23, 59, 59, 999_000_000));
    }
}
    private void ajustarRangoTodoElDia(ReporteCalorRequestDTO filtro) {
    if (filtro.getFechaDesde() != null &&
        filtro.getFechaDesde().toLocalTime().equals(LocalTime.MIDNIGHT)) {
        filtro.setFechaDesde(filtro.getFechaDesde().toLocalDate().atStartOfDay());
    }
    if (filtro.getFechaHasta() != null &&
        filtro.getFechaHasta().toLocalTime().equals(LocalTime.MIDNIGHT)) {
        filtro.setFechaHasta(filtro.getFechaHasta().toLocalDate().atTime(23, 59, 59, 999_000_000));
    }
}
    private void ajustarRangoTodoElDia(ValorMaterialFiltroDTO filtro) {
    if (filtro.getFechaDesde() != null &&
        filtro.getFechaDesde().toLocalTime().equals(LocalTime.MIDNIGHT)) {
        filtro.setFechaDesde(filtro.getFechaDesde().toLocalDate().atStartOfDay());
    }
    if (filtro.getFechaHasta() != null &&
        filtro.getFechaHasta().toLocalTime().equals(LocalTime.MIDNIGHT)) {
        filtro.setFechaHasta(filtro.getFechaHasta().toLocalDate().atTime(23, 59, 59, 999_000_000));
    }
}
    private void ajustarRangoTodoElDia(CatastroActivoFiltroDTO filtro) {
    if (filtro.getFechaDesde() != null &&
        filtro.getFechaDesde().toLocalTime().equals(LocalTime.MIDNIGHT)) {
        filtro.setFechaDesde(filtro.getFechaDesde().toLocalDate().atStartOfDay());
    }
    if (filtro.getFechaHasta() != null &&
        filtro.getFechaHasta().toLocalTime().equals(LocalTime.MIDNIGHT)) {
        filtro.setFechaHasta(filtro.getFechaHasta().toLocalDate().atTime(23, 59, 59, 999_000_000));
    }
}

 
    // Reporte de órdenes
    public byte[] generarReporteOrdenes(ListarOrdenRequestDTO request)
            throws ReportGenerationException {
        List<OrdenListadoDTO> ordenes =
                jpaOrdenTrabajoRepository.obtenerListaOrdenesConFiltros(request);
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(ordenes);

        log.info(Constantes.LOG_CARGA_REPORTE_ORDENES);
        try (InputStream reportStream =
                this.getClass().getResourceAsStream(Constantes.PLANTILLA_PRUEBA_JASPER)) {
            if (reportStream == null) {
                throw new EntityNotFoundException(Constantes.ERROR_CARGA_PLANTILLA_PRUEBA);
            }
            log.info(Constantes.LOG_REPORTE_CARGADO);

            Map<String, Object> parametros = new HashMap<>();
            JasperPrint print = JasperFillManager.fillReport(reportStream, parametros, dataSource);
            log.info(Constantes.LOG_REPORTE_LLENADO);
            return JasperExportManager.exportReportToPdf(print);
        } catch (JRException e) {
            log.error(Constantes.ERROR_LLENAR_REPORTE, e.getMessage(), e);
            throw new ReportGenerationException(Constantes.ERROR_LLENAR_REPORTE + e.getMessage(),
                    e);
        } catch (IOException e) {
            log.error(Constantes.ERROR_LLENAR_REPORTE, e.getMessage(), e);
            throw new ReportGenerationException(Constantes.ERROR_LLENAR_REPORTE + e.getMessage(),
                    e);
        }
    }

    // Reporte anexo unificado
    public ReporteGeneradoDTO generarReporteAnexoUnificado(AnexosRequestDTO request,
            OrdenTrabajoToAnexosDTO dtoOptional) throws ReportGenerationException {
        OrdenTrabajoToAnexosDTO dataReporte = (dtoOptional != null) ? dtoOptional
                : jpaOrdenTrabajoRepository.findByNumeroOrdenToAnexos(request.getNumeroOrden(),
                        request.getEpsId());
        return generarAnexoUnificado(dataReporte);
    }

    private ReporteGeneradoDTO generarAnexoUnificado(OrdenTrabajoToAnexosDTO orden)
            throws ReportGenerationException {
        if (orden == null) {
            throw new ReportGenerationException(Constantes.ORDEN_TRABAJO_NO_ENCONTRADA_REPORTE);
        }

        ReporteConfiguracion config = determinarConfiguracionAnexo(orden);
        Map<String, Object> parametros = prepararParametrosAnexo(orden);

        try (InputStream jrxmlInput =
                resourceLoader.getResource(config.plantillaPath).getInputStream();
                InputStream imageInput =
                        resourceLoader.getResource(config.logoPath).getInputStream()) {

            JasperReport jasperReport = JasperCompileManager.compileReport(jrxmlInput);
            BufferedImage image = ImageIO.read(imageInput);

            parametros.put(Constantes.PARAM_LOGO, image);
            JasperPrint jasperPrint =
                    JasperFillManager.fillReport(jasperReport, parametros, new JREmptyDataSource());
            byte[] pdf = JasperExportManager.exportReportToPdf(jasperPrint);

            return new ReporteGeneradoDTO(pdf, config.nombreArchivo);
        } catch (IOException | JRException e) {
            throw new ReportGenerationException(Constantes.ERROR_GENERAR_REPORTE + e.getMessage(),
                    e);
        }
    }

    private ReporteConfiguracion determinarConfiguracionAnexo(OrdenTrabajoToAnexosDTO orden) {
        String formato = orden.getFormato();
        if (orden.getEpsId().equals(Constantes.ID_EPS_SEDAPAR)) {
            if (Constantes.FORMATO_ANEXO_01.equals(formato)) {
                return new ReporteConfiguracion(Constantes.LOGO_SEDAPAR,
                        Constantes.PLANTILLA_ANEXO_FORMATO1_SEDAPAR_JRXML, String.format(
                                Constantes.ARCHIVO_ANEXO_FORMATO1_SEDAPAR, orden.getNumeroOrden()));
            } else if (Constantes.FORMATO_ANEXO_06.equals(formato)) {
                return new ReporteConfiguracion(Constantes.LOGO_SEDAPAR,
                        Constantes.PLANTILLA_ANEXO6_SEDAPAR_JRXML,
                        String.format(Constantes.ARCHIVO_ANEXO6_SEDAPAR, orden.getNumeroOrden()));
            } else {
                throw new ReportGenerationException(
                        String.format(Constantes.FORMATO_NO_RECONOCIDO, formato));
            }
        } else if (orden.getEpsId().equals(Constantes.ID_EPS_ALN)) {
            if (Constantes.FORMATO_ANEXO_01.equals(formato)) {
                return new ReporteConfiguracion(Constantes.LOGO_ALN,
                        Constantes.PLANTILLA_ANEXO_FORMATO1_ALN_JRXML, String.format(
                                Constantes.ARCHIVO_ANEXO_FORMATO1_ALN, orden.getNumeroOrden()));
            } else if (Constantes.FORMATO_ANEXO_06.equals(formato)) {
                return new ReporteConfiguracion(Constantes.LOGO_ALN,
                        Constantes.PLANTILLA_ANEXO6_ALN_JRXML,
                        String.format(Constantes.ARCHIVO_ANEXO6_ALN, orden.getNumeroOrden()));
            } else {
                throw new ReportGenerationException(
                        String.format(Constantes.FORMATO_NO_RECONOCIDO, formato));
            }
        } else {
            throw new ReportGenerationException(
                    String.format(Constantes.EPS_NO_RECONOCIDA, orden.getEpsId()));
        }
    }

    private Map<String, Object> prepararParametrosAnexo(OrdenTrabajoToAnexosDTO orden) {
        Map<String, Object> parametros = new HashMap<>();
        Date momentoRegistroDate =
                Date.from(orden.getMomentoRegistro().atZone(ZoneId.systemDefault()).toInstant());
        Date dateReporte = new Date();

        parametros.put(Constantes.PARAM_NOMBRE_SOLICITANTE,
                safeString(orden.getNombreSolicitante()));
        parametros.put(Constantes.PARAM_NUMERO_DOCUMENTO, safeString(orden.getNumeroDocumento()));
        parametros.put(Constantes.PARAM_RAZON_SOCIAL, safeString(orden.getNombreCliente()));
        parametros.put(Constantes.PARAM_DIRECCION, safeString(orden.getDireccion()));
        parametros.put(Constantes.PARAM_DISTRITO, safeString(orden.getDistrito()));
        parametros.put(Constantes.PARAM_PROVINCIA, safeString(orden.getProvincia()));
        parametros.put(Constantes.PARAM_TELEFONO, safeString(orden.getTelefonoResidencial()));
        parametros.put(Constantes.PARAM_CELULAR, safeString(orden.getNumeroCelular()));
        parametros.put(Constantes.PARAM_CORREO_ELECTRONICO,
                safeString(orden.getCorreoElectronico()));
        parametros.put(Constantes.PARAM_CIRCUITO, safeString(orden.getCircuito()));
        parametros.put(Constantes.PARAM_MODALIDAD_ATENCION,
                safeString(orden.getModalidadAtencion()));
        parametros.put(Constantes.PARAM_RECEPCIONADO_POR, safeString(orden.getRecepcionadoPor()));
        parametros.put(Constantes.PARAM_TELEFONO_CELULAR, safeString(orden.getTelefonoResidencial()
                + Constantes.TELEFONO_CELULAR_SEPARADOR + orden.getNumeroCelular()));
        parametros.put(Constantes.PARAM_MOMENTO_REGISTRO,
                formatDate(momentoRegistroDate, Constantes.FORMATO_FECHA_REPORTE));
        parametros.put(Constantes.PARAM_HORA_REGISTRO,
                formatDate(momentoRegistroDate, Constantes.FORMATO_HORA_REPORTE));
        parametros.put(Constantes.PARAM_FECHA_REPORTE,
                formatDate(dateReporte, Constantes.FORMATO_FECHA_REPORTE));
        parametros.put(Constantes.PARAM_HORA_REPORTE,
                formatDate(dateReporte, Constantes.FORMATO_HORA_REPORTE));
        parametros.put(Constantes.PARAM_CODIGO_SOLICITUD, safeString(orden.getNumeroOrden()));
        parametros.put(Constantes.PARAM_NUMERO_SUMINISTRO, safeString(orden.getNumeroConexion()));
        parametros.put(Constantes.PARAM_NUMERO_MEDIDOR, safeString(orden.getNumeroMedidor()));
        parametros.put(Constantes.PARAM_INFORMACION_SOLICITUD,
                safeString(orden.getInformacionSolicitud()));
        parametros.put(Constantes.PARAM_SERVICIO, safeString(orden.getServicio()));

        return parametros;
    }

    // Reporte detallado
    public ReporteGeneradoDTO generarReporteDetallado(ReporteDetalladoFiltroDTO filtro)
            throws ReportGenerationException {
        List<Integer> servicioIds = obtenerIdsServicios(filtro.getServicios());
        List<ReporteDetalladoDTO> datos =
                jpaOrdenTrabajoRepository.obtenerReporteDetallado(filtro, servicioIds);
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(datos);

        Map<String, Object> parametros = generarParametrosReporteDetallado(filtro);

        try (InputStream jasperInput = resourceLoader
                .getResource(Constantes.PLANTILLA_REPORTE_DETALLADO_JASPER).getInputStream()) {
            JasperPrint jasperPrint =
                    JasperFillManager.fillReport(jasperInput, parametros, dataSource);
            byte[] pdf = JasperExportManager.exportReportToPdf(jasperPrint);
            return new ReporteGeneradoDTO(pdf, Constantes.ARCHIVO_REPORTE_DETALLADO);
        } catch (IOException | JRException e) {
            throw new ReportGenerationException(Constantes.ERROR_GENERAR_REPORTE + e.getMessage(),
                    e);
        }
    }

    public byte[] exportarReporteDetalladoExcel(ReporteDetalladoFiltroDTO filtro)
            throws ReportGenerationException {
        List<Integer> servicioIds = obtenerIdsServicios(filtro.getServicios());
        List<ReporteDetalladoDTO> datos =
                jpaOrdenTrabajoRepository.obtenerReporteDetallado(filtro, servicioIds);
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(datos);

        Map<String, Object> parametros = generarParametrosReporteDetallado(filtro);

        try (InputStream jasperInput = resourceLoader
                .getResource(Constantes.PLANTILLA_REPORTE_DETALLADO_JASPER).getInputStream();
                ByteArrayOutputStream xlsStream = new ByteArrayOutputStream()) {

            JasperPrint jasperPrint =
                    JasperFillManager.fillReport(jasperInput, parametros, dataSource);
            JRXlsxExporter exporter = new JRXlsxExporter();
            exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
            exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(xlsStream));
            exporter.exportReport();

            return xlsStream.toByteArray();
        } catch (IOException | JRException e) {
            throw new ReportGenerationException(Constantes.ERROR_GENERAR_EXCEL + e.getMessage(), e);
        }
    }

    private Map<String, Object> generarParametrosReporteDetallado(ReporteDetalladoFiltroDTO filtro)
            throws ReportGenerationException {
        Map<String, Object> parametros = new HashMap<>();

        if (filtro.getFechaDesde() != null) {
            parametros.put(Constantes.PARAM_FECHA_DESDE, dateFormat.format(
                    Date.from(filtro.getFechaDesde().atZone(ZoneId.systemDefault()).toInstant())));
        } else {
            parametros.put(Constantes.PARAM_FECHA_DESDE, Constantes.VALOR_DEFECTO_ESPACIO);
        }
        if (filtro.getFechaHasta() != null) {
            parametros.put(Constantes.PARAM_FECHA_HASTA, dateFormat.format(
                    Date.from(filtro.getFechaHasta().atZone(ZoneId.systemDefault()).toInstant())));
        } else {
            parametros.put(Constantes.PARAM_FECHA_HASTA, Constantes.VALOR_DEFECTO_ESPACIO);
        }

        String epsNombre = "";
        if (filtro.getEpsId() != null) {
            EpsEntity eps = epsRepository.findById(filtro.getEpsId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            String.format(Constantes.EPS_NO_ENCONTRADA_ID, filtro.getEpsId())));
            epsNombre = eps.getNombre();
        }
        filtro.setEpsNombre(epsNombre);

        String tipoTrabajoNombre = "";
        if (filtro.getTipoTrabajoId() != null) {
            MaestroTipoEntity tipo =
                    jpaMaestroTipoRepository.findById(filtro.getTipoTrabajoId())
                            .orElseThrow(() -> new EntityNotFoundException(
                                    String.format(Constantes.TIPO_SERVICIO_NO_ENCONTRADO_ID,
                                            filtro.getTipoTrabajoId())));
            tipoTrabajoNombre = tipo.getNombre();
        }
        filtro.setTipoTrabajoNombre(tipoTrabajoNombre);

        String cuadrillaNombre = "";
        if (filtro.getCuadrillaId() != null) {
            CuadrillaOrdenEntity cuadrilla =
                    cuadrillaRepository.findById(filtro.getCuadrillaId())
                            .orElseThrow(() -> new EntityNotFoundException(
                                    String.format(Constantes.MENSAJE_CUADRILLA_NO_ENCONTRADA,
                                            filtro.getCuadrillaId())));
            cuadrillaNombre = cuadrilla.getNombreCuadrilla();
        }
        filtro.setCuadrillaNombre(cuadrillaNombre);

        String zonaGeograficaNombre = "";
        if (filtro.getZonaGeograficaId() != null) {
            UbigeoEntity zona =
                    zonaGeograficaRepository.findById(filtro.getZonaGeograficaId())
                            .orElseThrow(() -> new EntityNotFoundException(
                                    String.format(Constantes.UBIGEO_NO_ENCONTRADO,
                                            filtro.getZonaGeograficaId())));
            zonaGeograficaNombre = zona.getNombre();
        }
        filtro.setZonaGeograficaNombre(zonaGeograficaNombre);

        String estadoNombre = "";
        if (filtro.getEstadoOrdenId() != null) {
            MaestroEstadoEntity estado = estadoOrdenRepository.findById(filtro.getEstadoOrdenId())
                    .orElseThrow(() -> new EntityNotFoundException(String
                            .format(Constantes.ESTADO_NO_ENCONTRADO, filtro.getEstadoOrdenId())));
            estadoNombre = estado.getNombre();
        }
        filtro.setEstadoNombre(estadoNombre);

        String servicioNombre = obtenerNombreServicios(filtro.getServicios());
        String tipoServicioNombre = obtenerNombreTipoServicio(filtro.getTipoServicioId());

        parametros.put(Constantes.PARAM_USUARIO_REPORTE, obtenerNombreUsuario());
        parametros.put(Constantes.PARAM_TIPO_TRABAJO, tipoTrabajoNombre);
        parametros.put(Constantes.PARAM_CUADRILLA, cuadrillaNombre);
        parametros.put(Constantes.PARAM_ZONA_GEOGRAFICA, zonaGeograficaNombre);
        parametros.put(Constantes.PARAM_ESTADO, estadoNombre);
        parametros.put(Constantes.PARAM_EPS, epsNombre);
        parametros.put(Constantes.PARAM_SERVICIO, servicioNombre);
        parametros.put(Constantes.PARAM_TIPO_SERVICIO, tipoServicioNombre);
        parametros.put(Constantes.PARAM_FECHA_REPORTE,
                formatDate(new Date(), Constantes.FORMATO_FECHA_REPORTE));
        parametros.put(Constantes.PARAM_HORA_REPORTE,
                formatDate(new Date(), Constantes.FORMATO_HORA_REPORTE));

        try {
            BufferedImage logo = cargarLogo(Constantes.LOGO_SEDAPAR);
            parametros.put(Constantes.PARAM_LOGO, logo);
        } catch (IOException e) {
            throw new ReportGenerationException(Constantes.ERROR_CARGAR_LOGO + e.getMessage(), e);
        }

        return parametros;
    }

    public List<ReporteDetalladoDTO> obtenerReporteDetallado(ReporteDetalladoFiltroDTO filtro) {
        List<Integer> servicioIds = obtenerIdsServicios(filtro.getServicios());
        return jpaOrdenTrabajoRepository.obtenerReporteDetallado(filtro, servicioIds);
    }

    // Reporte de trabajos
    public List<ReporteTrabajoDTO> generarReporteTrabajos(ReporteTrabajoRequestDTO filtro) {
        ajustarRangoTodoElDia(filtro);
        List<Integer> servicioIds = obtenerIdsServicios(filtro.getServicios());

        if (servicioIds == null || servicioIds.isEmpty()) {
            servicioIds = null;
        }
        List<ReporteDetalladoDTO> lista =
                jpaOrdenTrabajoRepository.obtenerReporteTrabajoDetallado(filtro, servicioIds);
        return lista.stream().map(dto -> mapearReporteTrabajoDTO(dto, filtro.getEpsId()))
                .collect(Collectors.toList());
    }

    private ReporteTrabajoDTO mapearReporteTrabajoDTO(ReporteDetalladoDTO dto, Integer epsId) {
        Long tiempoAtencion =
                calcularTiempoAtencion(dto.getFechaCreacion(), dto.getFechaFinalizacion());
        return new ReporteTrabajoDTO(safeString(dto.getNumeroOrden()),
                safeString(rellenarCerosSiNull(dto.getNumeroConexion(), epsId,
                        Constantes.FORMATO_CEROS_CONEXION)),
                safeString(dto.getCliente()), safeString(dto.getCircuitoCliente()),
                safeString(dto.getServicio()), safeString(dto.getEstadoOrdenTrabajoDescripcion()),
                dto.getFechaCreacion(), tiempoAtencion, null, // valorizacionOrden pendiente
                safeString(dto.getDatosComplementariosDireccion()), dto.getFechaAsignacion());
    }

    private Long calcularTiempoAtencion(LocalDateTime inicio, LocalDateTime fin) {
        if (inicio != null && fin != null) {
            return Duration.between(inicio, fin).toMinutes();
        }
        return null;
    }

    public byte[] generarPdfReporteTrabajos(List<ReporteTrabajoDTO> data,
            ReporteTrabajoRequestDTO filtro, String usuario) throws ReportGenerationException {
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(data);
        Map<String, Object> parametros = prepararParametrosTrabajos(filtro, usuario);
        ReporteConfiguracion config = determinarConfiguracionTrabajos(filtro.getEpsId());

        try (InputStream jasperInput =
                resourceLoader.getResource(config.plantillaPath).getInputStream()) {
            BufferedImage logo = cargarLogo(config.logoPath);
            parametros.put(Constantes.PARAM_LOGO, logo);
            JasperPrint jasperPrint =
                    JasperFillManager.fillReport(jasperInput, parametros, dataSource);
            return JasperExportManager.exportReportToPdf(jasperPrint);
        } catch (IOException | JRException e) {
            throw new ReportGenerationException(Constantes.ERROR_GENERAR_REPORTE + e.getMessage(),
                    e);
        }
    }

    public byte[] exportarReporteTrabajosExcel(List<ReporteTrabajoDTO> data,
            ReporteTrabajoRequestDTO filtro, String usuario) throws ReportGenerationException {
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(data);
        Map<String, Object> parametros = prepararParametrosTrabajos(filtro, usuario);
        ReporteConfiguracion config = determinarConfiguracionTrabajos(filtro.getEpsId());

        try (InputStream jasperInput =
                resourceLoader.getResource(config.plantillaPath).getInputStream();
                ByteArrayOutputStream xlsStream = new ByteArrayOutputStream()) {
            BufferedImage logo = cargarLogo(config.logoPath);
            parametros.put(Constantes.PARAM_LOGO, logo);
            JasperPrint jasperPrint =
                    JasperFillManager.fillReport(jasperInput, parametros, dataSource);
            JRXlsxExporter exporter = new JRXlsxExporter();
            exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
            exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(xlsStream));
            exporter.exportReport();
            return xlsStream.toByteArray();
        } catch (IOException | JRException e) {
            throw new ReportGenerationException(Constantes.ERROR_GENERAR_EXCEL + e.getMessage(), e);
        }
    }

    private Map<String, Object> prepararParametrosTrabajos(ReporteTrabajoRequestDTO filtro,
            String usuario) {
        Map<String, Object> parametros = new HashMap<>();
        String fechaDesdeStr = filtro.getFechaDesde() != null
                ? dateFormat.format(java.sql.Timestamp.valueOf(filtro.getFechaDesde()))
                : Constantes.VALOR_DEFECTO_ESPACIO;
        String fechaHastaStr = filtro.getFechaHasta() != null
                ? dateFormat.format(java.sql.Timestamp.valueOf(filtro.getFechaHasta()))
                : Constantes.VALOR_DEFECTO_ESPACIO;

        String tipoServicioNombre = obtenerNombreTipoServicio(filtro.getTipoServicioId());
        String servicioNombre = obtenerNombreServicios(filtro.getServicios());
        String tituloCircuito = obtenerTituloCircuito(filtro.getEpsId());
        parametros.put(Constantes.PARAM_TITULO_CIRCUITO, tituloCircuito);
        parametros.put(Constantes.PARAM_USUARIO_REPORTE, usuario);
        parametros.put(Constantes.PARAM_FECHA_REPORTE,
                formatDate(new Date(), Constantes.FORMATO_FECHA_REPORTE));
        parametros.put(Constantes.PARAM_HORA_REPORTE,
                formatDate(new Date(), Constantes.FORMATO_HORA_REPORTE));
        parametros.put(Constantes.PARAM_FECHA_DESDE, fechaDesdeStr);
        parametros.put(Constantes.PARAM_FECHA_HASTA, fechaHastaStr);
        parametros.put(Constantes.PARAM_TIPO_SERVICIO, tipoServicioNombre);
        parametros.put(Constantes.PARAM_SERVICIO, servicioNombre);
        return parametros;
    }

    private String obtenerNombreServicios(List<ServicioIdDTO> servicios) {
        if (servicios != null && !servicios.isEmpty()) {
            List<Integer> servicioIds = servicios.stream().map(ServicioIdDTO::getServicioId)
                    .collect(Collectors.toList());
            List<ServicioEntity> servicioEntities = servicioRepository.findByIdIn(servicioIds);
            Map<Integer, String> idToNombre = servicioEntities.stream()
                    .collect(Collectors.toMap(ServicioEntity::getId, ServicioEntity::getNombre));
            return servicioIds.stream()
                    .map(id -> idToNombre.getOrDefault(id,
                            String.format(Constantes.ID_NO_ENCONTRADO, id)))
                    .collect(Collectors.joining(", "));
        }
        return Constantes.VALOR_DEFECTO_ESPACIO;
    }

    private String obtenerNombreTipoServicio(Integer tipoServicioId) {
        if (tipoServicioId != null) {
            TipoServicioEntity tipo = tipoServicioRepository.findById(tipoServicioId)
                    .orElseThrow(() -> new EntityNotFoundException(String
                            .format(Constantes.TIPO_SERVICIO_NO_ENCONTRADO_ID, tipoServicioId)));
            return tipo.getNombre();
        }
        return Constantes.VALOR_DEFECTO_ESPACIO;
    }

    private String obtenerTituloCircuito(Integer epsId) {
        if (epsId != null) {
            Optional<MaestroGeneral> result = maestroGeneralRepository
                    .findByEpsIdAndItemAndCodigoAndEsEliminado(epsId, 2, "D02", false);
            String valor = result.map(MaestroGeneral::getValor).orElse(null);
            if (valor != null && !valor.trim().isEmpty()) {
                return valor;
            }
        }
        return Constantes.VALOR_DEFECTO_ESPACIO;
    }

    private ReporteConfiguracion determinarConfiguracionTrabajos(Integer epsId) {
        EpsEntity eps = epsRepository.findById(epsId).orElseThrow(() -> new EntityNotFoundException(
                String.format(Constantes.EPS_NO_ENCONTRADA_ID, epsId)));
        String codigoEps = eps.getCodigo().toUpperCase();

        if (Constantes.CODIGO_EPS_SEDAPAR_REPORTES.equalsIgnoreCase(codigoEps)) {
            return new ReporteConfiguracion(Constantes.LOGO_SEDAPAR,
                    Constantes.PLANTILLA_REPORTE_ORDEN_TRABAJO_JASPER, null);
        } else if (Constantes.CODIGO_EPS_ALN_REPORTES.equalsIgnoreCase(codigoEps)) {
            return new ReporteConfiguracion(Constantes.LOGO_ALN,
                    Constantes.PLANTILLA_REPORTE_ORDEN_TRABAJO_JASPER, null);
        } else {
            throw new ReportGenerationException(
                    String.format(Constantes.EPS_NO_SOPORTADA_REPORTE, codigoEps));
        }
    }

    // Reporte resolución averías
    public ReporteGeneradoDTO generarReporteResolucionAverias(ReporteDetalladoFiltroDTO filtro)
            throws ReportGenerationException {
        ajustarRangoTodoElDia(filtro);
        List<Integer> servicioIds = obtenerIdsServicios(filtro.getServicios());
        if (servicioIds == null || servicioIds.isEmpty()) {
            servicioIds = null;
        }
        List<IncidenciaResolucionDTO> incidencias =
                jpaOrdenTrabajoRepository.obtenerIncidenciasResolucion(filtro, servicioIds);
        if (incidencias == null || incidencias.isEmpty()) {
            return null;
        }

        for (IncidenciaResolucionDTO dto : incidencias) {
            dto.setNumeroConexion(
                    rellenarCerosSiNull(dto.getNumeroConexion(), filtro.getEpsId(), "R01"));
            List<CuadrillaEventoResponseDTO> eventos = jpaHistorialEventoOrdenTrabajoRepository
                    .listarEventosPorOrdenTrabajo(dto.getId());
            dto.setFechaLlegadaCampo(eventos.stream()
                    .filter(e -> Constantes.EVENTO_LLEGADA_CAMPO
                            .equalsIgnoreCase(e.getNombreEvento()))
                    .map(CuadrillaEventoResponseDTO::getFechaCreacion).findFirst().orElse(null));
            dto.setFechaInicioCampo(eventos.stream()
                    .filter(e -> "Inicio de Campo".equalsIgnoreCase(e.getNombreEvento()))
                    .map(CuadrillaEventoResponseDTO::getFechaCreacion).findFirst().orElse(null));
            dto.setFechaFinalizacionCampo(eventos.stream()
                    .filter(e -> "Atendido en Campo".equalsIgnoreCase(e.getNombreEvento()))
                    .map(CuadrillaEventoResponseDTO::getFechaCreacion).findFirst().orElse(null));
            dto.setFechaCierre(dto.getFechaFinalizacionCampo());
            if (dto.getFechaLlegadaCampo() != null && dto.getFechaFinalizacionCampo() != null) {
                dto.setTiempoResolucionMinutos(Duration
                        .between(dto.getFechaLlegadaCampo(), dto.getFechaFinalizacionCampo())
                        .toMinutes());
            }
        }

        Long promedioMin = incidencias.stream().filter(i -> i.getTiempoResolucionMinutos() != null)
                .mapToLong(IncidenciaResolucionDTO::getTiempoResolucionMinutos).sum();
        int cantidad = (int) incidencias.stream()
                .filter(i -> i.getTiempoResolucionMinutos() != null).count();
        promedioMin = (cantidad > 0) ? promedioMin / cantidad : null;

        TiempoMedioResolucionDTO dtoTiempo = new TiempoMedioResolucionDTO();
        dtoTiempo.setMinutosPromedio(promedioMin);
        dtoTiempo.setIncidencias(incidencias);

        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(incidencias);
        Map<String, Object> parametros =
                prepararParametrosReporte(filtro, dtoTiempo, obtenerNombreUsuario());
        ReporteConfiguracion config = obtenerConfiguracionPorEps(filtro.getEpsId());

        try (InputStream jasperInput =
                resourceLoader.getResource(config.plantillaPath).getInputStream()) {
            BufferedImage logo = cargarLogo(config.logoPath);
            parametros.put(Constantes.PARAM_LOGO, logo);
            JasperPrint jasperPrint =
                    JasperFillManager.fillReport(jasperInput, parametros, dataSource);
            byte[] pdf = JasperExportManager.exportReportToPdf(jasperPrint);
            return new ReporteGeneradoDTO(pdf, config.nombreArchivo);
        } catch (IOException | JRException e) {
            throw new ReportGenerationException(Constantes.ERROR_GENERAR_REPORTE + e.getMessage(),
                    e);
        }
    }

    public byte[] exportarReporteResolucionAveriasExcel(ReporteDetalladoFiltroDTO filtro)
            throws ReportGenerationException {
        ajustarRangoTodoElDia(filtro);
        List<Integer> servicioIds = obtenerIdsServicios(filtro.getServicios());
        if (servicioIds == null || servicioIds.isEmpty()) {
            servicioIds = null;
        }
        List<IncidenciaResolucionDTO> incidencias =
                jpaOrdenTrabajoRepository.obtenerIncidenciasResolucion(filtro, servicioIds);
        if (incidencias == null || incidencias.isEmpty()) {
            return null;
        }

        for (IncidenciaResolucionDTO dto : incidencias) {
            List<CuadrillaEventoResponseDTO> eventos = jpaHistorialEventoOrdenTrabajoRepository
                    .listarEventosPorOrdenTrabajo(dto.getId());
            dto.setFechaLlegadaCampo(eventos.stream()
                    .filter(e -> Constantes.EVENTO_LLEGADA_CAMPO
                            .equalsIgnoreCase(e.getNombreEvento()))
                    .map(CuadrillaEventoResponseDTO::getFechaCreacion).findFirst().orElse(null));
            dto.setFechaInicioCampo(eventos.stream()
                    .filter(e -> "Inicio de Campo".equalsIgnoreCase(e.getNombreEvento()))
                    .map(CuadrillaEventoResponseDTO::getFechaCreacion).findFirst().orElse(null));
            dto.setFechaFinalizacionCampo(eventos.stream()
                    .filter(e -> "Atendido en Campo".equalsIgnoreCase(e.getNombreEvento()))
                    .map(CuadrillaEventoResponseDTO::getFechaCreacion).findFirst().orElse(null));
            dto.setFechaCierre(dto.getFechaFinalizacionCampo());
            if (dto.getFechaLlegadaCampo() != null && dto.getFechaFinalizacionCampo() != null) {
                dto.setTiempoResolucionMinutos(Duration
                        .between(dto.getFechaLlegadaCampo(), dto.getFechaFinalizacionCampo())
                        .toMinutes());
            }
        }

        Long promedioMin = incidencias.stream().filter(i -> i.getTiempoResolucionMinutos() != null)
                .mapToLong(IncidenciaResolucionDTO::getTiempoResolucionMinutos).sum();
        int cantidad = (int) incidencias.stream()
                .filter(i -> i.getTiempoResolucionMinutos() != null).count();
        promedioMin = (cantidad > 0) ? promedioMin / cantidad : null;

        TiempoMedioResolucionDTO dtoTiempo = new TiempoMedioResolucionDTO();
        dtoTiempo.setMinutosPromedio(promedioMin);
        dtoTiempo.setIncidencias(incidencias);

        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(incidencias);
        Map<String, Object> parametros =
                prepararParametrosReporte(filtro, dtoTiempo, obtenerNombreUsuario());
        ReporteConfiguracion config = obtenerConfiguracionPorEps(filtro.getEpsId());

        try (InputStream jasperInput =
                resourceLoader.getResource(config.plantillaPath).getInputStream();
                ByteArrayOutputStream xlsStream = new ByteArrayOutputStream()) {
            BufferedImage logo = cargarLogo(config.logoPath);
            parametros.put(Constantes.PARAM_LOGO, logo);
            JasperPrint jasperPrint =
                    JasperFillManager.fillReport(jasperInput, parametros, dataSource);
            JRXlsxExporter exporter = new JRXlsxExporter();
            exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
            exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(xlsStream));
            exporter.exportReport();
            return xlsStream.toByteArray();
        } catch (IOException | JRException e) {
            throw new ReportGenerationException(Constantes.ERROR_GENERAR_EXCEL + e.getMessage(), e);
        }
    }

    private Map<String, Object> prepararParametrosReporte(ReporteDetalladoFiltroDTO filtro,
            TiempoMedioResolucionDTO dto, String usuario) {
        Map<String, Object> parametros = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_REPORTE);
        String tituloCircuito = obtenerTituloCircuito(filtro.getEpsId());
        String tipoServicioNombre = obtenerNombreTipoServicio(filtro.getTipoServicioId());
        String servicioNombre = obtenerNombreServicios(filtro.getServicios());
        parametros.put(Constantes.PARAM_TITULO_CIRCUITO, tituloCircuito);
        parametros.put(Constantes.PARAM_TIEMPO_MEDIO_RESOLUCION, dto.getTiempoFormateado());
        parametros.put(Constantes.PARAM_USUARIO_REPORTE, usuario);
        parametros.put(Constantes.PARAM_FECHA_REPORTE,
                formatDate(new Date(), Constantes.FORMATO_FECHA_REPORTE));
        parametros.put(Constantes.PARAM_HORA_REPORTE,
                formatDate(new Date(), Constantes.FORMATO_HORA_REPORTE));
        parametros.put(Constantes.PARAM_FECHA_DESDE,
                filtro.getFechaDesde() != null ? filtro.getFechaDesde().format(formatter)
                        : Constantes.VALOR_DEFECTO_ESPACIO);
        parametros.put(Constantes.PARAM_FECHA_HASTA,
                filtro.getFechaHasta() != null ? filtro.getFechaHasta().format(formatter)
                        : Constantes.VALOR_DEFECTO_ESPACIO);
        parametros.put(Constantes.PARAM_TIPO_SERVICIO, tipoServicioNombre);
        parametros.put(Constantes.PARAM_SERVICIO, servicioNombre);

        return parametros;
    }

    private ReporteConfiguracion obtenerConfiguracionPorEps(Integer epsId) {
        EpsEntity eps = epsRepository.findById(epsId).orElseThrow(() -> new EntityNotFoundException(
                String.format(Constantes.EPS_NO_ENCONTRADA_ID, epsId)));
        String codigoEps = eps.getCodigo().toUpperCase();

        if (Constantes.CODIGO_EPS_ALN_REPORTES.equalsIgnoreCase(codigoEps)) {
            return new ReporteConfiguracion(Constantes.LOGO_ALN,
                    Constantes.PLANTILLA_REPORTE_RESOLUCION_AVERIAS,
                    Constantes.ARCHIVO_REPORTE_RESOLUCION_AVERIAS_ALN);
        } else if (Constantes.CODIGO_EPS_SEDAPAR_REPORTES.equalsIgnoreCase(codigoEps)) {
            return new ReporteConfiguracion(Constantes.LOGO_SEDAPAR,
                    Constantes.PLANTILLA_REPORTE_RESOLUCION_AVERIAS,
                    Constantes.ARCHIVO_REPORTE_RESOLUCION_AVERIAS_SEDAPAR);
        } else {
            throw new ReportGenerationException(
                    String.format(Constantes.EPS_NO_SOPORTADA_REPORTE, codigoEps));
        }
    }

    // Reporte eficiencia cuadrilla
    public byte[] exportarReporteEficienciaCuadrillaPdf(ReporteDetalladoFiltroDTO filtro,
            String usuario) throws ReportGenerationException {
        EpsEntity eps = epsRepository.findById(filtro.getEpsId())
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format(Constantes.EPS_NO_ENCONTRADA_ID, filtro.getEpsId())));
        String codigoEps = eps.getCodigo().toUpperCase();

        Map<String, Object> parametros = prepararParametrosGenericos(filtro, usuario);
        ReporteConfiguracion config = determinarConfiguracionEficiencia(codigoEps, filtro);

        // Validación para cuando no hay data
        if (config == null || config.dataSource == null) {
            return null;
        }

        try (InputStream jasperInput =
                resourceLoader.getResource(config.plantillaPath).getInputStream()) {
            BufferedImage logo = cargarLogo(config.logoPath);
            parametros.put(Constantes.PARAM_LOGO, logo);
            JasperPrint jasperPrint =
                    JasperFillManager.fillReport(jasperInput, parametros, config.dataSource);
            return JasperExportManager.exportReportToPdf(jasperPrint);
        } catch (IOException | JRException e) {
            throw new ReportGenerationException(Constantes.ERROR_GENERAR_REPORTE + e.getMessage(),
                    e);
        }
    }

    public byte[] exportarReporteEficienciaCuadrillaExcel(ReporteDetalladoFiltroDTO filtro,
            String usuario) throws ReportGenerationException {
        EpsEntity eps = epsRepository.findById(filtro.getEpsId())
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format(Constantes.EPS_NO_ENCONTRADA_ID, filtro.getEpsId())));
        String codigoEps = eps.getCodigo().toUpperCase();

        Map<String, Object> parametros = prepararParametrosGenericos(filtro, usuario);
        ReporteConfiguracion config = determinarConfiguracionEficiencia(codigoEps, filtro);

        // Validación para cuando no hay data
        if (config == null || config.dataSource == null) {
            return null;
        }

        // Validación para cuando no hay data
        if (config == null || config.dataSource == null) {
            return null;
        }

        try (InputStream jasperInput =
                resourceLoader.getResource(config.plantillaPath).getInputStream();
                ByteArrayOutputStream xlsStream = new ByteArrayOutputStream()) {
            BufferedImage logo = cargarLogo(config.logoPath);
            parametros.put(Constantes.PARAM_LOGO, logo);
            JasperPrint jasperPrint =
                    JasperFillManager.fillReport(jasperInput, parametros, config.dataSource);
            JRXlsxExporter exporter = new JRXlsxExporter();
            exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
            exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(xlsStream));
            exporter.exportReport();
            return xlsStream.toByteArray();
        } catch (IOException | JRException e) {
            throw new ReportGenerationException(Constantes.ERROR_GENERAR_EXCEL + e.getMessage(), e);
        }
    }

    private Map<String, Object> prepararParametrosGenericos(ReporteDetalladoFiltroDTO filtro,
            String usuario) {
        Map<String, Object> parametros = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_REPORTE);

        String tipoServicioNombre = obtenerNombreTipoServicio(filtro.getTipoServicioId());
        String servicioNombre = obtenerNombreServicios(filtro.getServicios());

        parametros.put(Constantes.PARAM_USUARIO_REPORTE, usuario);
        parametros.put(Constantes.PARAM_FECHA_REPORTE,
                formatDate(new Date(), Constantes.FORMATO_FECHA_REPORTE));
        parametros.put(Constantes.PARAM_HORA_REPORTE,
                formatDate(new Date(), Constantes.FORMATO_HORA_REPORTE));
        parametros.put(Constantes.PARAM_FECHA_DESDE,
                filtro.getFechaDesde() != null ? filtro.getFechaDesde().format(formatter)
                        : Constantes.VALOR_DEFECTO_ESPACIO);
        parametros.put(Constantes.PARAM_FECHA_HASTA,
                filtro.getFechaHasta() != null ? filtro.getFechaHasta().format(formatter)
                        : Constantes.VALOR_DEFECTO_ESPACIO);
        parametros.put(Constantes.PARAM_TIPO_SERVICIO, tipoServicioNombre);
        parametros.put(Constantes.PARAM_SERVICIO, servicioNombre);
        parametros.put(Constantes.PARAM_ESTADO,
                filtro.getEstadoNombre() != null ? filtro.getEstadoNombre()
                        : Constantes.VALOR_DEFECTO_FINALIZADO);
        return parametros;
    }

    private ReporteConfiguracion determinarConfiguracionEficiencia(String codigoEps,
            ReporteDetalladoFiltroDTO filtro) {
        ajustarRangoTodoElDia(filtro);
        List<Integer> servicioIds = obtenerIdsServicios(filtro.getServicios());
        if (servicioIds == null || servicioIds.isEmpty()) {
            servicioIds = null;
        }
        if (Constantes.CODIGO_EPS_ALN_REPORTES.equalsIgnoreCase(codigoEps)) {
            List<EficienciaCuadrillaDetalleDTO> data = generarReporteEficienciaCuadrilla(filtro);
            if (data == null || data.isEmpty()) {
                return null;
            }
            return new ReporteConfiguracion(Constantes.LOGO_ALN,
                    Constantes.PLANTILLA_REPORTE_EFICIENCIA_CUADRILLA_ALN_JASPER, "",
                    new JRBeanCollectionDataSource(data));
        } else if (Constantes.CODIGO_EPS_SEDAPAR_REPORTES.equalsIgnoreCase(codigoEps)) {
            List<EficienciaCuadrillaDetalleDTO> lista =
                    jpaOrdenTrabajoRepository.obtenerEficienciaCuadrillas(filtro, servicioIds);
            if (lista == null || lista.isEmpty()) {
                return null;
            }
            List<EficienciaCuadrillaSedaparDTO> data =
                    lista.stream().map(dto -> mapearEficienciaSedaparDTO(dto, filtro))
                            .collect(Collectors.toList());
            return new ReporteConfiguracion(Constantes.LOGO_SEDAPAR,
                    Constantes.PLANTILLA_REPORTE_EFICIENCIA_CUADRILLA_SEDAPAR_JASPER, "",
                    new JRBeanCollectionDataSource(data));
        } else {
            throw new ReportGenerationException(
                    String.format(Constantes.EPS_NO_SOPORTADA_REPORTE, codigoEps));
        }
    }

    private EficienciaCuadrillaSedaparDTO mapearEficienciaSedaparDTO(
            EficienciaCuadrillaDetalleDTO dto, ReporteDetalladoFiltroDTO filtro) {
        LocalDateTime fechaLlegadaCampo = obtenerFechaLlegadaCampo(dto.getId());
        Long minutosDemora = calcularTiempoAtencionSegundos(dto.getFechaCreacion(), fechaLlegadaCampo);

        return new EficienciaCuadrillaSedaparDTO(safeString(dto.getNumeroOrden()),
                safeString(dto.getTipoServicio()), safeString(dto.getServicio()),
                safeString(rellenarCerosSiNull(dto.getNumeroConexion(), filtro.getEpsId(), "R01")),
                dto.getFechaCreacionOrd(), dto.getFechaCreacion(), fechaLlegadaCampo,
                safeString(dto.getEstadoOrdenTrabajoDescripcion()), minutosDemora);
    }

    private LocalDateTime obtenerFechaLlegadaCampo(Integer ordenId) {
        if (ordenId != null) {
            List<CuadrillaEventoResponseDTO> eventos =
                    jpaHistorialEventoOrdenTrabajoRepository.listarEventosPorOrdenTrabajo(ordenId);
            return eventos.stream()
                    .filter(e -> Constantes.EVENTO_LLEGADA_CAMPO
                            .equalsIgnoreCase(e.getNombreEvento()))
                    .map(CuadrillaEventoResponseDTO::getFechaCreacion).findFirst().orElse(null);
        }
        return null;
    }


    public List<EficienciaCuadrillaDetalleDTO> generarReporteEficienciaCuadrilla(
            ReporteDetalladoFiltroDTO filtro) {
        ajustarRangoTodoElDia(filtro);
        List<Integer> servicioIds = obtenerIdsServicios(filtro.getServicios());
        if (servicioIds == null || servicioIds.isEmpty()) {
            servicioIds = null;
        }
        List<EficienciaCuadrillaDetalleDTO> lista =
                jpaOrdenTrabajoRepository.obtenerEficienciaCuadrillas(filtro, servicioIds);
        return lista.stream().map(this::calcularMetricasEficiencia).collect(Collectors.toList());
    }

    private EficienciaCuadrillaDetalleDTO calcularMetricasEficiencia(
            EficienciaCuadrillaDetalleDTO dto) {
        dto.setReasignaciones(contarReasignaciones(dto.getId()));
        dto.setTiempoEnPausaMinutos(null); // Por ahora en blanco
        dto.setTiempoAtencionProgramadoMinutos(
                calcularTiempoAtencion(dto.getFechaProgramacion(), dto.getFechaFin()));
        dto.setTiempoAtencionEjecutadoMinutos(
                calcularTiempoAtencion(dto.getFechaInicio(), dto.getFechaFin()));
        dto.setIndicadorEficiencia(calcularIndicadorEficiencia(
                dto.getTiempoAtencionProgramadoMinutos(), dto.getTiempoAtencionEjecutadoMinutos()));
        return dto;
    }

    private int contarReasignaciones(Integer ordenId) {
        if (ordenId == null)
            return 0;

        List<HistorialEstadoOrdenResponseDTO> historial =
                jpaHistorialEstadoOrdentrabajo.findHistorialByOrdenTrabajoId(ordenId);

        long count = historial.stream().map(HistorialEstadoOrdenResponseDTO::getMotivo)
                .filter(m -> m != null && Constantes.MOTIVO_REASIGNADA.equalsIgnoreCase(m)).count();

        return Math.toIntExact(count);
    }

    private Double calcularIndicadorEficiencia(Long programado, Long ejecutado) {
        if (programado != null && ejecutado != null && ejecutado > 0) {
            return (programado.doubleValue() / ejecutado) * 100.0;
        }
        return 0.0;
    }
    private Long calcularTiempoAtencionSegundos(LocalDateTime inicio, LocalDateTime fin) {
    if (inicio != null && fin != null) {
        return Duration.between(inicio, fin).getSeconds();
    }
    return null;
}
    // Reporte alarmas gestionadas
    public byte[] exportarReporteAlarmasGestionadasPdf(ReporteDetalladoFiltroDTO filtro,
            String usuario) throws ReportGenerationException {

        EpsEntity eps = epsRepository.findById(filtro.getEpsId())
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format(Constantes.EPS_NO_ENCONTRADA_ID, filtro.getEpsId())));
        ajustarRangoTodoElDia(filtro);
        List<AlarmaGestionadaReporteDTO> data =
                jpaAlarmaEjecutadaCuadrillaRepository.consultaAlarmasOrdenTrabajoDetalle(filtro);

        if (data == null || data.isEmpty()) {
            return null;
        }

        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(data);
        Map<String, Object> parametros = prepararParametrosGenericos(filtro, usuario);
        ReporteConfiguracion config = determinarConfiguracionAlarmas(eps.getCodigo().toUpperCase());

        try (InputStream jasperInput =
                resourceLoader.getResource(config.plantillaPath).getInputStream()) {
            BufferedImage logo = cargarLogo(config.logoPath);
            parametros.put(Constantes.PARAM_LOGO, logo);
            JasperPrint jasperPrint =
                    JasperFillManager.fillReport(jasperInput, parametros, dataSource);
            return JasperExportManager.exportReportToPdf(jasperPrint);
        } catch (IOException | JRException e) {
            throw new ReportGenerationException(Constantes.ERROR_GENERAR_REPORTE + e.getMessage(),
                    e);
        }
    }

    public byte[] exportarReporteAlarmasGestionadasExcel(ReporteDetalladoFiltroDTO filtro,
            String usuario) throws ReportGenerationException {
        EpsEntity eps = epsRepository.findById(filtro.getEpsId())
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format(Constantes.EPS_NO_ENCONTRADA_ID, filtro.getEpsId())));
        ajustarRangoTodoElDia(filtro);
        List<AlarmaGestionadaReporteDTO> data =
                jpaAlarmaEjecutadaCuadrillaRepository.consultaAlarmasOrdenTrabajoDetalle(filtro);

        if (data == null || data.isEmpty()) {
            return null;
        }

        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(data);
        Map<String, Object> parametros = prepararParametrosGenericos(filtro, usuario);
        ReporteConfiguracion config = determinarConfiguracionAlarmas(eps.getCodigo().toUpperCase());

        try (InputStream jasperInput =
                resourceLoader.getResource(config.plantillaPath).getInputStream();
                ByteArrayOutputStream xlsStream = new ByteArrayOutputStream()) {
            BufferedImage logo = cargarLogo(config.logoPath);
            parametros.put(Constantes.PARAM_LOGO, logo);
            JasperPrint jasperPrint =
                    JasperFillManager.fillReport(jasperInput, parametros, dataSource);
            JRXlsxExporter exporter = new JRXlsxExporter();
            exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
            exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(xlsStream));
            exporter.exportReport();
            return xlsStream.toByteArray();
        } catch (IOException | JRException e) {
            throw new ReportGenerationException(Constantes.ERROR_GENERAR_EXCEL + e.getMessage(), e);
        }
    }

    private ReporteConfiguracion determinarConfiguracionAlarmas(String codigoEps) {
        if (Constantes.CODIGO_EPS_ALN_REPORTES.equalsIgnoreCase(codigoEps)) {
            return new ReporteConfiguracion(Constantes.LOGO_ALN,
                    Constantes.PLANTILLA_REPORTE_ALARMAS_GESTIONADAS, "");
        } else if (Constantes.CODIGO_EPS_SEDAPAR_REPORTES.equalsIgnoreCase(codigoEps)) {
            return new ReporteConfiguracion(Constantes.LOGO_SEDAPAR,
                    Constantes.PLANTILLA_REPORTE_ALARMAS_GESTIONADAS, "");
        } else {
            throw new ReportGenerationException(
                    String.format(Constantes.EPS_NO_SOPORTADA_REPORTE, codigoEps));
        }
    }

    // Reporte cierre de orden
    public byte[] exportarReporteCierreOrdenPdf(ReporteDetalladoFiltroDTO filtro, String usuario)
            throws ReportGenerationException {

        EpsEntity eps = epsRepository.findById(filtro.getEpsId())
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format(Constantes.EPS_NO_ENCONTRADA_ID, filtro.getEpsId())));
        List<ReporteCierreOrdenDTO> data = generarReporteCierreOrden(filtro);

        if (data == null || data.isEmpty()) {
            return null;
        }

        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(data);
        Map<String, Object> parametros = prepararParametrosGenericos(filtro, usuario);
        ReporteConfiguracion config = determinarConfiguracionCierre(eps.getCodigo().toUpperCase());

        try (InputStream jasperInput =
                resourceLoader.getResource(config.plantillaPath).getInputStream()) {
            BufferedImage logo = cargarLogo(config.logoPath);
            parametros.put(Constantes.PARAM_LOGO, logo);
            JasperPrint jasperPrint =
                    JasperFillManager.fillReport(jasperInput, parametros, dataSource);
            return JasperExportManager.exportReportToPdf(jasperPrint);
        } catch (IOException | JRException e) {
            throw new ReportGenerationException(Constantes.ERROR_GENERAR_REPORTE + e.getMessage(),
                    e);
        }
    }

    public byte[] exportarReporteCierreOrdenExcel(ReporteDetalladoFiltroDTO filtro, String usuario)
            throws ReportGenerationException {
        EpsEntity eps = epsRepository.findById(filtro.getEpsId())
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format(Constantes.EPS_NO_ENCONTRADA_ID, filtro.getEpsId())));
        List<ReporteCierreOrdenDTO> data = generarReporteCierreOrden(filtro);

        if (data == null || data.isEmpty()) {
            return null;
        }

        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(data);
        Map<String, Object> parametros = prepararParametrosGenericos(filtro, usuario);
        ReporteConfiguracion config = determinarConfiguracionCierre(eps.getCodigo().toUpperCase());

        try (InputStream jasperInput =
                resourceLoader.getResource(config.plantillaPath).getInputStream();
                ByteArrayOutputStream xlsStream = new ByteArrayOutputStream()) {
            BufferedImage logo = cargarLogo(config.logoPath);
            parametros.put(Constantes.PARAM_LOGO, logo);
            JasperPrint jasperPrint =
                    JasperFillManager.fillReport(jasperInput, parametros, dataSource);
            JRXlsxExporter exporter = new JRXlsxExporter();
            exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
            exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(xlsStream));
            exporter.exportReport();
            return xlsStream.toByteArray();
        } catch (IOException | JRException e) {
            throw new ReportGenerationException(Constantes.ERROR_GENERAR_EXCEL + e.getMessage(), e);
        }
    }

    private ReporteConfiguracion determinarConfiguracionCierre(String codigoEps) {
        if (Constantes.CODIGO_EPS_ALN_REPORTES.equalsIgnoreCase(codigoEps)) {
            return new ReporteConfiguracion(Constantes.LOGO_ALN,
                    Constantes.PLANTILLA_REPORTE_CIERRE_ORDEN, "");
        } else if (Constantes.CODIGO_EPS_SEDAPAR_REPORTES.equalsIgnoreCase(codigoEps)) {
            return new ReporteConfiguracion(Constantes.LOGO_SEDAPAR,
                    Constantes.PLANTILLA_REPORTE_CIERRE_ORDEN, "");
        } else {
            throw new ReportGenerationException(
                    String.format(Constantes.EPS_NO_SOPORTADA_REPORTE, codigoEps));
        }
    }

    public List<ReporteCierreOrdenDTO> generarReporteCierreOrden(ReporteDetalladoFiltroDTO filtro) {
        ajustarRangoTodoElDia(filtro); 
        List<Integer> servicioIds = obtenerIdsServicios(filtro.getServicios());
        if (servicioIds == null || servicioIds.isEmpty()) {
            servicioIds = null;
        }
        List<ReporteDetalladoDTO> lista =
                jpaOrdenTrabajoRepository.obtenerReporteDetallado(filtro, servicioIds);
        // Cambia el method reference por una lambda que pase el filtro
        return lista.stream().map(dto -> mapearReporteCierreDTO(dto, filtro))
                .collect(Collectors.toList());
    }

    private ReporteCierreOrdenDTO mapearReporteCierreDTO(ReporteDetalladoDTO dto,
            ReporteDetalladoFiltroDTO filtro) {
        String ordenCerrada = Constantes.ESTADO_ORDEN_CERRADO.equalsIgnoreCase(
                dto.getEstadoOrdenTrabajoDescripcion()) ? Constantes.VALOR_SI : Constantes.VALOR_NO;
        String numeroConexion =
                rellenarCerosSiNull(dto.getNumeroConexion(), filtro.getEpsId(), "R01");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return new ReporteCierreOrdenDTO(safeString(dto.getNumeroOrden()),
                safeString(numeroConexion), safeString(dto.getServicio()),
                dto.getFechaFinalizacion() != null ? dto.getFechaFinalizacion().format(formatter)
                        : "",
                safeString(dto.getCuadrillaDescripcion()),
                safeString(dto.getSupervisorDescripcion()), ordenCerrada,
                safeString(dto.getUsuarioModificaNombre()), safeString(dto.getComentarioCierre()));
    }

    // Informe valoración órdenes
    public byte[] generarInformeValoracionOrdenes(ReporteDetalladoFiltroDTO filtro)
            throws ReportGenerationException {
        List<ReporteValorOrdenDTO> valoraciones =
                jpaValorOrdenTrabajoRepository.obtenerValoracionesReporte(filtro);

        if (valoraciones == null || valoraciones.isEmpty()) {
            return null;
        }

        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(valoraciones);
        Map<String, Object> parametros = prepararParametrosValoracion(filtro);

        try (InputStream jasperInput =
                resourceLoader.getResource(Constantes.PLANTILLA_INFORME_VALORACION_ORDENES_JASPER)
                        .getInputStream()) {
            BufferedImage logo = cargarLogo(Constantes.LOGO_SEDAPAR);
            parametros.put(Constantes.PARAM_LOGO, logo);
            JasperPrint jasperPrint =
                    JasperFillManager.fillReport(jasperInput, parametros, dataSource);
            return JasperExportManager.exportReportToPdf(jasperPrint);
        } catch (IOException | JRException e) {
            throw new ReportGenerationException(Constantes.ERROR_GENERAR_REPORTE + e.getMessage(),
                    e);
        }
    }

    public byte[] exportarInformeValoracionOrdenesExcel(ReporteDetalladoFiltroDTO filtro)
            throws ReportGenerationException {
        List<ReporteValorOrdenDTO> valoraciones =
                jpaValorOrdenTrabajoRepository.obtenerValoracionesReporte(filtro);

        if (valoraciones == null || valoraciones.isEmpty()) {
            return null;
        }
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(valoraciones);
        Map<String, Object> parametros = prepararParametrosValoracion(filtro);

        try (InputStream jasperInput =
                resourceLoader.getResource(Constantes.PLANTILLA_INFORME_VALORACION_ORDENES_JASPER)
                        .getInputStream();
                ByteArrayOutputStream xlsStream = new ByteArrayOutputStream()) {
            BufferedImage logo = cargarLogo(Constantes.LOGO_SEDAPAR);
            parametros.put(Constantes.PARAM_LOGO, logo);
            JasperPrint jasperPrint =
                    JasperFillManager.fillReport(jasperInput, parametros, dataSource);
            JRXlsxExporter exporter = new JRXlsxExporter();
            exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
            exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(xlsStream));
            exporter.exportReport();
            return xlsStream.toByteArray();
        } catch (IOException | JRException e) {
            throw new ReportGenerationException(Constantes.ERROR_GENERAR_EXCEL + e.getMessage(), e);
        }
    }

    private Map<String, Object> prepararParametrosValoracion(ReporteDetalladoFiltroDTO filtro) {
        Map<String, Object> parametros = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_REPORTE);

        String tipoServicioNombre = obtenerNombreTipoServicio(filtro.getTipoServicioId());
        String servicioNombre = obtenerNombreServicios(filtro.getServicios());

        parametros.put(Constantes.PARAM_USUARIO_REPORTE, obtenerNombreUsuario());
        parametros.put(Constantes.PARAM_FECHA_REPORTE,
                formatDate(new Date(), Constantes.FORMATO_FECHA_REPORTE));
        parametros.put(Constantes.PARAM_HORA_REPORTE,
                formatDate(new Date(), Constantes.FORMATO_HORA_REPORTE));
        parametros.put(Constantes.PARAM_FECHA_DESDE,
                filtro.getFechaDesde() != null ? filtro.getFechaDesde().format(formatter)
                        : Constantes.VALOR_DEFECTO_ESPACIO);
        parametros.put(Constantes.PARAM_FECHA_HASTA,
                filtro.getFechaHasta() != null ? filtro.getFechaHasta().format(formatter)
                        : Constantes.VALOR_DEFECTO_ESPACIO);
        parametros.put(Constantes.PARAM_TIPO_SERVICIO, tipoServicioNombre);
        parametros.put(Constantes.PARAM_SERVICIO, servicioNombre);
        return parametros;
    }

    // Reporte trabajos cancelados
    public List<ReporteTrabajoCanceladoDTO> generarReporteTrabajosCancelados(
            ReporteTrabajoRequestDTO filtro) {
        ajustarRangoTodoElDia(filtro);
        List<Integer> servicioIds = obtenerIdsServicios(filtro.getServicios());
        if (servicioIds == null || servicioIds.isEmpty()) {
            servicioIds = null;
        }
        List<ReporteTrabajoCanceladoDTO> resultadoBase =
                jpaOrdenTrabajoRepository.obtenerReporteTrabajosCancelados(filtro, servicioIds);

        return resultadoBase.stream().map(dto -> {
            Long tiempoHastaCancelacion = null;
            if (dto.getFechaGeneracion() != null && dto.getFechaCancelacion() != null) {
                tiempoHastaCancelacion = Duration
                        .between(dto.getFechaGeneracion(), dto.getFechaCancelacion()).toMinutes();
            }
            return new ReporteTrabajoCanceladoDTO(dto.getNumeroOrden(), dto.getCuadrilla(),
                    dto.getResponsableCuadrilla(), dto.getMotivoCancelacion(),
                    dto.getFechaGeneracion(), dto.getFechaCancelacion(), tiempoHastaCancelacion,
                    rellenarCerosSiNull(dto.getConexion(), filtro.getEpsId(),
                            Constantes.FORMATO_CEROS_CONEXION),
                    dto.getCliente(), dto.getDireccion(), dto.getDetalle());
        }).collect(Collectors.toList());
    }

    public byte[] exportarReporteTrabajosCanceladosPdf(List<ReporteTrabajoCanceladoDTO> data,
            ReporteTrabajoRequestDTO filtro, String usuario) throws ReportGenerationException {
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(data);
        Map<String, Object> parametros = prepararParametrosCancelados(filtro, usuario);
        ReporteConfiguracion config = determinarConfiguracionCancelados(filtro.getEpsId());

        try (InputStream jasperInput =
                resourceLoader.getResource(config.plantillaPath).getInputStream()) {
            BufferedImage logo = cargarLogo(config.logoPath);
            parametros.put(Constantes.PARAM_LOGO, logo);
            JasperPrint jasperPrint =
                    JasperFillManager.fillReport(jasperInput, parametros, dataSource);
            return JasperExportManager.exportReportToPdf(jasperPrint);
        } catch (IOException | JRException e) {
            throw new ReportGenerationException(Constantes.ERROR_GENERAR_REPORTE + e.getMessage(),
                    e);
        }
    }

    public byte[] exportarReporteTrabajosCanceladosExcel(List<ReporteTrabajoCanceladoDTO> data,
            ReporteTrabajoRequestDTO filtro, String usuario) throws ReportGenerationException {
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(data);
        Map<String, Object> parametros = prepararParametrosCancelados(filtro, usuario);
        ReporteConfiguracion config = determinarConfiguracionCancelados(filtro.getEpsId());

        try (InputStream jasperInput =
                resourceLoader.getResource(config.plantillaPath).getInputStream();
                ByteArrayOutputStream xlsStream = new ByteArrayOutputStream()) {
            BufferedImage logo = cargarLogo(config.logoPath);
            parametros.put(Constantes.PARAM_LOGO, logo);
            JasperPrint jasperPrint =
                    JasperFillManager.fillReport(jasperInput, parametros, dataSource);
            JRXlsxExporter exporter = new JRXlsxExporter();
            exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
            exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(xlsStream));
            exporter.exportReport();
            return xlsStream.toByteArray();
        } catch (IOException | JRException e) {
            throw new ReportGenerationException(Constantes.ERROR_GENERAR_EXCEL + e.getMessage(), e);
        }
    }

    private Map<String, Object> prepararParametrosCancelados(ReporteTrabajoRequestDTO filtro,
            String usuario) {
        Map<String, Object> parametros = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_REPORTE);

        String tipoServicioNombre = obtenerNombreTipoServicio(filtro.getTipoServicioId());
        String servicioNombre = obtenerNombreServicios(filtro.getServicios());

        parametros.put(Constantes.PARAM_USUARIO_REPORTE, usuario);
        parametros.put(Constantes.PARAM_FECHA_REPORTE,
                formatDate(new Date(), Constantes.FORMATO_FECHA_REPORTE));
        parametros.put(Constantes.PARAM_HORA_REPORTE,
                formatDate(new Date(), Constantes.FORMATO_HORA_REPORTE));
        parametros.put(Constantes.PARAM_TIPO_SERVICIO, tipoServicioNombre);
        parametros.put(Constantes.PARAM_SERVICIO, servicioNombre);
        parametros.put(Constantes.PARAM_FECHA_DESDE,
                filtro.getFechaDesde() != null ? filtro.getFechaDesde().format(formatter)
                        : Constantes.VALOR_DEFECTO_ESPACIO);
        parametros.put(Constantes.PARAM_FECHA_HASTA,
                filtro.getFechaHasta() != null ? filtro.getFechaHasta().format(formatter)
                        : Constantes.VALOR_DEFECTO_ESPACIO);

        return parametros;
    }

    private ReporteConfiguracion determinarConfiguracionCancelados(Integer epsId) {
        EpsEntity eps = epsRepository.findById(epsId).orElseThrow(() -> new EntityNotFoundException(
                String.format(Constantes.EPS_NO_ENCONTRADA_ID, epsId)));
        String codigoEps = eps.getCodigo().toUpperCase();

        if (Constantes.CODIGO_EPS_SEDAPAR_REPORTES.equalsIgnoreCase(codigoEps)) {
            return new ReporteConfiguracion(Constantes.LOGO_SEDAPAR,
                    Constantes.PLANTILLA_REPORTE_ORDENES_TRABAJOS_CANCELADOS_JASPER, "");
        } else if (Constantes.CODIGO_EPS_ALN_REPORTES.equalsIgnoreCase(codigoEps)) {
            return new ReporteConfiguracion(Constantes.LOGO_ALN,
                    Constantes.PLANTILLA_REPORTE_ORDENES_TRABAJOS_CANCELADOS_JASPER, "");
        } else {
            throw new ReportGenerationException(
                    String.format(Constantes.EPS_NO_SOPORTADA_REPORTE, codigoEps));
        }
    }

    // Reporte tiempo atención
    public List<TiempoAtencionOrdenDTO> generarReporteTiempoAtencion(
            ReporteTrabajoRequestDTO filtro) {
        ajustarRangoTodoElDia(filtro);
        List<Integer> servicioIds = obtenerIdsServicios(filtro.getServicios());
        if (servicioIds == null || servicioIds.isEmpty()) {
            servicioIds = null;
        }
        List<TiempoAtencionOrdenDTO> resultadoBase =
                jpaOrdenTrabajoRepository.obtenerReporteTrabajosTiempoAtencion(filtro, servicioIds);

        return resultadoBase.stream().map(dto -> {
            Long tiempoAtencion = null;
            if (dto.getFechaGenera() != null && dto.getFechaHorCier() != null) {
                tiempoAtencion =
                        Duration.between(dto.getFechaGenera(), dto.getFechaHorCier()).toMinutes();
            }
            return new TiempoAtencionOrdenDTO(dto.getNumeroOrden(), dto.getCuadrilla(),
                    dto.getResponsableCuadrilla(), dto.getServicioLista(), dto.getFechaGenera(),
                    dto.getFechaAsigna(), dto.getNumeroReasignaciones(), dto.getFechaReasigna(),
                    dto.getFechaHorCier(), tiempoAtencion);
        }).collect(Collectors.toList());
    }

    public byte[] exportarReporteTrabajosTiempoAtencionPdf(List<TiempoAtencionOrdenDTO> data,
            ReporteTrabajoRequestDTO filtro, String usuario) throws ReportGenerationException {
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(data);
        Map<String, Object> parametros = prepararParametrosCancelados(filtro, usuario);
        ReporteConfiguracion config = determinarConfiguracionTiempoAtencion(filtro.getEpsId());

        try (InputStream jasperInput =
                resourceLoader.getResource(config.plantillaPath).getInputStream()) {
            BufferedImage logo = cargarLogo(config.logoPath);
            parametros.put(Constantes.PARAM_LOGO, logo);
            JasperPrint jasperPrint =
                    JasperFillManager.fillReport(jasperInput, parametros, dataSource);
            return JasperExportManager.exportReportToPdf(jasperPrint);
        } catch (IOException | JRException e) {
            throw new ReportGenerationException(Constantes.ERROR_GENERAR_REPORTE + e.getMessage(),
                    e);
        }
    }

    public byte[] exportarReporteTrabajosTiempoAtencionExcel(List<TiempoAtencionOrdenDTO> data,
            ReporteTrabajoRequestDTO filtro, String usuario) throws ReportGenerationException {
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(data);
        Map<String, Object> parametros = prepararParametrosCancelados(filtro, usuario);
        ReporteConfiguracion config = determinarConfiguracionTiempoAtencion(filtro.getEpsId());

        try (InputStream jasperInput =
                resourceLoader.getResource(config.plantillaPath).getInputStream();
                ByteArrayOutputStream xlsStream = new ByteArrayOutputStream()) {
            BufferedImage logo = cargarLogo(config.logoPath);
            parametros.put(Constantes.PARAM_LOGO, logo);
            JasperPrint jasperPrint =
                    JasperFillManager.fillReport(jasperInput, parametros, dataSource);
            JRXlsxExporter exporter = new JRXlsxExporter();
            exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
            exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(xlsStream));
            exporter.exportReport();
            return xlsStream.toByteArray();
        } catch (IOException | JRException e) {
            throw new ReportGenerationException(Constantes.ERROR_GENERAR_EXCEL + e.getMessage(), e);
        }
    }

    private ReporteConfiguracion determinarConfiguracionTiempoAtencion(Integer epsId) {
        EpsEntity eps = epsRepository.findById(epsId).orElseThrow(() -> new EntityNotFoundException(
                String.format(Constantes.EPS_NO_ENCONTRADA_ID, epsId)));
        String codigoEps = eps.getCodigo().toUpperCase();

        if (Constantes.CODIGO_EPS_SEDAPAR_REPORTES.equalsIgnoreCase(codigoEps)) {
            return new ReporteConfiguracion(Constantes.LOGO_SEDAPAR,
                    Constantes.PLANTILLA_REPORTE_TRABAJOS_TIEMPO_ATENCION_JASPER, "");
        } else if (Constantes.CODIGO_EPS_ALN_REPORTES.equalsIgnoreCase(codigoEps)) {
            return new ReporteConfiguracion(Constantes.LOGO_ALN,
                    Constantes.PLANTILLA_REPORTE_TRABAJOS_TIEMPO_ATENCION_JASPER, "");
        } else {
            throw new ReportGenerationException(
                    String.format(Constantes.EPS_NO_SOPORTADA_REPORTE, codigoEps));
        }
    }

    // Reporte traslado de unidad
    public List<ReporteTrasladoUnidadDTO> generarReporteTiempoTrasladoUnidad(
            ReporteTrabajoRequestDTO filtro) {
        ajustarRangoTodoElDia(filtro);
        List<Integer> servicioIds = obtenerIdsServicios(filtro.getServicios());
        if (servicioIds == null || servicioIds.isEmpty()) {
            servicioIds = null;
        }
        List<ReporteTrasladoUnidadDTO> resultadoBase =
                jpaOrdenTrabajoRepository.obtenerReporteTrasladoUnidad(filtro, servicioIds);

        return resultadoBase.stream().map(dto -> {
            Long tiempoTraslado = null;
            if (dto.getFechaAsignacionRaw() != null && dto.getFechaHoraCierreRaw() != null) {
                tiempoTraslado =
                        Duration.between(dto.getFechaAsignacionRaw(), dto.getFechaHoraCierreRaw())
                                .toMinutes();
            }
            return new ReporteTrasladoUnidadDTO(dto.getNumeroOrden(), dto.getFechaGeneracionRaw(),
                    rellenarCerosSiNull(dto.getNroConexion(), filtro.getEpsId(),
                            Constantes.FORMATO_CEROS_CONEXION),
                    dto.getServicioLista(), dto.getCuadrilla(), dto.getTipoCuadrilla(),
                    dto.getTipoMovilidad(), dto.getFechaAsignacionRaw(),
                    dto.getFechaHoraCierreRaw(), tiempoTraslado, dto.getMapaTraslado());
        }).collect(Collectors.toList());
    }

    public byte[] exportarReporteTrasladoUnidadesPdf(List<ReporteTrasladoUnidadDTO> data,
            ReporteTrabajoRequestDTO filtro, String usuario) throws ReportGenerationException {
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(data);
        Map<String, Object> parametros = prepararParametrosCancelados(filtro, usuario);
        ReporteConfiguracion config = determinarConfiguracionTrasladoUnidad(filtro.getEpsId());

        try (InputStream jasperInput =
                resourceLoader.getResource(config.plantillaPath).getInputStream()) {
            BufferedImage logo = cargarLogo(config.logoPath);
            parametros.put(Constantes.PARAM_LOGO, logo);
            JasperPrint jasperPrint =
                    JasperFillManager.fillReport(jasperInput, parametros, dataSource);
            return JasperExportManager.exportReportToPdf(jasperPrint);
        } catch (IOException | JRException e) {
            throw new ReportGenerationException(Constantes.ERROR_GENERAR_REPORTE + e.getMessage(),
                    e);
        }
    }

    public byte[] exportarReporteTrasladoUnidadesExcel(List<ReporteTrasladoUnidadDTO> data,
            ReporteTrabajoRequestDTO filtro, String usuario) throws ReportGenerationException {
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(data);
        Map<String, Object> parametros = prepararParametrosCancelados(filtro, usuario);
        ReporteConfiguracion config = determinarConfiguracionTrasladoUnidad(filtro.getEpsId());

        try (InputStream jasperInput =
                resourceLoader.getResource(config.plantillaPath).getInputStream();
                ByteArrayOutputStream xlsStream = new ByteArrayOutputStream()) {
            BufferedImage logo = cargarLogo(config.logoPath);
            parametros.put(Constantes.PARAM_LOGO, logo);
            JasperPrint jasperPrint =
                    JasperFillManager.fillReport(jasperInput, parametros, dataSource);
            JRXlsxExporter exporter = new JRXlsxExporter();
            exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
            exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(xlsStream));
            exporter.exportReport();
            return xlsStream.toByteArray();
        } catch (IOException | JRException e) {
            throw new ReportGenerationException(Constantes.ERROR_GENERAR_EXCEL + e.getMessage(), e);
        }
    }

    public byte[] exportarReporteValoracionPeriodosPdf(ReporteValoracionPeriodosDTO filtro)
            throws ReportGenerationException {
        ajustarRangoTodoElDia(filtro);        
        List<ReporteValorOrdenPeriodoDTO> finalData = new ArrayList<>();

        switch (filtro.getPeriodoValor()) {
            case Constantes.QUINCENAL:
                finalData.addAll(
                        generarDataPorPeriodo(filtro, Constantes.QUINCENAL, ChronoUnit.DAYS, 15));
                break;

            case Constantes.MENSUAL:
                finalData.addAll(
                        generarDataPorPeriodo(filtro, Constantes.MENSUAL, ChronoUnit.MONTHS, 1));
                break;

            case Constantes.TRIMESTRAL:
                finalData.addAll(
                        generarDataPorPeriodo(filtro, Constantes.TRIMESTRAL, ChronoUnit.MONTHS, 3));
                break;

            case Constantes.SEMESTRAL:
                finalData.addAll(
                        generarDataPorPeriodo(filtro, Constantes.SEMESTRAL, ChronoUnit.MONTHS, 6));
                break;

            case Constantes.ANUAL:
                finalData.addAll(
                        generarDataPorPeriodo(filtro, Constantes.ANUAL, ChronoUnit.YEARS, 1));
                 break;
            default:
                throw new ReportGenerationException(Constantes.ERROR_GENERAR_REPORTE);
        }
        if (finalData.isEmpty()) {
            return null;
        }
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(finalData);

        String usuario = JwtAuthenticatedUser.getUsername();
        Map<String, Object> parametros = prepararParametrosValoracionPeriodos(filtro, usuario);

        List<PieChartDataDTO> pieData = generarDatosPieChart(filtro);
        JRBeanCollectionDataSource pieDataSource = new JRBeanCollectionDataSource(pieData);
        parametros.put("PIE_DATA_SOURCE", pieDataSource);

        ReporteConfiguracion config = determinarConfiguracionValoracionPeriodos(filtro.getEpsId());

        try (InputStream jasperInput =
                resourceLoader.getResource(config.plantillaPath).getInputStream()) {
            BufferedImage logo = cargarLogo(config.logoPath);
            parametros.put(Constantes.PARAM_LOGO, logo);

            JasperPrint jasperPrint =
                    JasperFillManager.fillReport(jasperInput, parametros, dataSource);
            return JasperExportManager.exportReportToPdf(jasperPrint);

        } catch (IOException | JRException e) {
            throw new ReportGenerationException(Constantes.ERROR_GENERAR_REPORTE + e.getMessage(),
                    e);
        }
    }

    public byte[] exportarReporteValoracionPeriodosExcel(ReporteValoracionPeriodosDTO filtro)
            throws ReportGenerationException {
        ajustarRangoTodoElDia(filtro);
        List<ReporteValorOrdenPeriodoDTO> finalData = new ArrayList<>();

        switch (filtro.getPeriodoValor()) {
            case Constantes.QUINCENAL:
                finalData.addAll(
                        generarDataPorPeriodo(filtro, Constantes.QUINCENAL, ChronoUnit.DAYS, 15));
                break;

            case Constantes.MENSUAL:
                finalData.addAll(
                        generarDataPorPeriodo(filtro, Constantes.MENSUAL, ChronoUnit.MONTHS, 1));
                break;

            case Constantes.TRIMESTRAL:
                finalData.addAll(
                        generarDataPorPeriodo(filtro, Constantes.TRIMESTRAL, ChronoUnit.MONTHS, 3));
                break;

            case Constantes.SEMESTRAL:
                finalData.addAll(
                        generarDataPorPeriodo(filtro, Constantes.SEMESTRAL, ChronoUnit.MONTHS, 6));
                break;

            case Constantes.ANUAL:
                finalData.addAll(
                        generarDataPorPeriodo(filtro, Constantes.ANUAL, ChronoUnit.YEARS, 1));
                 break;
            default:
                throw new ReportGenerationException(Constantes.ERROR_GENERAR_REPORTE);

        }

        if(finalData.isEmpty()){
            return null;
        }

        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(finalData);

        String usuario = JwtAuthenticatedUser.getUsername();
        Map<String, Object> parametros = prepararParametrosValoracionPeriodos(filtro, usuario);
        ReporteConfiguracion config = determinarConfiguracionValoracionPeriodos(filtro.getEpsId());

        try (InputStream jasperInput =
                resourceLoader.getResource(config.plantillaPath).getInputStream();
                ByteArrayOutputStream xlsStream = new ByteArrayOutputStream()) {
            BufferedImage logo = cargarLogo(config.logoPath);
            parametros.put(Constantes.PARAM_LOGO, logo);

            List<PieChartDataDTO> pieData = generarDatosPieChart(filtro);
            JRBeanCollectionDataSource pieDataSource = new JRBeanCollectionDataSource(pieData);
            parametros.put("PIE_DATA_SOURCE", pieDataSource);

            JasperPrint jasperPrint =
                    JasperFillManager.fillReport(jasperInput, parametros, dataSource);

            JRXlsxExporter exporter = new JRXlsxExporter();
            exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
            exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(xlsStream));
            exporter.exportReport();
            return xlsStream.toByteArray();

        } catch (IOException | JRException e) {
            throw new ReportGenerationException(Constantes.ERROR_GENERAR_REPORTE + e.getMessage(),
                    e);
        }
    }

    private List<ReporteValorOrdenPeriodoDTO> generarDataPorPeriodo(
            ReporteValoracionPeriodosDTO filtro, String categoria, ChronoUnit unidad,
            int cantidad) {

        List<ReporteValorOrdenPeriodoDTO> result = new ArrayList<>();
        LocalDateTime fechaInicial = inicioDelDia(filtro.getFechaDesde());
        LocalDateTime fechaFinGlobal = finDelDia(filtro.getFechaHasta());
        AtomicInteger contador = new AtomicInteger(1);

        if (Constantes.QUINCENAL.equals(categoria)) {
            result.addAll(
                    procesarQuincenal(filtro, categoria, fechaInicial, fechaFinGlobal, contador));
        } else {
            result.addAll(procesarPeriodosGenericos(filtro, categoria, unidad, cantidad,
                    fechaInicial, fechaFinGlobal, contador));
        }

        return result;
    }

    private List<ReporteValorOrdenPeriodoDTO> procesarQuincenal(ReporteValoracionPeriodosDTO filtro,
            String categoria, LocalDateTime fechaInicial, LocalDateTime fechaFinGlobal,
            AtomicInteger contador) {

        List<ReporteValorOrdenPeriodoDTO> result = new ArrayList<>();
        LocalDateTime currentStart = fechaInicial;
        LocalDate currentMonth = currentStart.toLocalDate();

        while (currentStart.isBefore(fechaFinGlobal)) {
            // Primera quincena (1..15)
            if (currentStart.getDayOfMonth() <= 15) {
                LocalDateTime quincenaFin = finDeQuincena(currentStart);
                if (quincenaFin.isAfter(fechaFinGlobal))
                    quincenaFin = fechaFinGlobal;

                generarDataSubPeriodo(filtro, categoria, currentStart, quincenaFin, contador)
                        .ifPresent(result::add);
            }

            // Avanzar a la segunda quincena: 16..finMes
            currentStart = currentMonth.withDayOfMonth(16).atStartOfDay();

            if (currentStart.isBefore(fechaFinGlobal)) {
                LocalDateTime quincenaFin = finDeMes(currentMonth);
                if (quincenaFin.isAfter(fechaFinGlobal))
                    quincenaFin = fechaFinGlobal;

                generarDataSubPeriodo(filtro, categoria, currentStart, quincenaFin, contador)
                        .ifPresent(result::add);

                // Avanzar al siguiente mes
                currentMonth = currentMonth.plusMonths(1);
                currentStart = currentMonth.withDayOfMonth(1).atStartOfDay();
            } else {
                break;
            }
        }

        return result;
    }

    private List<ReporteValorOrdenPeriodoDTO> procesarPeriodosGenericos(
            ReporteValoracionPeriodosDTO filtro, String categoria, ChronoUnit unidad, int cantidad,
            LocalDateTime fechaInicial, LocalDateTime fechaFinGlobal, AtomicInteger contador) {

        List<ReporteValorOrdenPeriodoDTO> result = new ArrayList<>();
        LocalDateTime inicio = fechaInicial;
        LocalDateTime fin = inicio.plus(cantidad, unidad);

        while (inicio.isBefore(fechaFinGlobal)) {
            if (fin.isAfter(fechaFinGlobal))
                fin = fechaFinGlobal;

            generarDataSubPeriodo(filtro, categoria, inicio, fin, contador).ifPresent(result::add);

            inicio = fin;
            fin = inicio.plus(cantidad, unidad);
        }
        return result;
    }

    private Optional<ReporteValorOrdenPeriodoDTO> generarDataSubPeriodo(
            ReporteValoracionPeriodosDTO filtro, String categoria, LocalDateTime inicio,
            LocalDateTime fin, AtomicInteger contador) {

        ReporteTrabajoRequestDTO subFiltro = new ReporteTrabajoRequestDTO();
        subFiltro.setFechaDesde(inicio);
        subFiltro.setFechaHasta(fin);
        subFiltro.setEpsId(filtro.getEpsId());

        ReporteValorOrdenPeriodoDTO data =
                jpaValorOrdenTrabajoRepository.obtenerValoracionesPeriodosReporte(subFiltro);

        Optional<ReporteValorOrdenPeriodoDTO> resultado = Optional.empty(); // Valor por defecto

        if (data != null && data.getNumOrdenes() != null && data.getNumOrdenes() > 0) {
            data.setCategoria(asignarCategoria(categoria));
            data.setCategoriaDescripcion(asignarCategoriaDescripcion(categoria));

            // Asignamos el período al mismo, sin necesidad campos adicionales en el DTO
            data.setPeriodo(formatearPeriodo(categoria, inicio, fin, contador.getAndIncrement()));

            resultado = Optional.of(data); // Asignamos el valor exitoso
        }

        return resultado; // Único return
    }

    /* Utilitarios de fecha */
    private LocalDateTime inicioDelDia(LocalDateTime fecha) {
        return fecha.withHour(0).withMinute(0).withSecond(0).withNano(0);
    }

    private LocalDateTime finDelDia(LocalDateTime fecha) {
        return fecha.withHour(23).withMinute(59).withSecond(59).withNano(999_999_999);
    }

    private LocalDateTime finDeQuincena(LocalDateTime fecha) {
        return fecha.withDayOfMonth(15).withHour(23).withMinute(59).withSecond(59)
                .withNano(999_999_999);
    }

    private LocalDateTime finDeMes(LocalDate fecha) {
        return fecha.withDayOfMonth(fecha.lengthOfMonth()).atTime(LocalTime.MAX);
    }

    private String asignarCategoria(String categoria) {
        switch (categoria) {
            case Constantes.QUINCENAL:
                return Constantes.QUINCENAL_COMPLETO;
            case Constantes.MENSUAL:
                return Constantes.MENSUAL_COMPLETO;
            case Constantes.TRIMESTRAL:
                return Constantes.TRIMESTRAL_COMPLETO;
            case Constantes.SEMESTRAL:
                return Constantes.SEMESTRAL_COMPLETO;
            case Constantes.ANUAL:
                return Constantes.ANUAL_COMPLETO;
            default:
                return "";
        }
    }

    private String asignarCategoriaDescripcion(String categoria) {
        switch (categoria) {
            case Constantes.QUINCENAL:
                return "Periodo";
            case Constantes.MENSUAL:
                return "Mes / Año";
            case Constantes.TRIMESTRAL:
                return "Trimestre";
            case Constantes.SEMESTRAL:
                return "Semestre";
            case Constantes.ANUAL:
                return "Año";
            default:
                return "";
        }
    }

    private List<PieChartDataDTO> generarDatosPieChart(ReporteValoracionPeriodosDTO filtro) {
        ReporteTrabajoRequestDTO subFiltro = new ReporteTrabajoRequestDTO();
        subFiltro.setFechaDesde(filtro.getFechaDesde());
        subFiltro.setFechaHasta(filtro.getFechaHasta());
        subFiltro.setEpsId(filtro.getEpsId());

        CostosBreakdownDTO sums =
                jpaValorOrdenTrabajoRepository.obtenerSumaCostosBreakdown(subFiltro);

        List<PieChartDataDTO> pieData = new ArrayList<>();

        pieData.add(new PieChartDataDTO(
                "Recursos Humanos                        S/." + sums.getSumaRH(),
                sums.getSumaRH()));
        pieData.add(new PieChartDataDTO(
                "Maquinarias                                    S/." + sums.getSumaRQ(),
                sums.getSumaRQ()));
        pieData.add(new PieChartDataDTO(
                "Materiales                                       S/." + sums.getSumaMT(),
                sums.getSumaMT()));

        pieData.removeIf(data -> data.getValue() == 0.0);

        return pieData;
    }

    private String formatearPeriodo(String categoria, LocalDateTime inicio, LocalDateTime fin,
            int contador) {
        Locale localeEspanol = Locale.of("es", "ES");
        switch (categoria) {
            case Constantes.QUINCENAL:
                return inicio.format(DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_DIA_MES))
                        + "-"
                        + fin.format(DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_DIA_MES));
            case Constantes.MENSUAL:
                return inicio.getMonth().getDisplayName(TextStyle.FULL, localeEspanol) + " "
                        + inicio.getYear();
            case Constantes.TRIMESTRAL:
                return "T" + contador + " " + inicio.getYear() + "("
                        + inicio.getMonth().getDisplayName(TextStyle.SHORT, localeEspanol)
                        + "-" + fin.getMonth().getDisplayName(TextStyle.SHORT, localeEspanol)
                        + ")";
            case Constantes.SEMESTRAL:
                return "S" + contador + " " + inicio.getYear() + "("
                        + inicio.getMonth().getDisplayName(TextStyle.SHORT, localeEspanol)
                        + "-" + fin.getMonth().getDisplayName(TextStyle.SHORT, localeEspanol)
                        + ")";
            case Constantes.ANUAL:
                return String.valueOf(inicio.getYear());
            default:
                return "";
        }
    }

    private Map<String, Object> prepararParametrosValoracionPeriodos(
            ReporteValoracionPeriodosDTO filtro, String usuario) {
        Map<String, Object> parametros = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_REPORTE);

        parametros.put(Constantes.PARAM_USUARIO_REPORTE, usuario);
        parametros.put(Constantes.PARAM_FECHA_REPORTE,
                formatDate(new Date(), Constantes.FORMATO_FECHA_REPORTE));
        parametros.put(Constantes.PARAM_HORA_REPORTE,
                formatDate(new Date(), Constantes.FORMATO_HORA_REPORTE));
        parametros.put(Constantes.PARAM_FECHA_DESDE,
                filtro.getFechaDesde() != null ? filtro.getFechaDesde().format(formatter)
                        : Constantes.VALOR_DEFECTO_ESPACIO);
        parametros.put(Constantes.PARAM_FECHA_HASTA,
                filtro.getFechaHasta() != null ? filtro.getFechaHasta().format(formatter)
                        : Constantes.VALOR_DEFECTO_ESPACIO);

        return parametros;
    }

    private ReporteConfiguracion determinarConfiguracionValoracionPeriodos(Integer epsId) {
        EpsEntity eps = epsRepository.findById(epsId).orElseThrow(() -> new EntityNotFoundException(
                String.format(Constantes.EPS_NO_ENCONTRADA_ID, epsId)));
        String codigoEps = eps.getCodigo().toUpperCase();

        if (Constantes.CODIGO_EPS_SEDAPAR_REPORTES.equalsIgnoreCase(codigoEps)) {
            return new ReporteConfiguracion(Constantes.LOGO_SEDAPAR,
                    Constantes.PLANTILLA_REPORTE_VALOR_ORDENES_PERIODOS, "");
        } else if (Constantes.CODIGO_EPS_ALN_REPORTES.equalsIgnoreCase(codigoEps)) {
            return new ReporteConfiguracion(Constantes.LOGO_ALN,
                    Constantes.PLANTILLA_REPORTE_VALOR_ORDENES_PERIODOS, "");
        } else {
            throw new ReportGenerationException(
                    String.format(Constantes.EPS_NO_SOPORTADA_REPORTE, codigoEps));
        }
    }

    private ReporteConfiguracion determinarConfiguracionTrasladoUnidad(Integer epsId) {
        EpsEntity eps = epsRepository.findById(epsId).orElseThrow(() -> new EntityNotFoundException(
                String.format(Constantes.EPS_NO_ENCONTRADA_ID, epsId)));
        String codigoEps = eps.getCodigo().toUpperCase();

        if (Constantes.CODIGO_EPS_SEDAPAR_REPORTES.equalsIgnoreCase(codigoEps)) {
            return new ReporteConfiguracion(Constantes.LOGO_SEDAPAR,
                    Constantes.PLANTILLA_REPORTE_TRASLADO_UNIDADES_JASPER, "");
        } else if (Constantes.CODIGO_EPS_ALN_REPORTES.equalsIgnoreCase(codigoEps)) {
            return new ReporteConfiguracion(Constantes.LOGO_ALN,
                    Constantes.PLANTILLA_REPORTE_TRASLADO_UNIDADES_JASPER, "");
        } else {
            throw new ReportGenerationException(
                    String.format(Constantes.EPS_NO_SOPORTADA_REPORTE, codigoEps));
        }
    }

    // Reporte Ordenes Pendientes por Turno
    public byte[] exportarReporteOrdenesPendientesTurnoPdf(ReporteDetalladoFiltroDTO filtro,
            String usuario) throws Exception {

        EpsEntity eps = epsRepository.findById(filtro.getEpsId())
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format(Constantes.EPS_NO_ENCONTRADA_ID, filtro.getEpsId())));
        List<ReporteOrdenesPendientesTurnoDTO> data = generarReporteOrdenesPendientesTurno(filtro);

        if (data == null || data.isEmpty()) {
            return null;
        }

        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(data);
        Map<String, Object> parametros = prepararParametrosGenericos(filtro, usuario);
        ReporteConfiguracion config =
                determinarConfiguracionPendientes(eps.getCodigo().toUpperCase());

        try (InputStream jasperInput =
                resourceLoader.getResource(config.plantillaPath).getInputStream()) {
            BufferedImage logo = cargarLogo(config.logoPath);
            parametros.put(Constantes.PARAM_LOGO, logo);
            JasperPrint jasperPrint =
                    JasperFillManager.fillReport(jasperInput, parametros, dataSource);
            return JasperExportManager.exportReportToPdf(jasperPrint);
        } catch (IOException | JRException e) {
            throw new ReportGenerationException(Constantes.ERROR_GENERAR_REPORTE + e.getMessage(),
                    e);
        }
    }



    public byte[] exportarReporteOrdenesPendientesTurnoExcel(ReporteDetalladoFiltroDTO filtro,
            String usuario) throws Exception {
        List<ReporteOrdenesPendientesTurnoDTO> data = generarReporteOrdenesPendientesTurno(filtro);
        if (data == null || data.isEmpty()) {
            return null;
        }
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(data);

        Map<String, Object> parametros = prepararParametrosGenericos(filtro, usuario);
        EpsEntity eps = epsRepository.findById(filtro.getEpsId())
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format(Constantes.EPS_NO_ENCONTRADA_ID, filtro.getEpsId())));
        ReporteConfiguracion config =
                determinarConfiguracionPendientes(eps.getCodigo().toUpperCase());

        try (InputStream jasperInput =
                resourceLoader.getResource(config.plantillaPath).getInputStream();
                ByteArrayOutputStream xlsStream = new ByteArrayOutputStream()) {
            BufferedImage logo = cargarLogo(config.logoPath);
            parametros.put(Constantes.PARAM_LOGO, logo);
            JasperPrint jasperPrint =
                    JasperFillManager.fillReport(jasperInput, parametros, dataSource);
            JRXlsxExporter exporter = new JRXlsxExporter();
            exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
            exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(xlsStream));
            exporter.exportReport();
            return xlsStream.toByteArray();
        } catch (IOException | JRException e) {
            throw new ReportGenerationException(Constantes.ERROR_GENERAR_EXCEL + e.getMessage(), e);
        }
    }

    public List<ReporteOrdenesPendientesTurnoDTO> generarReporteOrdenesPendientesTurno(
            ReporteDetalladoFiltroDTO filtro) {
        List<Integer> servicioIds = null;
        ajustarRangoTodoElDia(filtro);
        if (filtro.getServicios() != null && !filtro.getServicios().isEmpty()) {
            servicioIds = filtro.getServicios().stream().map(ServicioIdDTO::getServicioId)
                    .collect(Collectors.toList());
        }
        List<ReporteOrdenesPendientesTurnoDTO> lista =
                jpaOrdenTrabajoRepository.obtenerOrdenesPendientesPorTurno(filtro, servicioIds);

        for (ReporteOrdenesPendientesTurnoDTO dto : lista) {
            int reasignaciones = 0;
            try {
                List<HistorialEstadoOrdenResponseDTO> historial =
                        jpaHistorialEstadoOrdentrabajo.findHistorialByOrdenTrabajoId(dto.getId());
                for (HistorialEstadoOrdenResponseDTO h : historial) {
                    if ("Reasignada".equalsIgnoreCase(h.getMotivo())) {
                        reasignaciones++;
                    }
                }
            } catch (Exception e) {
                reasignaciones = 0;
            }
            dto.setNumeroReasignaciones(reasignaciones);
        }
        return lista;
    }

    public byte[] generarReporteDetalladoValorOrdenes(ReporteDetalladoFiltroDTO filtro,
            String usuario) throws ReportGenerationException {
                
        ajustarRangoTodoElDia(filtro);
        List<ReporteValorOrdenDetalleDTO> valoraciones =
                jpaValorOrdenTrabajoDetalleRepository.obtenerValoracionesDetalleReporte(filtro);
        if (valoraciones == null || valoraciones.isEmpty()) {
            return null;
        }

        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(valoraciones);

        Map<String, Object> parametros = prepararParametrosGenericos(filtro, usuario);

        EpsEntity eps = epsRepository.findById(filtro.getEpsId())
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format(Constantes.EPS_NO_ENCONTRADA_ID, filtro.getEpsId())));
        String codigoEps = eps.getCodigo().toUpperCase();
        ReporteConfiguracion config = determinarConfiguracionValorOrdenesDetalle(codigoEps);

        try (InputStream jasperInput =
                resourceLoader.getResource(config.plantillaPath).getInputStream()) {
            BufferedImage logo = cargarLogo(config.logoPath);
            parametros.put(Constantes.PARAM_LOGO, logo);

            JasperPrint jasperPrint =
                    JasperFillManager.fillReport(jasperInput, parametros, dataSource);
            return JasperExportManager.exportReportToPdf(jasperPrint);
        } catch (IOException | JRException e) {
            throw new ReportGenerationException(Constantes.ERROR_GENERAR_REPORTE + e.getMessage(),
                    e);
        }
    }

    public byte[] generarReporteDetalladoValorOrdenesExcel(ReporteDetalladoFiltroDTO filtro)
            throws Exception {
        ajustarRangoTodoElDia(filtro);
        List<ReporteValorOrdenDetalleDTO> valoraciones =
                jpaValorOrdenTrabajoDetalleRepository.obtenerValoracionesDetalleReporte(filtro);
        if (valoraciones == null || valoraciones.isEmpty()) {
            return null;
        }
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(valoraciones);

        Map<String, Object> parametros =
                prepararParametrosGenericos(filtro, obtenerNombreUsuario());
        EpsEntity eps = epsRepository.findById(filtro.getEpsId())
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format(Constantes.EPS_NO_ENCONTRADA_ID, filtro.getEpsId())));
        ReporteConfiguracion config =
                determinarConfiguracionValorOrdenesDetalle(eps.getCodigo().toUpperCase());

        try (InputStream jasperInput =
                resourceLoader.getResource(config.plantillaPath).getInputStream();
                ByteArrayOutputStream xlsStream = new ByteArrayOutputStream()) {
            BufferedImage logo = cargarLogo(config.logoPath);
            parametros.put(Constantes.PARAM_LOGO, logo);
            JasperPrint jasperPrint =
                    JasperFillManager.fillReport(jasperInput, parametros, dataSource);
            JRXlsxExporter exporter = new JRXlsxExporter();
            exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
            exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(xlsStream));
            exporter.exportReport();
            return xlsStream.toByteArray();
        } catch (IOException | JRException e) {
            throw new ReportGenerationException(Constantes.ERROR_GENERAR_EXCEL + e.getMessage(), e);
        }
    }

    private ReporteConfiguracion determinarConfiguracionValorOrdenesDetalle(String codigoEps) {
        if (Constantes.CODIGO_EPS_ALN_REPORTES.equalsIgnoreCase(codigoEps)) {
            return new ReporteConfiguracion(Constantes.LOGO_ALN,
                    Constantes.PLANTILLA_REPORTE_VALOR_ORDENES_DETALLADO,
                    "Reporte_Valoracion_Detalle_ALN.pdf");
        } else if (Constantes.CODIGO_EPS_SEDAPAR_REPORTES.equalsIgnoreCase(codigoEps)) {
            return new ReporteConfiguracion(Constantes.LOGO_SEDAPAR,
                    Constantes.PLANTILLA_REPORTE_VALOR_ORDENES_DETALLADO,
                    "Reporte_Valoracion_Detalle_Sedapart.pdf");
        } else {
            throw new ReportGenerationException(
                    String.format(Constantes.EPS_NO_SOPORTADA_REPORTE, codigoEps));
        }
    }

    private ReporteConfiguracion determinarConfiguracionPendientes(String codigoEps) {
        if (Constantes.CODIGO_EPS_ALN_REPORTES.equalsIgnoreCase(codigoEps)) {
            return new ReporteConfiguracion(Constantes.LOGO_ALN,
                    Constantes.REPORTE_ORDENES_PENDIENTES_TURNO, "");
        } else if (Constantes.CODIGO_EPS_SEDAPAR_REPORTES.equalsIgnoreCase(codigoEps)) {
            return new ReporteConfiguracion(Constantes.LOGO_SEDAPAR,
                    Constantes.REPORTE_ORDENES_PENDIENTES_TURNO, "");
        } else {
            throw new ReportGenerationException(
                    String.format(Constantes.EPS_NO_SOPORTADA_REPORTE, codigoEps));
        }
    }

    //Reporte Catastro Activo
    public byte[] exportarCatastroActivoExcel(CatastroActivoFiltroDTO filtro, String usuario) throws ReportGenerationException {

    // 1. Obtener EPS y configuración
    EpsEntity eps = null;
    try {
        eps = epsRepository.findById(filtro.getEpsId())
            .orElseThrow(() -> new EntityNotFoundException(
                String.format(Constantes.EPS_NO_ENCONTRADA_ID, filtro.getEpsId())));
    } catch (Exception ex) {
        log.error("Error al obtener EPS: {}", ex.getMessage(), ex);
        throw new ReportGenerationException(Constantes.ERROR_GENERAR_EXCEL + ex.getMessage(), ex);
    }

    String codigoEps = eps.getCodigo().toUpperCase();
    ReporteConfiguracion config = null;
    try {
        config = determinarConfiguracionCatastroActivo(codigoEps);
    } catch (Exception ex) {
        throw new ReportGenerationException(Constantes.ERROR_GENERAR_EXCEL + ex.getMessage(), ex);
    }

    // 2. Obtener datos
    ajustarRangoTodoElDia(filtro);
    List<Object[]> rows = null;
    try {
        rows = jpaCatastroActivoRepository.buscarCatastroPorFechasYOrden(
            filtro.getFechaDesde() != null ? Timestamp.valueOf(filtro.getFechaDesde()) : null,
            filtro.getFechaHasta() != null ? Timestamp.valueOf(filtro.getFechaHasta()) : null,
            filtro.getNumeroOrden() != null ? filtro.getNumeroOrden() : null
        );
    } catch (Exception ex) {
         throw new ReportGenerationException(Constantes.ERROR_GENERAR_EXCEL + ex.getMessage(), ex);
    }

    List<CatastroActivoReporteDTO> data = null;
    try {
        data = rows.stream()
            .map(this::mapearCatastroActivo)
            .collect(Collectors.toList());
    } catch (Exception ex) {
         throw new ReportGenerationException(Constantes.ERROR_GENERAR_EXCEL + ex.getMessage(), ex);
    }

    if (data.isEmpty()) {
        return null;
    }

    // 3. Parámetros para Jasper
    JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(data);
    Map<String, Object> parametros = new HashMap<>();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_REPORTE);

    parametros.put(Constantes.PARAM_USUARIO_REPORTE, usuario);
    parametros.put(Constantes.PARAM_FECHA_REPORTE, formatDate(new Date(), Constantes.FORMATO_FECHA_REPORTE));
    parametros.put(Constantes.PARAM_HORA_REPORTE, formatDate(new Date(), Constantes.FORMATO_HORA_REPORTE));
    parametros.put(Constantes.PARAM_FECHA_DESDE, filtro.getFechaDesde() != null ? filtro.getFechaDesde().format(formatter) : Constantes.VALOR_DEFECTO_ESPACIO);
    parametros.put(Constantes.PARAM_FECHA_HASTA, filtro.getFechaHasta() != null ? filtro.getFechaHasta().format(formatter) : Constantes.VALOR_DEFECTO_ESPACIO);

    // 4. Cargar logo y generar reporte
    try (InputStream jasperInput = resourceLoader.getResource(config.plantillaPath).getInputStream();
         ByteArrayOutputStream xlsStream = new ByteArrayOutputStream()) {
        BufferedImage logo = cargarLogo(config.logoPath);
        parametros.put(Constantes.PARAM_LOGO, logo);

        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperInput, parametros, dataSource);

        JRXlsxExporter exporter = new JRXlsxExporter();
        exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
        exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(xlsStream));
        exporter.exportReport();
        return xlsStream.toByteArray();
    } catch (IOException | JRException e) {
        log.error("Error al generar o exportar el reporte: {}", e.getMessage(), e);
        throw new ReportGenerationException("Error al exportar reporte de catastro activo: " + e.getMessage(), e);
    }
}
    private CatastroActivoReporteDTO mapearCatastroActivo(Object[] row) {
    return new CatastroActivoReporteDTO(
        safeString(row[23]),  // numeroOrden (o.cNroOrden)
        safeString(row[0]),   // nombreActivo (ta.cNombre)
        safeString(row[8]),   // fechaIntervencion (c.dfechaIntervencion)
        safeString(row[9]),   // codigoCatastro (c.cCodigoCatastro)
        safeString(row[2]),   // latitud (c.nLatitud)
        safeString(row[3]),   // longitud (c.nLongitud)
        safeString(row[4]),   // direccion (c.cDireccion)
        safeString(row[34]),  // tipo (tc.cNombre)
        safeString(row[10]),  // diametro1 (c.cDiametro1)
        safeString(row[11]),  // diametro2 (c.cDiametro2)
        safeString(row[12]),  // profundidad (c.cProfundidad)
        safeString(row[13]),  // material (m.cNombre)
        safeString(row[14]),  // clase (c.cClase)
        safeString(row[15]),  // estado (e.cNombre)
        safeString(row[16]),  // nEmboquillados (c.nN_emboquillados)
        safeString(row[17]),  // vueltasTotales (c.nVueltas_totales)
        safeString(row[18]),  // vueltasAbiertas (c.nVueltas_abierta)
        safeString(row[19]),  // emplazamiento (empl.cNombre)
        safeString(row[20]),  // operatividad (op.cNombre)
        safeString(row[21]),  // presionUp (c.cPresion_up)
        safeString(row[22]),  // presionDown (c.cPresion_down)
        safeString(row[33]),  // longitudActivo (c.nLongitudActivo)
        safeString(row[35])   // pavimento (p.cNombre)
    );
}
    private ReporteConfiguracion determinarConfiguracionCatastroActivo(String codigoEps) {
        if (Constantes.CODIGO_EPS_ALN_REPORTES.equalsIgnoreCase(codigoEps)) {
            return new ReporteConfiguracion(Constantes.LOGO_ALN, Constantes.PLANTILLA_CATASTRO_ACTIVO_EXCEL, "");
        } else if (Constantes.CODIGO_EPS_SEDAPAR_REPORTES.equalsIgnoreCase(codigoEps)) {
            return new ReporteConfiguracion(Constantes.LOGO_SEDAPAR, Constantes.PLANTILLA_CATASTRO_ACTIVO_EXCEL, "");
        } else {
            throw new ReportGenerationException(
                String.format(Constantes.EPS_NO_SOPORTADA_REPORTE, codigoEps));
        }
    }

    private static class ReporteConfiguracion {
        final String logoPath;
        final String plantillaPath;
        final String nombreArchivo;
        final JRBeanCollectionDataSource dataSource;

        ReporteConfiguracion(String logoPath, String plantillaPath, String nombreArchivo) {
            this(logoPath, plantillaPath, nombreArchivo, null);
        }

        ReporteConfiguracion(String logoPath, String plantillaPath, String nombreArchivo,
                JRBeanCollectionDataSource dataSource) {
            this.logoPath = logoPath;
            this.plantillaPath = plantillaPath;
            this.nombreArchivo = nombreArchivo;
            this.dataSource = dataSource;
        }
    }

    private List<EstadoIncidenciaDTO> convertirRangos(List<MaestroGeneral> rangos) {
        List<EstadoIncidenciaDTO> lista = new ArrayList<>();
        for (MaestroGeneral mg : rangos) {
            EstadoIncidenciaDTO estado = new EstadoIncidenciaDTO();
            estado.setHoraRango(mg.getValor());
            estado.setColorIncidencia(mg.getValor2());
            estado.setDescripcionIncidencia(mg.getDescripcion());
            lista.add(estado);
        }
        return lista;
    }

    public LeyendaIncidenciaResponseDTO obtenerLeyendaPorEps(Integer epsId) {
        List<MaestroGeneral> rangos = maestroGeneralRepository.obtenerRangosPrioridad(epsId);
        List<EstadoIncidenciaDTO> estados = convertirRangos(rangos);
        List<CategoriaIncidenciaDTO> categorias = new ArrayList<>();

        // No Asignado (Registrado)
            jpaMaestroTipoRepository.findByEpsIdAndIdentificadorAndEsEliminadoFalse(epsId, Constantes.IDENTIFICADOR_ESTADO_ORDEN).stream()
                .filter(e -> e.codigo().equals(Constantes.CODIGO_ESTADO_NO_ASIGNADO))
                .findFirst()
                .ifPresent(registrado -> {
                    CategoriaIncidenciaDTO dto = new CategoriaIncidenciaDTO();
                    dto.setId(registrado.id());
                    dto.setCodigo(registrado.codigo());
                    dto.setNombre(registrado.nombre());
                    dto.setIconoNombre(registrado.iconoNombre());
                    dto.setIconoId(registrado.iconoId());
                    dto.setNomColor(registrado.nomColor());
                    dto.setColorRgb(registrado.colorRgb());
                    categorias.add(dto);
                });

        // Asignado
        jpaMaestroTipoRepository.findByEpsIdAndIdentificadorAndEsEliminadoFalse(epsId, Constantes.IDENTIFICADOR_ESTADO_ORDEN).stream()
                .filter(e -> e.codigo().equals(Constantes.CODIGO_ESTADO_ASIGNADO))
                .findFirst()
                .ifPresent(asignado -> {
                    CategoriaIncidenciaDTO dto = new CategoriaIncidenciaDTO();
                    dto.setId(asignado.id());
                    dto.setCodigo(asignado.codigo());
                    dto.setNombre(asignado.nombre());
                    dto.setIconoNombre(asignado.iconoNombre());
                    dto.setIconoId(asignado.iconoId());
                    dto.setNomColor(asignado.nomColor());
                    dto.setColorRgb(asignado.colorRgb());
                    categorias.add(dto);
                });

        // En Curso
        jpaMaestroTipoRepository.findByEpsIdAndIdentificadorAndEsEliminadoFalse(epsId, Constantes.IDENTIFICADOR_ESTADO_ORDEN).stream()
                .filter(e -> e.codigo().equals(Constantes.CODIGO_ESTADO_ENCURSO))
                .findFirst()
                .ifPresent(enCurso -> {
                    CategoriaIncidenciaDTO dto = new CategoriaIncidenciaDTO();
                    dto.setId(enCurso.id());
                    dto.setCodigo(enCurso.codigo());
                    dto.setNombre(enCurso.nombre());
                    dto.setIconoNombre(enCurso.iconoNombre());
                    dto.setIconoId(enCurso.iconoId());
                    dto.setNomColor(enCurso.nomColor());
                    dto.setColorRgb(enCurso.colorRgb());
                    categorias.add(dto);
                });

        // Cerrada
        jpaMaestroTipoRepository.findByEpsIdAndIdentificadorAndEsEliminadoFalse(epsId, Constantes.IDENTIFICADOR_ESTADO_ORDEN).stream()
                .filter(e -> e.codigo().equals(Constantes.CODIGO_ESTADO_CERRADO_MT))
                .findFirst()
                .ifPresent(cerrada -> {
                    CategoriaIncidenciaDTO dto = new CategoriaIncidenciaDTO();
                    dto.setId(cerrada.id());
                    dto.setCodigo(cerrada.codigo());
                    dto.setNombre(cerrada.nombre());
                    dto.setIconoNombre(cerrada.iconoNombre());
                    dto.setIconoId(cerrada.iconoId());
                    dto.setNomColor(cerrada.nomColor());
                    dto.setColorRgb(cerrada.colorRgb());
                    categorias.add(dto);
                });

        LeyendaIncidenciaResponseDTO leyendaResponse = new LeyendaIncidenciaResponseDTO();
        leyendaResponse.setCategoria(categorias);
        leyendaResponse.setEstadoIncidencia(estados);

        return leyendaResponse;
    }



    public List<EstadoActualOrdenDTO> obtenerEstadoActualPorEps(ReporteCalorRequestDTO filtro) {

        ajustarRangoTodoElDia(filtro);
        List<Integer> estadoCalorIds = normalizarEstadoCalor(filtro.getEstadoCalorIds());
        List<OrdenTrabajoEntity> ordenes =
                jpaOrdenTrabajoRepository.buscarOrdenesPorFiltro(filtro, estadoCalorIds);

        Date dateReporte = new Date();

        return ordenes.stream().map(orden -> construirEstadoActualOrden(orden, dateReporte))
                .toList();
    }

    private List<Integer> normalizarEstadoCalor(List<EstadoCalorId> estados) {
        List<Integer> ids = obtenerIdsEstadosCalor(estados);
        return (ids == null || ids.isEmpty()) ? null : ids;
    }

    private EstadoActualOrdenDTO construirEstadoActualOrden(OrdenTrabajoEntity orden,
            Date dateReporte) {
        var historialEstados =
                jpaHistorialEstadoOrdentrabajo.findByOrdenTrabajoIdAndCodigoFiltrado(orden.getId());
        var historialEventos = jpaHistorialEventoOrdenTrabajoRepository
                .findByOrdenTrabajoIdOrderByFechaCreacionDesc(orden.getId());

        String estadoActual = Constantes.ESTADO_INICIAL_REPORTE_MAPACALOR;
        String color = Constantes.ESTADO_INICIAL_COLOR_MAPACALOR;
        LocalDateTime fechaEstado = null;

        if (!historialEstados.isEmpty()) {
            var estadoTop = historialEstados.get(0);
            estadoActual = resolverEstadoDesdeHistorial(estadoTop);
            color = estadoTop.getEstadoOrdenNuevo().getColor();
            fechaEstado = estadoTop.getFechaCreacion();
        }

        if (!historialEventos.isEmpty()) {
            var eventoTop = historialEventos.get(0);
            EstadoColor estadoColor = resolverEstadoDesdeEvento(eventoTop, estadoActual, color);
            estadoActual = estadoColor.estado();
            color = estadoColor.color();
            fechaEstado = actualizarFechaEstado(fechaEstado, eventoTop.getFechaCreacion());
        }

        long tiempoMinutos = calcularTiempoMinutos(fechaEstado);
        color = ajustarColorPorRango(tiempoMinutos, orden.getEps().getId(), color);

        String fechaFormateada = formatDate(dateReporte, Constantes.FORMATO_FECHA_HORA_REPORTE);

        return new EstadoActualOrdenDTO(orden.getNumeroOrden(), 
                                        orden.getLatitud(),
                                        orden.getLongitud(), 
                                        orden.getEstadoCalor() != null ? orden.getEstadoCalor().getId() : null, 
                                        orden.getEstadoCalor() != null ? orden.getEstadoCalor().getNombre() : null, 
                                        orden.getEstadoCalor() != null ? orden.getEstadoCalor().getIcono().getId() : null, 
                                        orden.getEstadoCalor() != null ? orden.getEstadoCalor().getIcono().getNombre() : null,
                                        estadoActual, fechaFormateada, tiempoMinutos, color);
    }

    private String resolverEstadoDesdeHistorial(HistorialEstadoOrdenTrabajoEntity estadoTop) {
        String codigo = estadoTop.getEstadoOrdenNuevo().getCodigo();
        if (Constantes.CODIGO_ESTADO_ASIGNADO.equals(codigo)
                || Constantes.CODIGO_ESTADO_REASIGNADO.equals(codigo)) {
            return Constantes.ESTADO_DESCRIPCION_ASIGNADO;
        }
        return Constantes.ESTADO_INICIAL_REPORTE_MAPACALOR;
    }

    private EstadoColor resolverEstadoDesdeEvento(HistorialEventoOrdenTrabajoEntity eventoTop,
            String estadoActual, String color) {
        String codigo = eventoTop.getEventoId().getCodigo();
        if (Constantes.CODIGO_EVENTO_MOVIL_LLEGADA_CAMPO.equals(codigo)
                || Constantes.CODIGO_EVENTO_MOVIL_INICIO_CAMPO.equals(codigo)) {
            return new EstadoColor(Constantes.ESTADO_ORDEN_CURSO_LEYENDA,
                    Constantes.ESTADO_COLOR_CURSO_LEYENDA);
        }
        if (Constantes.CODIGO_EVENTO_MOVIL_ATENDIDO_CAMPO.equals(codigo)
                || Constantes.CODIGO_EVENTO_MOVIL_CERRADO_CAMPO.equals(codigo)) {
            return new EstadoColor(Constantes.ESTADO_ORDEN_CERRADO,
                    Constantes.ESTADO_COLOR_CERRADO_LEYENDA);
        }
        return new EstadoColor(estadoActual, color);
    }

    private LocalDateTime actualizarFechaEstado(LocalDateTime fechaEstado,
            LocalDateTime fechaEvento) {
        if (fechaEstado == null || fechaEvento.isAfter(fechaEstado)) {
            return fechaEvento;
        }
        return fechaEstado;
    }

    private long calcularTiempoMinutos(LocalDateTime fechaEstado) {
        return fechaEstado != null ? Duration.between(fechaEstado, LocalDateTime.now()).toMinutes()
                : 0;
    }

    private String ajustarColorPorRango(long minutos, Integer epsId, String color) {
        List<MaestroGeneral> rangos = maestroGeneralRepository.obtenerRangosPrioridad(epsId);
        for (MaestroGeneral rango : rangos) {
            String[] partes = rango.getValor().split(Constantes.SEPARADOR_COMA);
            int min = Integer.parseInt(partes[0].trim());
            int max = Integer.parseInt(partes[1].trim());
            if (minutos >= min && minutos <= max) {
                return rango.getValor2();
            }
        }
        return color;
    }

    private record EstadoColor(String estado, String color) {
    }

    //Reporte Mapa Calor Material intervenido
    public List<ValorMaterialReporteDTO> obtenerValorMaterialPorFechasYEps(ValorMaterialFiltroDTO filtro) {
    ajustarRangoTodoElDia(filtro);
    Timestamp fechaInicio = filtro.getFechaDesde() != null ? Timestamp.valueOf(filtro.getFechaDesde()) : null;
    Timestamp fechaFin = filtro.getFechaHasta() != null ? Timestamp.valueOf(filtro.getFechaHasta()) : null;
    List<Object[]> rows = jpaOrdenTrabajoRepository.buscarValorMaterialPorFechasYEps(
        filtro.getEpsId(),
        fechaInicio,
        fechaFin
    );
    return rows.stream().map(row -> new ValorMaterialReporteDTO(
    (Integer) row[0],                       // valorOrdenId
    (String) row[1],                        // nroOrden
    row[2] != null ? new BigDecimal(row[2].toString()) : null, // latitud
    row[3] != null ? new BigDecimal(row[3].toString()) : null, // longitud
    (Integer) row[4],                       // cantidad
    row[5] != null ? Double.valueOf(row[5].toString()) : null, // totalOrden
    (String) row[6],                        // descripcionRango
    (String) row[7],                        // colorRango
    row[8] != null ? Double.valueOf(row[8].toString()) : null, // valorMedida
    (String) row[9],                        // nombreMaterial
    row[10] != null ? Double.valueOf(row[10].toString()) : null // totalDetalle
)).collect(Collectors.toList());
}
}
