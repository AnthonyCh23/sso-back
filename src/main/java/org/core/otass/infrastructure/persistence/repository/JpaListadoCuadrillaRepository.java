package org.core.otass.infrastructure.persistence.repository;

import java.util.List;

import org.core.otass.application.dto.ListadoCuadrillaSimpleDTO;
import org.core.otass.application.dto.mantenimiento.ListarMantenimientoCuadrillaDTO;
import org.core.otass.infrastructure.persistence.entity.CuadrillaOrdenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface JpaListadoCuadrillaRepository extends JpaRepository<CuadrillaOrdenEntity, Integer> {

    @Query("""
                SELECT DISTINCT new org.core.otass.application.dto.ListadoCuadrillaSimpleDTO(
                    cua.id,
                    cua.nombreCuadrilla,
                    CONCAT(COALESCE(enc.primerNombre, ''), ' ', COALESCE(enc.segundoNombre, ''), ' ',
                           COALESCE(enc.apellidoPaterno, ''), ' ', COALESCE(enc.apellidoMaterno, '')),
                    tpc.nombre,
                    co.nombre,
                    co.rgb,
                    ic.nombre,
                    tpm.nombre,
                    cua.fechaCreacion
                )
                FROM CuadrillaOrdenEntity cua
                JOIN cua.encargado enc
                JOIN cua.tipoCuadrilla tpc
                JOIN cua.color co
                JOIN cua.icono ic
                JOIN cua.tipoMovilidad tpm
                LEFT JOIN OrdenTrabajoCuadrillaEntity otc ON cua.id = otc.cuadrilla.id
                LEFT JOIN OrdenTrabajoEntity ot ON otc.ordenTrabajo.id = ot.id
                LEFT JOIN ServicioEntity srv ON ot.servicio.id = srv.id
                LEFT JOIN ModoServicioEntity ms ON srv.modoServicio.id = ms.id
                JOIN cua.eps eps
                WHERE cua.esEliminado = false
                  AND eps.id = :epsId
                  AND (:tipoCuadrillaId IS NULL OR tpc.id = :tipoCuadrillaId)
                  AND (:tipoMovilidadId IS NULL OR tpm.id = :tipoMovilidadId)
                  AND (:tipoServicioId IS NULL OR ms.id = :tipoServicioId)
                  AND (:cuadrillaId IS NULL OR cua.id = :cuadrillaId)
                  AND (:personalId IS NULL OR enc.id = :personalId)
                ORDER BY cua.fechaCreacion DESC
            """)
    List<ListadoCuadrillaSimpleDTO> obtenerListadoCuadrillaConFiltros(
            @Param("epsId") Integer epsId,
            @Param("tipoCuadrillaId") Integer tipoCuadrillaId,
            @Param("tipoServicioId") Integer tipoServicioId,
            @Param("tipoMovilidadId") Integer tipoMovilidadId,
            @Param("cuadrillaId") Integer cuadrillaId,
            @Param("personalId") Integer personalId);


    @Query("""
                SELECT DISTINCT new org.core.otass.application.dto.ListadoCuadrillaSimpleDTO(
                    cua.id,
                    cua.nombreCuadrilla,
                    CONCAT(COALESCE(enc.primerNombre, ''), ' ', COALESCE(enc.segundoNombre, ''), ' ',
                           COALESCE(enc.apellidoPaterno, ''), ' ', COALESCE(enc.apellidoMaterno, '')),
                    tpc.nombre,
                    co.nombre,
                    co.rgb,
                    ic.nombre,
                    tpm.nombre,
                    cua.fechaCreacion
                )
                FROM CuadrillaOrdenEntity cua
                JOIN cua.encargado enc
                JOIN cua.tipoCuadrilla tpc
                JOIN cua.color co
                JOIN cua.icono ic
                JOIN cua.tipoMovilidad tpm
                LEFT JOIN OrdenTrabajoCuadrillaEntity otc ON cua.id = otc.cuadrilla.id
                LEFT JOIN OrdenTrabajoEntity ot ON otc.ordenTrabajo.id = ot.id
                LEFT JOIN ServicioEntity srv ON ot.servicio.id = srv.id
                LEFT JOIN ModoServicioEntity ms ON srv.modoServicio.id = ms.id
                JOIN cua.eps eps
                WHERE cua.esEliminado = false
                  AND eps.id = :epsId
                  AND (:tipoCuadrillaId IS NULL OR tpc.id = :tipoCuadrillaId)
                  AND (:tipoMovilidadId IS NULL OR tpm.id = :tipoMovilidadId)
                  AND (:tipoServicioId IS NULL OR ms.id = :tipoServicioId)
                  AND (:cuadrillaId IS NULL OR cua.id = :cuadrillaId)
                  AND (:personalId IS NULL OR enc.id = :personalId)
                ORDER BY cua.fechaCreacion DESC
            """)
    Page<ListadoCuadrillaSimpleDTO> obtenerListadoCuadrillaConFiltrosPaginado(
            @Param("epsId") Integer epsId,
            @Param("tipoCuadrillaId") Integer tipoCuadrillaId,
            @Param("tipoServicioId") Integer tipoServicioId,
            @Param("tipoMovilidadId") Integer tipoMovilidadId,
            @Param("cuadrillaId") Integer cuadrillaId,
            @Param("personalId") Integer personalId,
            Pageable pageable);


            
    @Query("""
            SELECT DISTINCT new org.core.otass.application.dto.ListadoCuadrillaSimpleDTO(
                cua.id,
                cua.nombreCuadrilla,
                CONCAT(COALESCE(enc.primerNombre, ''), ' ', COALESCE(enc.segundoNombre, ''), ' ',
                       COALESCE(enc.apellidoPaterno, ''), ' ', COALESCE(enc.apellidoMaterno, '')),
                tpc.nombre,
                co.nombre,
                co.rgb,
                ic.nombre,
                tpm.nombre,
                cua.fechaCreacion
            )
            FROM CuadrillaOrdenEntity cua
            JOIN cua.encargado enc
            JOIN cua.tipoCuadrilla tpc
            JOIN cua.color co
            JOIN cua.icono ic
            JOIN cua.tipoMovilidad tpm
            LEFT JOIN OrdenTrabajoCuadrillaEntity otc ON cua.id = otc.cuadrilla.id
            LEFT JOIN OrdenTrabajoEntity ot ON otc.ordenTrabajo.id = ot.id
            LEFT JOIN ServicioEntity srv ON ot.servicio.id = srv.id
            LEFT JOIN ModoServicioEntity ms ON srv.modoServicio.id = ms.id
            JOIN cua.eps eps
            WHERE cua.esEliminado = false
              AND eps.id = :epsId
              AND (:tipoCuadrillaId IS NULL OR tpc.id = :tipoCuadrillaId)
              AND (:tipoMovilidadId IS NULL OR tpm.id = :tipoMovilidadId)
              AND (:tipoServicioId IS NULL OR ms.id = :tipoServicioId)
              AND (:cuadrillaId IS NULL OR cua.id = :cuadrillaId)
              AND (:personalId IS NULL OR enc.id = :personalId)
            ORDER BY cua.fechaCreacion DESC
        """)
    List<ListadoCuadrillaSimpleDTO> obtenerListadoCuadrillaConFiltrosList(
            @Param("epsId") Integer epsId,
            @Param("tipoCuadrillaId") Integer tipoCuadrillaId,
            @Param("tipoServicioId") Integer tipoServicioId,
            @Param("tipoMovilidadId") Integer tipoMovilidadId,
            @Param("cuadrillaId") Integer cuadrillaId,
            @Param("personalId") Integer personalId);

    @Query("""
                SELECT DISTINCT new org.core.otass.application.dto.mantenimiento.ListarMantenimientoCuadrillaDTO(
                    cua.id,
                    cua.nombreCuadrilla,
                    CONCAT(COALESCE(enc.primerNombre, ''), ' ', COALESCE(enc.segundoNombre, ''), ' ',
                           COALESCE(enc.apellidoPaterno, ''), ' ', COALESCE(enc.apellidoMaterno, '')),
                    tpc.nombre,
                    co.nombre,
                    co.rgb,
                    ic.nombre,
                    cua.fechaCreacion
                )
                FROM CuadrillaOrdenEntity cua
                JOIN cua.encargado enc
                JOIN cua.tipoCuadrilla tpc
                JOIN cua.color co
                JOIN cua.icono ic
                LEFT JOIN OrdenTrabajoCuadrillaEntity otc ON cua.id = otc.cuadrilla.id
                LEFT JOIN OrdenTrabajoEntity ot ON otc.ordenTrabajo.id = ot.id
                LEFT JOIN ServicioEntity srv ON ot.servicio.id = srv.id
                LEFT JOIN ModoServicioEntity ms ON srv.modoServicio.id = ms.id
                JOIN cua.eps eps
                WHERE cua.esEliminado = false
                  AND eps.id = :epsId
                  AND (:tipoCuadrillaId IS NULL OR tpc.id = :tipoCuadrillaId)
                  AND (:cuadrillaId IS NULL OR cua.id = :cuadrillaId)
                  AND (:personalId IS NULL OR enc.id = :personalId)
                ORDER BY cua.fechaCreacion DESC
            """)
    Page<ListarMantenimientoCuadrillaDTO> obtenerListadoMantenimientoCuadrillaConFiltrosPaginado(
            @Param("epsId") Integer epsId,
            @Param("tipoCuadrillaId") Integer tipoCuadrillaId,
            @Param("cuadrillaId") Integer cuadrillaId,
            @Param("personalId") Integer personalId,
            Pageable pageable);

    @Query("""
                SELECT new org.core.otass.application.dto.ListadoCuadrillaSimpleDTO(
                    cua.id,
                    cua.nombreCuadrilla,
                    CONCAT(
                        COALESCE(enc.primerNombre, ''), ' ',
                        COALESCE(enc.segundoNombre, ''), ' ',
                        COALESCE(enc.apellidoPaterno, ''), ' ',
                        COALESCE(enc.apellidoMaterno, '')
                    ),
                    tipo.nombre,
                    color.nombre,
                    color.rgb,
                    icono.nombre,
                    tipoMovilidad.nombre,
                    cua.fechaCreacion
                )
                FROM CuadrillaOrdenEntity cua
                JOIN cua.encargado enc
                JOIN cua.tipoCuadrilla tipo
                JOIN cua.color color
                JOIN cua.icono icono
                JOIN cua.tipoMovilidad tipoMovilidad
                JOIN cua.eps eps
                WHERE cua.esEliminado = false
                  AND eps.id = :epsId
            """)
    List<ListadoCuadrillaSimpleDTO> obtenerListadoCuadrilla(@Param("epsId") Integer epsId);

}
