package org.core.otass.infrastructure.persistence.repository;

import java.time.LocalDateTime;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import org.core.otass.application.dto.EficienciaCuadrillaDetalleDTO;
import org.core.otass.application.dto.IncidenciaResolucionDTO;
import org.core.otass.application.dto.ListarOrdenRequestDTO;
import org.core.otass.application.dto.OrdenListadoDTO;
import org.core.otass.application.dto.OrdenTrabajoDTO;
import org.core.otass.application.dto.OrdenTrabajoMovilDTO;
import org.core.otass.application.dto.ordenes.OrdenTrabajoReferenciaDTO;
import org.core.otass.application.dto.ordenes.OrdenTrabajoToAnexosDTO;
import org.core.otass.application.dto.reportes.ReporteCalorRequestDTO;
import org.core.otass.application.dto.reportes.ReporteDetalladoDTO;
import org.core.otass.application.dto.reportes.ReporteDetalladoFiltroDTO;
import org.core.otass.application.dto.reportes.ReporteOrdenesPendientesTurnoDTO;
import org.core.otass.application.dto.reportes.ReporteTrabajoCanceladoDTO;
import org.core.otass.application.dto.reportes.ReporteTrabajoRequestDTO;
import org.core.otass.application.dto.reportes.ReporteTrasladoUnidadDTO;
import org.core.otass.application.dto.reportes.TiempoAtencionOrdenDTO;
import org.core.otass.application.dto.valorizacion.ValorOrdenDetalleProjection;
import org.core.otass.infrastructure.persistence.entity.OrdenTrabajoEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaOrdenTrabajoRepository extends JpaRepository<OrdenTrabajoEntity, Integer>, JpaSpecificationExecutor<OrdenTrabajoEntity> {
    
    @Query("""
            SELECT new org.core.otass.application.dto.OrdenListadoDTO(
                ord.id as id,
                ord.numeroOrden as numeroOrden,
                tpo.nombre as tipoOrdenDescripcion,
                eot.nombre as estadoOrdenTrabajoDescripcion,
                ord.direccion as direccion,
                CONCAT(COALESCE(sup.primerNombre, ''), ' ', COALESCE(sup.segundoNombre, ''),
                ' ', COALESCE(sup.apellidoPaterno, ''), ' ', COALESCE(sup.apellidoMaterno, '')) AS supervisorDescripcion,
                ord.fechaCreacion as fechaCreacion,
                ord.fechaFinalizacion as fechaFinalizacion,
                tps.nombre as tipoServicioDescripcion,
                ord.datosComplementariosDireccion as datosComplementariosDireccion,
                eot.color,
                ord.numeroConexion as numeroConexion,
                ser.nombre as Servicio,
                pri.nombre as prioridad,
                col.rgb as colorRGB,
                tps.formato
            )
            FROM OrdenTrabajoEntity ord
            JOIN ord.tipoOrden tpo
            JOIN ord.estadoOrdenTrabajo eot
            LEFT JOIN ord.supervisor sup
            JOIN ord.eps eps
            JOIN ord.tipoServicio tps
            JOIN ord.servicio ser
            JOIN ord.prioridad pri
            JOIN pri.colorId col
            WHERE eps.id = :#{#filtro.epsId}
            AND (:#{#filtro.esIncidente} IS NULL OR ord.esIncidente = :#{#filtro.esIncidente}) 
            AND ord.esEliminado = false
            AND (:#{#filtro.numeroOrden} IS NULL OR ord.numeroOrden = :#{#filtro.numeroOrden})
            AND (:#{#filtro.tipoOrden} IS NULL OR tpo.id = :#{#filtro.tipoOrden})
            AND (:#{#filtro.estadoOrden} IS NULL OR eot.id = :#{#filtro.estadoOrden})
            AND (:#{#filtro.supervisor} IS NULL OR sup.id = :#{#filtro.supervisor})
            AND (:#{#filtro.numeroConexion} IS NULL OR ord.numeroConexion = :#{#filtro.numeroConexion})
            AND (:#{#filtro.fechaDesde} IS NULL OR ord.fechaCreacion >= :#{#filtro.fechaDesde})
            AND (:#{#filtro.fechaHasta} IS NULL OR ord.fechaCreacion <= :#{#filtro.fechaHasta})
            ORDER BY ord.fechaCreacion DESC
            """)
    List<OrdenListadoDTO> obtenerListaOrdenesConFiltros(@Param("filtro") ListarOrdenRequestDTO filtro);

    @Query("""
            SELECT new org.core.otass.application.dto.OrdenListadoDTO(
                ord.id as id,
                ord.numeroOrden as numeroOrden,
                tpo.nombre as tipoOrdenDescripcion,
                eot.nombre as estadoOrdenTrabajoDescripcion,
                ord.direccion as direccion,
                CONCAT(COALESCE(sup.primerNombre, ''), ' ', COALESCE(sup.segundoNombre, ''),
                ' ', COALESCE(sup.apellidoPaterno, ''), ' ', COALESCE(sup.apellidoMaterno, '')) AS supervisorDescripcion,
                ord.fechaCreacion as fechaCreacion,
                ord.fechaFinalizacion as fechaFinalizacion,
                tps.nombre as tipoServicioDescripcion,
                ord.datosComplementariosDireccion as datosComplementariosDireccion,
                eot.color,
                ord.numeroConexion as numeroConexion,
                ser.nombre as Servicio,
                pri.nombre as prioridad,
                col.rgb as colorRGB,
                tps.formato
            )
            FROM OrdenTrabajoEntity ord
            JOIN ord.tipoOrden tpo
            JOIN ord.estadoOrdenTrabajo eot
            LEFT JOIN ord.supervisor sup
            JOIN ord.eps eps
            JOIN ord.tipoServicio tps
            JOIN ord.servicio ser
            JOIN ord.prioridad pri
            JOIN pri.colorId col
            WHERE eps.id = :#{#filtro.epsId}
            AND (:#{#filtro.esIncidente} IS NULL OR ord.esIncidente = :#{#filtro.esIncidente}) 
            AND ord.esEliminado = false
            AND (:#{#filtro.numeroOrden} IS NULL OR ord.numeroOrden = :#{#filtro.numeroOrden})
            AND (:#{#filtro.tipoOrden} IS NULL OR tpo.id = :#{#filtro.tipoOrden})
            AND (:#{#filtro.estadoOrden} IS NULL OR eot.id = :#{#filtro.estadoOrden})
            AND (:#{#filtro.supervisor} IS NULL OR sup.id = :#{#filtro.supervisor})
            AND (:#{#filtro.numeroConexion} IS NULL OR ord.numeroConexion = :#{#filtro.numeroConexion})
            AND (:#{#filtro.fechaDesde} IS NULL OR ord.fechaCreacion >= :#{#filtro.fechaDesde})
            AND (:#{#filtro.fechaHasta} IS NULL OR ord.fechaCreacion <= :#{#filtro.fechaHasta})
            ORDER BY ord.fechaCreacion DESC
            """)
    Page<OrdenListadoDTO> obtenerListaOrdenesConFiltrosPaginado(
            @Param("filtro") ListarOrdenRequestDTO filtro,
            Pageable pageable);  

            
    @Query("""
        SELECT new org.core.otass.application.dto.OrdenTrabajoMovilDTO(
            ord.id,
            ord.numeroOrden,
            est.id,
            est.nombre,
            est.color,
            ord.direccion,
            ord.referencia
        )
        FROM OrdenTrabajoEntity ord
        JOIN ord.estadoOrdenTrabajo est
        JOIN ord.eps eps
        WHERE ord.numeroOrden = :numeroOrden
        AND eps.id = :epsId
    """)
    OrdenTrabajoMovilDTO findByNumeroOrdenMovil(@Param("numeroOrden") String numeroOrden, @Param("epsId") Integer epsId);

    @Query("""
        SELECT new org.core.otass.application.dto.OrdenTrabajoDTO(
            ord.id,
            ord.numeroOrden,
            tpo.id,
            tpo.nombre,
            est.id,
            est.nombre,
            ord.prioridad.id,
            ord.esIncidente,
            ord.cliente,
            ord.circuitoCliente,
            ord.grupoFacturacion,
            ord.situacionConexion,
            ord.condicionConexion,
            ord.saldoActual,
            ord.direccion,
            sup.id,
            ord.numeroConexion,
            CONCAT(COALESCE(sup.primerNombre, ''), ' ', COALESCE(sup.segundoNombre, ''),
                ' ', COALESCE(sup.apellidoPaterno, ''), ' ', COALESCE(sup.apellidoMaterno, '')),
            ord.referencia,
            ord.usuarioReporta,
            ord.numeroDocumento,
            ord.telefonoResidencial,
            ord.telefonoCelular,
            ord.departamento.id,
            dep.nombre,
            ord.provincia.id,
            pro.nombre,
            ord.distrito.id,
            dis.nombre,
            cir.id,
            ord.datosComplementariosDireccion,
            tps.id,
            ser.id,
            ord.latitud,
            ord.longitud,
            ord.descripcion,
            ord.fechaInicio,
            ord.fechaFinalizacion,
            ord.fechaCreacion,
            est.color,
            ord.esCorreoNotificacion,
            ord.correoNotificacion,
            ord.prioridad.nombre,
            ord.numeroMedidor,
            ma.id,
            tps.formato,
            (CASE  
                WHEN tps.formato = '01' THEN 'Formato1'
                WHEN tps.formato = '06' THEN 'Anexo6'
            END)
        )
        FROM OrdenTrabajoEntity ord
        JOIN ord.tipoOrden tpo
        JOIN ord.estadoOrdenTrabajo est
        LEFT JOIN ord.supervisor sup
        JOIN ord.departamento dep
        JOIN ord.provincia pro
        JOIN ord.distrito dis
        LEFT JOIN ord.circuito cir
        JOIN ord.tipoServicio tps
        JOIN ord.servicio ser
        JOIN ord.eps eps
        JOIN ord.prioridad pri
        LEFT JOIN ord.modalidadAtencion ma
        WHERE ord.numeroOrden = :numeroOrden
        AND eps.id = :epsId
    """)
    OrdenTrabajoDTO findByNumeroOrden(@Param("numeroOrden") String numeroOrden, @Param("epsId") Integer epsId);
        
    List<OrdenTrabajoEntity> findByEsEliminadoFalseAndEsIncidenteFalse(); // solo los no eliminados
    
    @Query("""
        SELECT ote.numeroOrden
        FROM OrdenTrabajoEntity ote
        JOIN ote.eps eps
        WHERE ote.numeroOrden LIKE CONCAT(:prefijo, '%')
        AND eps.id = :epsId
        ORDER BY ote.numeroOrden DESC
        LIMIT 1
    """)
    List<String> obtenerUltimoNumeroOrden(@Param("prefijo") String prefijo, Pageable pageable, @Param("epsId") Integer epsId);
    
    
    List<OrdenTrabajoEntity> findByEsEliminadoFalseAndEsIncidenteTrue(); // solo los no eliminados e incidente true

    OrdenTrabajoEntity findByIdAndEps_IdAndEsEliminadoFalse(Integer id, Integer epsId); // solo los no eliminados

    @Query(value = "SELECT gUbicacionReferencia.STAsText() FROM OrdenTrabajo WHERE nOrdenTrabajoId = :id AND nEpsId = :epsId AND bEsEliminado = 0", nativeQuery = true)
    String findUbicacionReferenciaWkt(@Param("id") Integer id, @Param("epsId") Integer epsId);

    @Query(value = "SELECT gUbicacionReferencia.STAsText() FROM OrdenTrabajo WHERE cNroOrden = :numeroOrden AND nEpsId = :epsId AND bEsEliminado = 0", nativeQuery = true)
    String findUbicacionReferenciaNumeroWkt(@Param("numeroOrden") Integer numeroOrden, @Param("epsId") Integer epsId);

    @Query("""
        SELECT NEW org.core.otass.application.dto.ordenes.OrdenTrabajoToAnexosDTO(
            ote.numeroOrden,
            eps.id,
            ote.usuarioReporta,
            ote.numeroDocumento,
            ote.datosComplementariosDireccion,
            dis.nombre,
            ote.telefonoResidencial,
            ote.correoNotificacion,
            pro.nombre,
            ote.telefonoCelular,
            cir.nombre,
            ote.numeroConexion,
            ote.cliente,
            ote.fechaCreacion,
            ote.descripcion,
            tps.formato,
            ser.nombre,
            mat.nombre,
            ote.numeroMedidor,
            CONCAT(COALESCE(usu.nombre, ''), ' ', COALESCE(usu.apellidoPaterno, ''), ' ',
               COALESCE(usu.apellidoMaterno, ''), ' ')
            
        )
        FROM OrdenTrabajoEntity ote
        LEFT JOIN ote.supervisor sup
        JOIN ote.distrito dis
        JOIN ote.provincia pro
        JOIN ote.eps eps
        JOIN ote.tipoServicio tps
        JOIN ote.usuarioCreacion usu
        JOIN ote.circuito cir
        JOIN ote.servicio ser
        LEFT JOIN ote.modalidadAtencion mat
        WHERE ote.numeroOrden = :numeroOrden
        AND eps.id = :epsId
    """)
    OrdenTrabajoToAnexosDTO findByNumeroOrdenToAnexos(@Param("numeroOrden") String numeroOrden,
                    @Param("epsId") Integer epsId);

    OrdenTrabajoEntity findByNumeroOrdenAndEps_IdAndEsEliminadoFalse(String numeroOrden, Integer epsId);
    Optional<OrdenTrabajoEntity> findByIdAndEsEliminadoFalse(Integer epsId);
    //REPORTE DETALLADO
    @Query("""
        SELECT new org.core.otass.application.dto.reportes.ReporteDetalladoDTO(
        ord.id,
        ord.numeroOrden,
        tpo.nombre,
        cua.nombreCuadrilla,
        tpc.nombre,
        dis.nombre,
        eot.nombre as estadoOrdenTrabajoDescripcion,
        COALESCE(ord.circuitoCliente,'-') as circuitoCliente,
        tps.nombre,
        ser.nombre,
        CONCAT(COALESCE(sup.primerNombre, ''), ' ', COALESCE(sup.segundoNombre, ''),
            ' ', COALESCE(sup.apellidoPaterno, ''), ' ', COALESCE(sup.apellidoMaterno, '')),
        CONCAT(COALESCE(enc.primerNombre, ''), ' ', COALESCE(enc.segundoNombre, ''),
        ' ', COALESCE(enc.apellidoPaterno, ''), ' ', COALESCE(enc.apellidoMaterno, '')),
        ord.datosComplementariosDireccion,
        COALESCE(ord.motivoCancelacionTexto,'-') as motivoCancelacionTexto,
        ord.comentarioCierre,
        COALESCE(ord.numeroConexion,'0000000') as numeroConexion,
        pri.nombre,
        ord.fechaCreacion,
        ord.fechaFinalizacion,
        CONCAT(u.nombre, ' ', u.apellidoPaterno) as usuarioModificaNombre,
        COALESCE(mc.nombre, '-') as motivoCancelacion,
        COALESCE(ord.usuarioReporta, '-' ) as cliente,
        (
                SELECT MIN(he.fechaCreacion)
                FROM HistorialEstadoOrdenTrabajoEntity he
                JOIN he.estadoOrdenNuevo me
                WHERE he.ordenTrabajo.id = ord.id
                AND me.codigo = '0002'
                AND me.identificador = 'O001'
            )
        )   
        FROM OrdenTrabajoEntity ord
        JOIN ord.ordenTrabajoCuadrilla otc
        JOIN otc.cuadrilla cua
        LEFT JOIN UsuarioEntity u ON u.id = ord.usuarioModificaId
        JOIN ord.tipoOrden tpo
        JOIN ord.estadoOrdenTrabajo eot
        JOIN ord.eps eps
        JOIN ord.distrito dis
        JOIN cua.tipoCuadrilla tpc
        JOIN cua.encargado enc
        JOIN ord.tipoServicio tps
        JOIN ord.servicio ser
        LEFT JOIN ord.supervisor sup
        JOIN ord.prioridad pri
        LEFT JOIN ord.motivoCancelacion mc
        WHERE eps.id = :#{#filtro.epsId}
            AND ord.esEliminado = false
            AND (:#{#filtro.tipoTrabajoId} IS NULL OR tpo.id = :#{#filtro.tipoTrabajoId})
            AND (:#{#filtro.cuadrillaId} IS NULL OR cua.id = :#{#filtro.cuadrillaId})
            AND (:#{#filtro.tipoCuadrillaId} IS NULL OR tpc.id = :#{#filtro.tipoCuadrillaId})
            AND (:#{#filtro.zonaGeograficaId} IS NULL OR dis.id = :#{#filtro.zonaGeograficaId})
            AND (:#{#filtro.estadoOrdenId} IS NULL OR eot.id = :#{#filtro.estadoOrdenId})
            AND (:#{#filtro.fechaDesde} IS NULL OR ord.fechaCreacion >= :#{#filtro.fechaDesde})
            AND (:#{#filtro.fechaHasta} IS NULL OR ord.fechaCreacion <= :#{#filtro.fechaHasta})
            AND (:#{#filtro.tipoServicioId} IS NULL OR tps.id = :#{#filtro.tipoServicioId})
            AND (:servicioIds IS NULL OR ser.id IN :servicioIds)
            AND (eot.codigo='0007' AND eot.identificador = 'O001')     
            ORDER BY ord.fechaCreacion DESC
    """)
    List<ReporteDetalladoDTO> obtenerReporteDetallado(@Param("filtro") ReporteDetalladoFiltroDTO filtro,
    @Param("servicioIds") List<Integer> servicioIds);
   

    //REPORTE DETALLADO
    @Query("""
        SELECT new org.core.otass.application.dto.reportes.ReporteDetalladoDTO(
            ord.id,
            ord.numeroOrden,
            tpo.nombre,
            cua.nombreCuadrilla,
            tpc.nombre,
            dis.nombre,
            eot.nombre,
            COALESCE(ord.circuitoCliente, '-'),
            tps.nombre,
            ser.nombre,
            CONCAT(COALESCE(sup.primerNombre, ''), ' ', COALESCE(sup.segundoNombre, ''), ' ', COALESCE(sup.apellidoPaterno, ''), ' ', COALESCE(sup.apellidoMaterno, '')),
            CONCAT(COALESCE(enc.primerNombre, ''), ' ', COALESCE(enc.segundoNombre, ''), ' ', COALESCE(enc.apellidoPaterno, ''), ' ', COALESCE(enc.apellidoMaterno, '')),
            ord.datosComplementariosDireccion,
            COALESCE(ord.motivoCancelacionTexto, '-'),
            ord.comentarioCierre,
            COALESCE(ord.numeroConexion, ''),
            pri.nombre,
            ord.fechaCreacion,
            ord.fechaFinalizacion,
            CONCAT(u.nombre, ' ', u.apellidoPaterno),
            COALESCE(mc.nombre, '-'),
            COALESCE(ord.usuarioReporta, '-'),
            (
                SELECT MIN(he.fechaCreacion)
                FROM HistorialEstadoOrdenTrabajoEntity he
                JOIN he.estadoOrdenNuevo me
                WHERE he.ordenTrabajo.id = ord.id
                AND me.codigo = '0002'
                AND me.identificador = 'O001'
            )
        )
        FROM OrdenTrabajoEntity ord
        JOIN ord.ordenTrabajoCuadrilla otc
        JOIN otc.cuadrilla cua
        LEFT JOIN UsuarioEntity u ON u.id = ord.usuarioModificaId
        JOIN ord.tipoOrden tpo
        JOIN ord.estadoOrdenTrabajo eot
        JOIN ord.eps eps
        JOIN ord.distrito dis
        JOIN cua.tipoCuadrilla tpc
        JOIN cua.encargado enc
        JOIN ord.tipoServicio tps
        JOIN ord.servicio ser
        LEFT JOIN ord.supervisor sup
        JOIN ord.prioridad pri
        LEFT JOIN ord.motivoCancelacion mc
        WHERE eps.id = :#{#filtro.epsId}
        AND ord.esEliminado = false
        AND (:#{#filtro.fechaDesde} IS NULL OR ord.fechaCreacion >= :#{#filtro.fechaDesde})
        AND (:#{#filtro.fechaHasta} IS NULL OR ord.fechaCreacion <= :#{#filtro.fechaHasta})
        AND (:#{#filtro.tipoServicioId} IS NULL OR tps.id = :#{#filtro.tipoServicioId})
        AND (:servicioIds IS NULL OR ser.id IN :servicioIds)
        ORDER BY ord.fechaCreacion DESC
    """)
    List<ReporteDetalladoDTO> obtenerReporteTrabajoDetallado(@Param("filtro") ReporteTrabajoRequestDTO filtro,
                                                            @Param("servicioIds") List<Integer> servicioIds);


    //REPORTE TRABAJOS CANCELADOS
    @Query("""
        SELECT new org.core.otass.application.dto.reportes.ReporteTrabajoCanceladoDTO(
            ord.numeroOrden,
            cua.nombreCuadrilla,
            CONCAT(
                COALESCE(enc.primerNombre, ''), ' ',
                COALESCE(enc.segundoNombre, ''), ' ',
                COALESCE(enc.apellidoPaterno, ''), ' ',
                COALESCE(enc.apellidoMaterno, '')
            ),
            COALESCE(mc.nombre, '-'),
            ord.fechaCreacion,
            ord.fechaModificacion,
            COALESCE(ord.numeroConexion, '0000000'),
            COALESCE(ord.usuarioReporta, '-'),
            ord.datosComplementariosDireccion,
            COALESCE(ord.motivoCancelacionTexto, '-')
        )
        FROM OrdenTrabajoEntity ord
        JOIN ord.ordenTrabajoCuadrilla otc
        JOIN otc.cuadrilla cua
        JOIN cua.encargado enc
        JOIN ord.eps eps
        JOIN ord.tipoServicio tps
        JOIN ord.servicio ser
        LEFT JOIN ord.motivoCancelacion mc
        WHERE ord.esEliminado = false
        AND ord.estadoOrdenTrabajo.codigo = '0004'
        AND eps.id = :#{#filtro.epsId}
        AND (:#{#filtro.fechaDesde} IS NULL OR ord.fechaCreacion >= :#{#filtro.fechaDesde})
        AND (:#{#filtro.fechaHasta} IS NULL OR ord.fechaCreacion <= :#{#filtro.fechaHasta})
        AND (:#{#filtro.tipoServicioId} IS NULL OR tps.id = :#{#filtro.tipoServicioId})
        AND (:servicioIds IS NULL OR ser.id IN :servicioIds)
        ORDER BY ord.fechaCreacion DESC
    """)
    List<ReporteTrabajoCanceladoDTO> obtenerReporteTrabajosCancelados(@Param("filtro") ReporteTrabajoRequestDTO filtro,
                                                                    @Param("servicioIds") List<Integer> servicioIds);


    //REPORTE TIEMPO ATENCION
    @Query("""
        SELECT new org.core.otass.application.dto.reportes.TiempoAtencionOrdenDTO(
            ord.numeroOrden,
            cua.nombreCuadrilla,
            CONCAT(
                COALESCE(enc.primerNombre, ''), ' ',
                COALESCE(enc.segundoNombre, ''), ' ',
                COALESCE(enc.apellidoPaterno, ''), ' ',
                COALESCE(enc.apellidoMaterno, '')
            ),
            COALESCE(ser.nombre, '-'),
            ord.fechaCreacion,
            (
                SELECT MIN(he.fechaCreacion)
                FROM HistorialEstadoOrdenTrabajoEntity he
                WHERE he.ordenTrabajo.id = ord.id
                AND he.estadoOrdenNuevo.codigo = '0002'
                AND he.estadoOrdenNuevo.identificador = 'O001'
            ),
            (
                SELECT CAST(COUNT(he) AS string)
                FROM HistorialEstadoOrdenTrabajoEntity he
                WHERE he.ordenTrabajo.id = ord.id
                AND he.estadoOrdenNuevo.codigo = '0008'
                AND he.estadoOrdenNuevo.identificador = 'O001'
            ),
            (
                SELECT MIN(he.fechaCreacion)
                FROM HistorialEstadoOrdenTrabajoEntity he
                WHERE he.ordenTrabajo.id = ord.id
                AND he.estadoOrdenNuevo.codigo = '0008'
                AND he.estadoOrdenNuevo.identificador = 'O001'
            ),
            (
                SELECT MAX(heo.fechaCreacion)
                FROM HistorialEventoOrdenTrabajoEntity heo
                JOIN EventoEntity ev ON heo.eventoId.id = ev.id
                WHERE heo.ordenTrabajoId = ord.id
                AND ev.codigo = '0003'
                AND ev.identificador = '002'
            )
        )
        FROM OrdenTrabajoEntity ord
        JOIN ord.ordenTrabajoCuadrilla otc
        JOIN otc.cuadrilla cua
        JOIN cua.encargado enc
        JOIN ord.eps eps
        JOIN ord.tipoServicio tps
        JOIN ord.servicio ser
        WHERE ord.esEliminado = false
        AND eps.id = :#{#filtro.epsId}
        AND (:#{#filtro.fechaDesde} IS NULL OR ord.fechaCreacion >= :#{#filtro.fechaDesde})
        AND (:#{#filtro.fechaHasta} IS NULL OR ord.fechaCreacion <= :#{#filtro.fechaHasta})
        AND (:#{#filtro.tipoServicioId} IS NULL OR tps.id = :#{#filtro.tipoServicioId})
        AND (:servicioIds IS NULL OR ser.id IN :servicioIds)
        ORDER BY ord.fechaCreacion DESC
    """)
    List<TiempoAtencionOrdenDTO> obtenerReporteTrabajosTiempoAtencion(
        @Param("filtro") ReporteTrabajoRequestDTO filtro,
        @Param("servicioIds") List<Integer> servicioIds
    );

    // TIEMPO DE TRASLADO DE UNIDADES
    @Query("""
        SELECT new org.core.otass.application.dto.reportes.ReporteTrasladoUnidadDTO(
            ord.numeroOrden,
            ord.fechaCreacion,
            COALESCE(ord.numeroConexion, '0000000'),
            COALESCE(ser.nombre, '-'),
            cua.nombreCuadrilla,
            tpc.nombre,
            mov.nombre,
            (
                SELECT MIN(he.fechaCreacion)
                FROM HistorialEstadoOrdenTrabajoEntity he
                WHERE he.ordenTrabajo.id = ord.id
                    AND he.estadoOrdenNuevo.codigo = '0002'
                    AND he.estadoOrdenNuevo.identificador = 'O001'
            ),
            (
                SELECT MIN(he.fechaCreacion)
                FROM HistorialEstadoOrdenTrabajoEntity he
                WHERE he.ordenTrabajo.id = ord.id
                    AND he.estadoOrdenNuevo.codigo = '0008'
                    AND he.estadoOrdenNuevo.identificador = 'O001'
            ),
            '-' 
        )
        FROM OrdenTrabajoEntity ord
        JOIN ord.ordenTrabajoCuadrilla otc
        JOIN otc.cuadrilla cua
        JOIN cua.tipoCuadrilla tpc
        JOIN cua.tipoMovilidad mov
        JOIN ord.servicio ser
        JOIN ord.eps eps
        JOIN ord.tipoServicio tps
        WHERE ord.esEliminado = false
            AND eps.id = :#{#filtro.epsId}
            AND (:#{#filtro.fechaDesde} IS NULL OR ord.fechaCreacion >= :#{#filtro.fechaDesde})
            AND (:#{#filtro.fechaHasta} IS NULL OR ord.fechaCreacion <= :#{#filtro.fechaHasta})
            AND (:#{#filtro.tipoServicioId} IS NULL OR tps.id = :#{#filtro.tipoServicioId})
            AND (:servicioIds IS NULL OR ser.id IN :servicioIds)
        ORDER BY ord.fechaCreacion DESC
    """)
    List<ReporteTrasladoUnidadDTO> obtenerReporteTrasladoUnidad(    
        @Param("filtro") ReporteTrabajoRequestDTO filtro,
        @Param("servicioIds") List<Integer> servicioIds);



    @Query("""
        SELECT new org.core.otass.application.dto.IncidenciaResolucionDTO(
        ord.id,
        ord.numeroOrden,
        cua.nombreCuadrilla,
        ord.numeroConexion,
        COALESCE(ord.circuitoCliente, '-'),
        ser.nombre,
        ord.datosComplementariosDireccion,
        ord.fechaCreacion,
        (
            SELECT MIN(he.fechaCreacion)
            FROM HistorialEstadoOrdenTrabajoEntity he
            JOIN he.estadoOrdenNuevo me
            WHERE he.ordenTrabajo.id = ord.id
              AND me.codigo = '0003'
              AND me.identificador = 'O001'
        ),
        ord.fechaFinalizacion
        
        )
        FROM OrdenTrabajoEntity ord
        INNER JOIN ord.ordenTrabajoCuadrilla otc
        LEFT JOIN otc.cuadrilla cua
        LEFT JOIN ord.tipoOrden tpo
        LEFT JOIN ord.estadoOrdenTrabajo eot
        LEFT JOIN ord.eps eps
        LEFT JOIN ord.distrito dis
        LEFT JOIN ord.tipoServicio tps
        LEFT JOIN ord.servicio ser
        LEFT JOIN ord.supervisor sup
        LEFT JOIN ModoServicioEntity ms ON ser.modoServicio.id = ms.id
        WHERE eps.id = :#{#filtro.epsId}
            AND ms.codigo = 'I'
            AND (
                (eot.codigo='0006' AND eot.identificador = 'O001') OR
                (eot.codigo='0007' AND eot.identificador = 'O001')
            )
            AND ord.esEliminado = false
            AND (:#{#filtro.fechaDesde} IS NULL OR ord.fechaCreacion >= :#{#filtro.fechaDesde})
            AND (:#{#filtro.fechaHasta} IS NULL OR ord.fechaCreacion <= :#{#filtro.fechaHasta})
            AND (:#{#filtro.tipoServicioId} IS NULL OR tps.id = :#{#filtro.tipoServicioId})
            AND (:servicioIds IS NULL OR ser.id IN :servicioIds)
            ORDER BY ord.fechaCreacion DESC
    """)
    List<IncidenciaResolucionDTO> obtenerIncidenciasResolucion(
        @Param("filtro") ReporteDetalladoFiltroDTO filtro,
        @Param("servicioIds") List<Integer> servicioIds
    );

    @Query("""
        SELECT new org.core.otass.application.dto.EficienciaCuadrillaDetalleDTO(
        ord.id,
        ord.numeroOrden,
        cua.nombreCuadrilla,
        ord.numeroConexion,
        CONCAT(COALESCE(sup.primerNombre, ''), ' ', COALESCE(sup.apellidoPaterno, '')),
        tps.nombre,
        ser.nombre,
        ser.tiempoEstimadoAtencion,
        ord.fechaCreacion,
        ord.fechaInicio,
        ord.fechaFinalizacion,
        otc.fechaProgramacion,
        otc.fechaCreacion,
        eot.nombre as estadoOrdenTrabajoDescripcion
        )
        FROM OrdenTrabajoEntity ord
        LEFT JOIN ord.ordenTrabajoCuadrilla otc
        LEFT JOIN otc.cuadrilla cua
        LEFT JOIN ord.estadoOrdenTrabajo eot
        LEFT JOIN ord.eps eps
        LEFT JOIN ord.tipoServicio tps
        LEFT JOIN ord.servicio ser
        LEFT JOIN ord.supervisor sup
        WHERE eps.id = :#{#filtro.epsId}
            AND ord.esEliminado = false
            AND (
                (eot.codigo='0006' AND eot.identificador = 'O001') OR
                (eot.codigo='0007' AND eot.identificador = 'O001')
            )
            AND (:#{#filtro.fechaDesde} IS NULL OR ord.fechaCreacion >= :#{#filtro.fechaDesde})
            AND (:#{#filtro.fechaHasta} IS NULL OR ord.fechaCreacion <= :#{#filtro.fechaHasta})
            AND (:#{#filtro.tipoServicioId} IS NULL OR tps.id = :#{#filtro.tipoServicioId})
            AND (:servicioIds IS NULL OR ser.id IN :servicioIds)
            ORDER BY ord.fechaCreacion DESC
    """)
    List<EficienciaCuadrillaDetalleDTO> obtenerEficienciaCuadrillas(
        @Param("filtro") ReporteDetalladoFiltroDTO filtro
        ,@Param("servicioIds") List<Integer> servicioIds
    );

    @Query("""
            SELECT new org.core.otass.application.dto.reportes.ReporteOrdenesPendientesTurnoDTO(
            ord.id,
            ord.numeroOrden,
            cua.nombreCuadrilla,
            CONCAT(COALESCE(sup.primerNombre, ''), ' ', COALESCE(sup.apellidoPaterno, '')),
            tps.nombre,
            ser.nombre,
            ord.fechaCreacion,
            otc.fechaCreacion
            )
            FROM OrdenTrabajoEntity ord
            JOIN ord.ordenTrabajoCuadrilla otc
            JOIN otc.cuadrilla cua
            JOIN ord.estadoOrdenTrabajo eot
            JOIN ord.eps eps
            JOIN ord.tipoServicio tps
            JOIN ord.servicio ser
            LEFT JOIN ord.supervisor sup
            WHERE eps.id = :#{#filtro.epsId}
                AND otc.esEliminado = false
                AND (
                (eot.codigo='0002' AND eot.identificador = 'O001') OR
                (eot.codigo='0003' AND eot.identificador = 'O001') OR
                (eot.codigo='0008' AND eot.identificador = 'O001')
                )
                AND (:#{#filtro.fechaDesde} IS NULL OR ord.fechaCreacion >= :#{#filtro.fechaDesde})
                AND (:#{#filtro.fechaHasta} IS NULL OR ord.fechaCreacion <= :#{#filtro.fechaHasta})
                AND (:servicioIds IS NULL OR ser.id IN :servicioIds)
                ORDER BY ord.fechaCreacion DESC
        """)
    List<ReporteOrdenesPendientesTurnoDTO> obtenerOrdenesPendientesPorTurno(
        @Param("filtro") ReporteDetalladoFiltroDTO filtro
        ,@Param("servicioIds") List<Integer> servicioIds);

    //--------------------- TRAER DATOS DEL TECNICO ENCARGADO
    @Query(value = """
        SELECT 
            0 as nValorOrdenId,
            (SELECT nMaestroTipoId 
             FROM MaestroTipo 
             WHERE nEpsId = :epsId 
               AND cIdentificador = '23' 
               AND cCodigo = '001') AS nTipoValor,
            pxt.nPersonalId AS nPersonalId,
            ca.nCargoId AS nCargoId,
            CAST(
                DATEDIFF(SECOND, MIN(heo.dFechaCreacion), MAX(heo.dFechaCreacion)) / 3600.0 
                AS DECIMAL(10,2)
            ) AS nValorMedida,
            'hrs' AS cSufijo,
            ca.nCostoHH AS nCosto,
            CAST(
                CAST(
                    DATEDIFF(SECOND, MIN(heo.dFechaCreacion), MAX(heo.dFechaCreacion)) / 3600.0
                    AS DECIMAL(10,2)
                ) * ca.nCostoHH
                AS DECIMAL(10,2)
            ) AS nTotal
        FROM OrdenTrabajo ort
        INNER JOIN OrdenTrabajoCuadrilla otc 
            ON otc.nOrdenTrabajoId = ort.nOrdenTrabajoId 
           AND otc.bEsActual = 0
        INNER JOIN Cuadrilla cu 
            ON cu.nCuadrillaId = otc.nCuadrillaId
        INNER JOIN Personal pxt 
            ON pxt.nPersonalId = cu.nTecnicoEncargadoId
        INNER JOIN Cargo ca 
            ON pxt.nCargoId = ca.nCargoId
        INNER JOIN HistorialEventoOrdenTrabajo heo
            ON ort.nOrdenTrabajoId = heo.nOrdenTrabajoId 
        INNER JOIN Evento e
            ON e.nEventoId = heo.nEventoId 
           AND e.nEpsId = :epsId 
           AND e.cIdentificador = '002' 
           AND e.cCodigo IN ('0002','0004')
        WHERE ort.nEpsId = :epsId 
          AND ort.nOrdenTrabajoId = :ordenTrabajoId
        GROUP BY cu.nCuadrillaId, 
                 pxt.nPersonalId,
                 ca.nCargoId,
                 ca.nCostoHH
        """, nativeQuery = true)
    List<ValorOrdenDetalleProjection> obtenerTenicos(
        @Param("epsId") Integer epsId,
        @Param("ordenTrabajoId") Integer ordenTrabajoId
    );

    //--------------------- TRAER DATOS DEL MIEMBROS
    @Query(value = """
        SELECT 
            0 as nValorOrdenId,
            (SELECT nMaestroTipoId 
             FROM MaestroTipo 
             WHERE nEpsId = :epsId 
               AND cIdentificador = '23' 
               AND cCodigo = '001') AS nTipoValor,
            per.nPersonalId AS nPersonalId,
            ca.nCargoId AS nCargoId,
            CAST(
                DATEDIFF(SECOND, MIN(heo.dFechaCreacion), MAX(heo.dFechaCreacion)) / 3600.0 
                AS DECIMAL(10,2)
            ) AS nValorMedida,
            'hrs' AS cSufijo,
            ca.nCostoHH AS nCosto,
            CAST(
                CAST(
                    DATEDIFF(SECOND, MIN(heo.dFechaCreacion), MAX(heo.dFechaCreacion)) / 3600.0
                    AS DECIMAL(10,2)
                ) * ca.nCostoHH
                AS DECIMAL(10,2)
            ) AS nTotal
        FROM OrdenTrabajo ort
        INNER JOIN OrdenTrabajoCuadrilla otc 
            ON otc.nOrdenTrabajoId = ort.nOrdenTrabajoId 
           AND otc.bEsActual = 0
        INNER JOIN Cuadrilla cu 
            ON cu.nCuadrillaId = otc.nCuadrillaId
        INNER JOIN PersonalCuadrilla pxc 
            ON cu.nCuadrillaId = pxc.nCuadrillaId
        INNER JOIN Personal per 
            ON per.nPersonalId = pxc.nPersonalId
        INNER JOIN Cargo ca 
            ON per.nCargoId = ca.nCargoId
        INNER JOIN HistorialEventoOrdenTrabajo heo
            ON ort.nOrdenTrabajoId = heo.nOrdenTrabajoId 
        INNER JOIN Evento e
            ON e.nEventoId = heo.nEventoId 
           AND e.nEpsId = :epsId 
           AND e.cIdentificador = '002' 
           AND e.cCodigo IN ('0002','0004')
        WHERE ort.nEpsId = :epsId
          AND ort.nOrdenTrabajoId = :ordenTrabajoId
        GROUP BY cu.nCuadrillaId, 
                 per.nPersonalId,
                 ca.nCargoId,
                 ca.nCostoHH
        """, nativeQuery = true)
    List<ValorOrdenDetalleProjection> obtenerMiembros(
        @Param("epsId") Integer epsId,
        @Param("ordenTrabajoId") Integer ordenTrabajoId
    );
        
    @Query("""
            SELECT ord
            FROM OrdenTrabajoEntity ord
            WHERE ord.esEliminado = false
            AND ord.eps.id = :#{#filtro.epsId}
            AND (:#{#filtro.fechaDesde} IS NULL OR ord.fechaCreacion >= :#{#filtro.fechaDesde})
            AND (:#{#filtro.fechaHasta} IS NULL OR ord.fechaCreacion <= :#{#filtro.fechaHasta})
            AND (:estadoCalorIds IS NULL OR ord.estadoCalor.id IN :estadoCalorIds)
            ORDER BY ord.fechaCreacion DESC
                    """)
    List<OrdenTrabajoEntity> buscarOrdenesPorFiltro(
            @Param("filtro") ReporteCalorRequestDTO filtro,
            @Param("estadoCalorIds") List<Integer> estadoCalorIds);


    @Query(value = """
        SELECT 
            P.nValorOrdenId, P.cNroOrden,P.nLatitud,P.nLongitud, P.nCantidad, P.nTotalOrden, 
            C.cDescripcion, C.cValor2, V.nValorMedida, TRIM(M.cNombre) as cNombre, V.nTotal
        FROM (
            SELECT 
                V1.nValorOrdenId, O.nOrdenTrabajoId,O.nLatitud,O.nLongitud, O.cNroOrden, COUNT(1) as nCantidad, SUM(V2.nTotal) as nTotalOrden
            FROM OrdenTrabajo O
            INNER JOIN ValorOrdenTrabajo V1 ON O.nOrdenTrabajoId = V1.nOrdenTrabajoId
            INNER JOIN ValorOrdenTrabajoDetalle V2 ON V2.nValorOrdenId = V1.nValorOrdenId AND V2.bEsEliminado = 0
            INNER JOIN MaestroTipo M ON M.nMaestroTipoId = V2.nTipoValor AND M.cIdentificador = '23' AND M.cCodigo = '003'
            WHERE O.nEpsId = :epsId AND O.dFechaCreacion BETWEEN :fechaDesde AND :fechaHasta
            GROUP BY V1.nValorOrdenId, O.nOrdenTrabajoId, O.cNroOrden,O.nLatitud,O.nLongitud
        ) P
        LEFT JOIN (
            SELECT 
                cDescripcion, cValor2, 
                CAST(SUBSTRING(cValor, 1, CHARINDEX(',', cValor) - 1) AS INT) AS MinValue, 
                CAST(SUBSTRING(cValor, CHARINDEX(',', cValor) + 1, LEN(cValor)) AS INT) AS MaxValue
            FROM MaestroGeneral 
            WHERE nEpsId = :epsId AND cCodigo = 'R03' AND bEsEliminado = 0
        ) C ON P.nCantidad BETWEEN C.MinValue AND C.MaxValue
        INNER JOIN ValorOrdenTrabajoDetalle V ON V.nValorOrdenId = P.nValorOrdenId AND V.bEsEliminado = 0
        INNER JOIN MaestroTipo T ON T.nMaestroTipoId = V.nTipoValor AND T.cIdentificador = '23' AND T.cCodigo = '003'
        INNER JOIN Material M ON M.nMaterialId = V.nMaterialId AND M.nEpsId = :epsId
        """, nativeQuery = true)
    List<Object[]> buscarValorMaterialPorFechasYEps(
        @Param("epsId") Integer epsId,
        @Param("fechaDesde") Timestamp fechaDesde,
        @Param("fechaHasta") Timestamp fechaHasta
    );

    @Query("""
        SELECT new org.core.otass.application.dto.ordenes.OrdenTrabajoReferenciaDTO(
            o.id,
            o.numeroOrden,
            o.numeroConexion,
            o.tipoOrden.nombre,
            o.usuarioReporta,
            o.datosComplementariosDireccion
        )
        FROM OrdenTrabajoEntity o
        WHERE (o.numeroOrden = :valor OR o.numeroConexion = :valor)
        AND o.id <> :idPrincipal
        AND o.ordenPrincipal IS NULL
        AND o.eps.id = :epsId
        AND o.esEliminado = false
        AND NOT EXISTS (
            SELECT 1 FROM OrdenTrabajoEntity h
            WHERE h.ordenPrincipal = o
            AND h.ordenPrincipal.id <> :idPrincipal
        )
    """)
    List<OrdenTrabajoReferenciaDTO> findCandidatasParaAsignar(
            @Param("valor") String valor,
            @Param("idPrincipal") Integer idPrincipal,
            @Param("epsId") Integer epsId);

    @Query("""
        SELECT o.ordenPrincipal
        FROM OrdenTrabajoEntity o
        WHERE o.id = :idOrden
    """)
    Optional<OrdenTrabajoEntity> findOrdenPrincipalById(@Param("idOrden") Integer idOrden);

    @Query("""
        SELECT new org.core.otass.application.dto.ordenes.OrdenTrabajoReferenciaDTO(
            h.id,
            h.numeroOrden,
            h.numeroConexion,
            h.tipoOrden.nombre,
            h.usuarioReporta,
            h.datosComplementariosDireccion
        )
        FROM OrdenTrabajoEntity h
        WHERE h.ordenPrincipal.id = :idPadre
    """)
    List<OrdenTrabajoReferenciaDTO> findOrdenesHijasByIdPadre(@Param("idPadre") Integer idPadre);

    @Query("""
        SELECT 
            ord.id
        FROM OrdenTrabajoEntity ord
        WHERE ord.ordenPrincipal.id = :idPadre
    """)
    List<Integer> findIdsOrdenesHijasByIdPadre(@Param("idPadre") Integer idPadre);
}
