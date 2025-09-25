package org.core.otass.infrastructure.persistence.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.core.otass.application.dto.alarmas.AlarmaNotificacionResponseDTO;
import org.core.otass.application.dto.alarmas.AlarmaToListarCuadrillaResponseDTO;
import org.core.otass.application.dto.alarmas.AlarmasEnCuadrillaResponseDTO;
import org.core.otass.application.dto.alarmas.AlarmasEnOrdenesTrabajoResponseDTO;
import org.core.otass.application.dto.reportes.AlarmaGestionadaReporteDTO;
import org.core.otass.application.dto.reportes.ReporteDetalladoFiltroDTO;
import org.core.otass.infrastructure.persistence.entity.AlarmaEjecutadaCuadrillaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaAlarmaEjecutadaCuadrillaRepository extends JpaRepository<AlarmaEjecutadaCuadrillaEntity, Integer>{
    

    @Query("""
    SELECT NEW org.core.otass.application.dto.alarmas.AlarmaToListarCuadrillaResponseDTO(
        cua.id,
        cua.nombreCuadrilla,
        tpc.nombre,
        CONCAT(COALESCE(sup.primerNombre, ''), ' ', COALESCE(sup.segundoNombre, ''), ' ',
               COALESCE(sup.apellidoPaterno, ''), ' ', COALESCE(sup.apellidoMaterno, '')),
        col.nombre,
        col.rgb,
        ico.nombre,
        COUNT(*)
    )
    FROM AlarmaEjecutadaCuadrillaEntity aec
    JOIN aec.cuadrilla cua
    LEFT JOIN aec.estado est
    LEFT JOIN cua.tipoCuadrilla tpc
    LEFT JOIN cua.encargado sup
    LEFT JOIN cua.color col
    LEFT JOIN cua.icono ico
    LEFT JOIN cua.eps eps
    WHERE eps.id = :epsId
      AND est.codigo != '0001'
      AND est.identificador = 'O005'
      AND cua.esEliminado = false
      AND (:fechaDesde IS NULL OR aec.horaActivacion >= :fechaDesde)
      AND (:fechaHasta IS NULL OR aec.horaActivacion <= :fechaHasta)
      AND (:tipoCuadrillaId IS NULL OR tpc.id = :tipoCuadrillaId)
      AND (:cuadrillaId IS NULL OR cua.id = :cuadrillaId)

    GROUP BY cua.id, cua.nombreCuadrilla, tpc.nombre,
             sup.primerNombre, sup.segundoNombre, sup.apellidoPaterno, sup.apellidoMaterno,
             col.nombre, col.rgb, ico.nombre
    ORDER BY cua.id
    """)
    List<AlarmaToListarCuadrillaResponseDTO> obtenerAlarmasPorCuadrillasNoCorregidas(@Param("epsId") Integer epsId,
      @Param("tipoCuadrillaId") Integer tipoCuadrillaId, @Param("cuadrillaId") Integer cuadrillaId,
      @Param("fechaDesde") LocalDateTime fechaDesde, @Param("fechaHasta") LocalDateTime fechaHasta);


    @Query("""
    SELECT NEW org.core.otass.application.dto.alarmas.AlarmaToListarCuadrillaResponseDTO(
        cua.id,
        cua.nombreCuadrilla,
        tpc.nombre,
        CONCAT(COALESCE(sup.primerNombre, ''), ' ', COALESCE(sup.segundoNombre, ''), ' ',
               COALESCE(sup.apellidoPaterno, ''), ' ', COALESCE(sup.apellidoMaterno, '')),
        col.nombre,
        col.rgb,
        ico.nombre,
        COUNT(*)
    )
    FROM AlarmaEjecutadaCuadrillaEntity aec
    JOIN aec.cuadrilla cua
    LEFT JOIN aec.estado est
    LEFT JOIN cua.tipoCuadrilla tpc
    LEFT JOIN cua.encargado sup
    LEFT JOIN cua.color col
    LEFT JOIN cua.icono ico
    LEFT JOIN cua.eps eps
    WHERE eps.id = :epsId
      AND est.codigo != '0001'
      AND est.identificador = 'O005'
      AND cua.esEliminado = false
      AND (:fechaDesde IS NULL OR aec.horaActivacion >= :fechaDesde)
      AND (:fechaHasta IS NULL OR aec.horaActivacion <= :fechaHasta)
      AND (:tipoCuadrillaId IS NULL OR tpc.id = :tipoCuadrillaId)
      AND (:cuadrillaId IS NULL OR cua.id = :cuadrillaId)

    GROUP BY cua.id, cua.nombreCuadrilla, tpc.nombre,
             sup.primerNombre, sup.segundoNombre, sup.apellidoPaterno, sup.apellidoMaterno,
             col.nombre, col.rgb, ico.nombre
    ORDER BY cua.id
    """)
    Page<AlarmaToListarCuadrillaResponseDTO> obtenerAlarmasPorCuadrillasNoCorregidasPaginacion(@Param("epsId") Integer epsId,
      @Param("tipoCuadrillaId") Integer tipoCuadrillaId, @Param("cuadrillaId") Integer cuadrillaId,
      @Param("fechaDesde") LocalDateTime fechaDesde, @Param("fechaHasta") LocalDateTime fechaHasta, Pageable pageable);

    @Query("""
    SELECT NEW org.core.otass.application.dto.alarmas.AlarmaNotificacionResponseDTO(
        aec.id,
        cua.id,
        col.rgb,
        ico.nombre,
        cua.nombreCuadrilla,
        al.nombre,
        aec.horaActivacion,
        ord.numeroOrden,
        tpc.nombre,
        CONCAT(COALESCE(sup.primerNombre, ''), ' ', COALESCE(sup.segundoNombre, ''), ' ',
               COALESCE(sup.apellidoPaterno, ''), ' ', COALESCE(sup.apellidoMaterno, '')),
         (
            SELECT COUNT(*)
            FROM AlarmaEjecutadaCuadrillaEntity aec2
            LEFT JOIN aec2.cuadrilla cua2
            LEFT JOIN aec2.estado est2
            LEFT JOIN cua2.eps eps2
            WHERE cua2.id = cua.id
              AND eps2.id = :epsId
              AND est2.codigo != '0001'
              AND est2.identificador = 'O005'
              AND cua2.esEliminado = false
            GROUP BY aec2.cuadrilla
        ),
        aec.mantenerPantalla,
        est.nombre
            
    )
    FROM AlarmaEjecutadaCuadrillaEntity aec
    JOIN aec.cuadrilla cua
    LEFT JOIN aec.estado est
    LEFT JOIN aec.alarma al
    LEFT JOIN cua.tipoCuadrilla tpc
    LEFT JOIN aec.ordenTrabajo ord
    LEFT JOIN cua.encargado sup
    LEFT JOIN cua.color col
    LEFT JOIN cua.icono ico
    LEFT JOIN cua.eps eps
    WHERE eps.id = :epsId
      AND (est.codigo = '0003' OR aec.mantenerPantalla = true)
      AND est.identificador = 'O005'
      AND cua.esEliminado = false
    ORDER BY aec.horaActivacion DESC
    """)
    List<AlarmaNotificacionResponseDTO> obtenerAlarmasPorCuadrillasPendiente(@Param("epsId") Integer epsId);

    @Query("""
    SELECT NEW org.core.otass.application.dto.alarmas.AlarmasEnCuadrillaResponseDTO(
        aec.id,
        al.nombre,
        est.nombre,
        aec.accionesCorrectivas,
        aec.horaActivacion,
        aec.fechaCorrecion,
        aec.mantenerPantalla
    )
    FROM AlarmaEjecutadaCuadrillaEntity aec
    JOIN aec.cuadrilla cua
    JOIN aec.estado est
    JOIN aec.alarma al
    LEFT JOIN cua.eps eps
    WHERE eps.id = :epsId
      AND cua.id = :cuadrillaId
      AND aec.ordenTrabajo IS NULL
      AND cua.esEliminado = false
    """)
    List<AlarmasEnCuadrillaResponseDTO> obtenerAlarmasCuadrillasDetalle(@Param("cuadrillaId") Integer cuadrillaId,
      @Param("epsId") Integer epsId);


      
    @Query("""
    SELECT NEW org.core.otass.application.dto.alarmas.AlarmasEnOrdenesTrabajoResponseDTO(
        aec.id,
        ord.numeroOrden,
        ord.numeroConexion,
        al.nombre,
        est.nombre,
        aec.accionesCorrectivas,
        aec.horaActivacion,
        aec.fechaCorrecion,
        aec.mantenerPantalla
    )
    FROM AlarmaEjecutadaCuadrillaEntity aec
    JOIN aec.cuadrilla cua
    JOIN aec.estado est
    JOIN aec.alarma al
    JOIN aec.ordenTrabajo ord
    LEFT JOIN cua.eps eps
    WHERE eps.id = :epsId
      AND cua.id = :cuadrillaId
      AND ord IS NOT NULL
      AND cua.esEliminado = false
    """)
    List<AlarmasEnOrdenesTrabajoResponseDTO> obtenerAlarmasOrdenTrabajoDetalle(@Param("cuadrillaId") Integer cuadrillaId,
      @Param("epsId") Integer epsId);

    @Query("""
        SELECT NEW org.core.otass.application.dto.reportes.AlarmaGestionadaReporteDTO(
            aec.id,
            ord.numeroOrden,
            al.nombre,
            cua.nombreCuadrilla,
            CONCAT(COALESCE(sup.primerNombre, ''), ' ', COALESCE(sup.segundoNombre, ''), ' ',
                COALESCE(sup.apellidoPaterno, ''), ' ', COALESCE(sup.apellidoMaterno, '')),
            aec.horaActivacion,
            est.nombre,
            aec.fechaVisualizacion,
            CONCAT(COALESCE(uvi.nombre, ''), ' ', COALESCE(uvi.apellidoPaterno, ''), ' ',
                COALESCE(uvi.apellidoMaterno, '')),
            aec.fechaCorrecion,
            CONCAT(COALESCE(uco.nombre, ''), ' ', COALESCE(uco.apellidoPaterno, ''), ' ',
                COALESCE(uco.apellidoMaterno, '')),
            aec.accionesCorrectivas
        )
        FROM AlarmaEjecutadaCuadrillaEntity aec
        JOIN aec.cuadrilla cua
        JOIN aec.estado est
        JOIN aec.alarma al
        LEFT JOIN aec.usuarioVisualiza uvi
        LEFT JOIN aec.usuarioCorrectiva uco
        LEFT JOIN cua.encargado sup
        JOIN aec.ordenTrabajo ord
        LEFT JOIN cua.eps eps
        WHERE eps.id = :#{#filtro.epsId}
          AND ord IS NOT NULL
          AND cua.esEliminado = false
          AND ord.esEliminado = false
          AND (:#{#filtro.fechaDesde} IS NULL OR ord.fechaCreacion >= :#{#filtro.fechaDesde})
          AND (:#{#filtro.fechaHasta} IS NULL OR ord.fechaCreacion <= :#{#filtro.fechaHasta})
        ORDER BY ord.fechaCreacion DESC
        """)
        List<AlarmaGestionadaReporteDTO> consultaAlarmasOrdenTrabajoDetalle(@Param("filtro") ReporteDetalladoFiltroDTO filtro);

      }
