package org.core.otass.infrastructure.persistence.repository;
import java.time.LocalDateTime;
import java.util.List;

import org.core.otass.application.dto.ListaCalendarioCuadrillaDTO;
import org.core.otass.application.dto.OrdenRutaDTO;
import org.core.otass.application.dto.PersonalPorcentajeDTO;
import org.core.otass.application.dto.RutaCuadrillaDTO;
import org.core.otass.infrastructure.persistence.entity.OrdenTrabajoCuadrillaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaOrdenTrabajoCuadrillaRepository extends JpaRepository<OrdenTrabajoCuadrillaEntity, Integer> {
    @Query("""
        SELECT new org.core.otass.application.dto.OrdenRutaDTO(
            ordCua.id,
            ord.id,
            ord.numeroOrden,
            ord.cliente,
            ord.latitud,
            ord.longitud,
            ord.ubicacionReferencia,
            est.nombre,
            ord.fechaInicio,
            ord.fechaFinalizacion,
            ord.direccion,
            ROW_NUMBER() OVER(ORDER BY pri.codigo, ord.fechaCreacion),
            modoServ.nombre,
            ord.fechaCreacion,
            new org.core.otass.application.dto.SupervisorDTO(
                sup.id as id,
                CONCAT(COALESCE(sup.primerNombre, ''), ' ', COALESCE(sup.segundoNombre, ''),
                ' ', COALESCE(sup.apellidoPaterno, ''), ' ', COALESCE(sup.apellidoMaterno, '')) AS name
            ),
            est.color,
            col.rgb AS colorPrioridad,
            pri.nombre AS prioridad,
            ord.numeroConexion,
            ord.usuarioReporta,
            tipoServ.nombre AS tipoServicio,
            serv.nombre AS servicio
        ) 
        FROM OrdenTrabajoCuadrillaEntity ordCua
        JOIN ordCua.ordenTrabajo ord
        JOIN ord.estadoOrdenTrabajo est
        JOIN ordCua.cuadrilla cua
        JOIN cua.encargado per
        JOIN cua.tipoCuadrilla tipo
        JOIN ord.servicio serv
        JOIN ord.tipoServicio tipoServ
        JOIN serv.modoServicio modoServ
        JOIN ord.supervisor sup
        JOIN ord.prioridad pri
        JOIN pri.colorId col
        WHERE ordCua.esEliminado = false 
        AND ordCua.esActual = false
        AND (est.codigo='0002' OR est.codigo= '0008')
        AND cua.id = :nCuadrillaId
        ORDER BY pri.codigo, ord.fechaCreacion
    """)
    List<OrdenRutaDTO> obtenerOrdenesPorCuadrilla(Integer nCuadrillaId);    

    @Query(value = """
        SELECT gUbicacionReferencia.STAsText() 
        FROM OrdenTrabajo 
        WHERE nOrdenTrabajoId = :idOrdenTrabajo
    """, nativeQuery = true)
    String obtenerUbicacionReferencia(@Param("idOrdenTrabajo") Integer idOrdenTrabajo);

    @Query("""
        SELECT new org.core.otass.application.dto.RutaCuadrillaDTO(
            Gps.id,
            Movil.id,
            CuaMov.cuadrilla.id,
            Gps.fechaCreacion,
            Gps.latitud,
            Gps.longitud
        )
        FROM UbicacionGpsEntity Gps
        JOIN Gps.dispositivo Movil
        JOIN CuadrillaDispositivoEntity CuaMov ON CuaMov.dispositivo.id = Movil.id
        WHERE CuaMov.cuadrilla.id = :cuadrillaId
        AND Gps.fechaCreacion BETWEEN :fecDesde AND :fecHasta
        ORDER BY Gps.fechaCreacion ASC
    """)
    List<RutaCuadrillaDTO> obtenerRutaPorCuadrilla(@Param("cuadrillaId") Integer cuadrillaId,
                                                    @Param("fecDesde") LocalDateTime fecDesde,
                                                    @Param("fecHasta") LocalDateTime fecHasta);


    @Query("""
    SELECT new org.core.otass.application.dto.OrdenRutaDTO(
        ordCua.id,
        ord.id,
        ord.numeroOrden,
        ord.cliente,
        ord.latitud,
        ord.longitud,
        ord.ubicacionReferencia,
        est.nombre,
        ord.fechaInicio,
        ord.fechaFinalizacion,
        ord.direccion,
        ROW_NUMBER() OVER(ORDER BY ord.fechaCreacion),
        modoServ.nombre,
        ord.fechaCreacion,
        new org.core.otass.application.dto.SupervisorDTO(
                sup.id,
                CONCAT(COALESCE(sup.primerNombre, ''), ' ', COALESCE(sup.segundoNombre, ''),
                ' ', COALESCE(sup.apellidoPaterno, ''), ' ', COALESCE(sup.apellidoMaterno, ''))
        ),
        est.color,
        col.rgb AS colorPrioridad,
        pri.nombre AS prioridad,
        ord.numeroConexion,
        ord.usuarioReporta,
        tipoServ.nombre AS tipoServicio,
        serv.nombre AS servicio
    ) 
    FROM OrdenTrabajoCuadrillaEntity ordCua
    JOIN ordCua.ordenTrabajo ord
    JOIN ord.estadoOrdenTrabajo est
    JOIN ordCua.cuadrilla cua
    JOIN cua.encargado per
    JOIN cua.tipoCuadrilla tipo
    JOIN ord.tipoServicio tipoServ
    JOIN ord.servicio serv
    JOIN serv.modoServicio modoServ 
    JOIN ord.supervisor sup
    JOIN ord.prioridad pri
    JOIN pri.colorId col
    WHERE cua.id = :nCuadrillaId
    AND (:tipoServicioId IS NULL OR modoServ.id = :tipoServicioId)
    AND (
        ord.fechaInicio BETWEEN :inicioDia AND :finDia OR
        ord.fechaFinalizacion BETWEEN :inicioDia AND :finDia OR
        ord.fechaCreacion BETWEEN :inicioDia AND :finDia OR
        ord.fechaModificacion BETWEEN :inicioDia AND :finDia)
    ORDER BY ord.fechaCreacion
    """)
    List<OrdenRutaDTO> obtenerOrdenesPorFechaConFiltro(@Param("nCuadrillaId") Integer nCuadrillaId,
        @Param("tipoServicioId") Integer tipoServicioId,  @Param("inicioDia") LocalDateTime inicioDia,
        @Param("finDia") LocalDateTime finDia);

    @Query("""
    SELECT new org.core.otass.application.dto.OrdenRutaDTO(
        ordCua.id,
        ord.id,
        ord.numeroOrden,
        ord.cliente,
        ord.latitud,
        ord.longitud,
        ord.ubicacionReferencia,
        est.nombre,
        ord.fechaInicio,
        ord.fechaFinalizacion,
        ord.direccion,
        ROW_NUMBER() OVER(ORDER BY ord.fechaCreacion),
        modoServ.nombre,
        ord.fechaCreacion,
        new org.core.otass.application.dto.SupervisorDTO(
                sup.id,
                CONCAT(COALESCE(sup.primerNombre, ''), ' ', COALESCE(sup.segundoNombre, ''),
                ' ', COALESCE(sup.apellidoPaterno, ''), ' ', COALESCE(sup.apellidoMaterno, ''))
        ),
        est.color,
        col.rgb AS colorPrioridad,
        pri.nombre AS prioridad,
        ord.numeroConexion,
        ord.usuarioReporta,
        tipoServ.nombre AS tipoServicio,
        serv.nombre AS servicio
    ) 
    FROM OrdenTrabajoCuadrillaEntity ordCua
    JOIN ordCua.ordenTrabajo ord
    JOIN ord.estadoOrdenTrabajo est
    JOIN ordCua.cuadrilla cua
    JOIN cua.encargado per
    JOIN cua.tipoCuadrilla tipo
    JOIN ord.tipoServicio tipoServ
    JOIN ord.servicio serv
    JOIN serv.modoServicio modoServ 
    JOIN ord.supervisor sup
    JOIN ord.prioridad pri
    JOIN pri.colorId col
    WHERE cua.id = :nCuadrillaId
    AND (:tipoServicioId IS NULL OR modoServ.id = :tipoServicioId)
    AND (
        (est.codigo != '0004' AND est.identificador = 'O001') AND
        (est.codigo != '0007' AND est.identificador = 'O001') AND
        (est.codigo != '0006' AND est.identificador = 'O001')
    )
    AND (
        (ord.fechaInicio IS NULL OR ord.fechaInicio NOT BETWEEN :inicioDia AND :finDia) OR
        (ord.fechaFinalizacion IS NULL OR ord.fechaFinalizacion NOT BETWEEN :inicioDia AND :finDia) OR
        (ord.fechaCreacion NOT BETWEEN :inicioDia AND :finDia) OR
        (ord.fechaModificacion IS NULL OR ord.fechaModificacion NOT BETWEEN :inicioDia AND :finDia)
    )
    ORDER BY ord.fechaCreacion
    """)
    List<OrdenRutaDTO> obtenerOrdenesPorEstadoConFiltro(@Param("nCuadrillaId") Integer nCuadrillaId,
        @Param("tipoServicioId") Integer tipoServicioId,  @Param("inicioDia") LocalDateTime inicioDia,
        @Param("finDia") LocalDateTime finDia);


    @Query("""
        SELECT new org.core.otass.application.dto.OrdenRutaDTO(
            ordCua.id,
            ord.id,
            ord.numeroOrden,
            ord.cliente,
            ord.latitud,
            ord.longitud,
            ord.ubicacionReferencia,
            est.nombre,
            ord.fechaInicio,
            ord.fechaFinalizacion,
            ord.direccion,
            ROW_NUMBER() OVER(ORDER BY ord.fechaCreacion),
            modoServ.nombre,
            ord.fechaCreacion,
            new org.core.otass.application.dto.SupervisorDTO(
                    sup.id,
                    CONCAT(COALESCE(sup.primerNombre, ''), ' ', COALESCE(sup.segundoNombre, ''),
                    ' ', COALESCE(sup.apellidoPaterno, ''), ' ', COALESCE(sup.apellidoMaterno, ''))
            ),
            est.color,
            col.rgb AS colorPrioridad,
            pri.nombre AS prioridad,
            ord.numeroConexion,
            ord.usuarioReporta,
            tipoServ.nombre AS tipoServicio,
            serv.nombre AS servicio
        ) 
        FROM OrdenTrabajoCuadrillaEntity ordCua
        JOIN ordCua.ordenTrabajo ord
        JOIN ord.estadoOrdenTrabajo est
        JOIN ordCua.cuadrilla cua
        JOIN cua.encargado per
        JOIN cua.tipoCuadrilla tipo
        JOIN ord.tipoServicio tipoServ
        JOIN ord.servicio serv
        JOIN serv.modoServicio modoServ 
        JOIN ord.supervisor sup
        JOIN ord.prioridad pri
        JOIN pri.colorId col
        WHERE cua.id = :nCuadrillaId
        AND (:tipoServicioId IS NULL OR modoServ.id = :tipoServicioId)
        ORDER BY ord.fechaCreacion
    """)
    List<OrdenRutaDTO> obtenerOrdenesPorCuadrillaConFiltro(@Param("nCuadrillaId") Integer nCuadrillaId,
        @Param("tipoServicioId") Integer tipoServicioId);

    @Query("""
        SELECT new org.core.otass.application.dto.PersonalPorcentajeDTO(
            sup.numeroTelefono,
            count(*)
        )
        FROM OrdenTrabajoCuadrillaEntity otc
        JOIN otc.ordenTrabajo ot
        JOIN ot.supervisor sup
        JOIN ot.estadoOrdenTrabajo eot
        WHERE sup.id = :personalId
        AND eot.id not in (4, 6, 7)
        GROUP BY sup.numeroTelefono
            """)
    PersonalPorcentajeDTO obtenerPorcentajeOrdenes(@Param("personalId") Integer personalId);


    List<OrdenTrabajoCuadrillaEntity> findByOrdenTrabajo_IdIn(List<Integer> ordenesIds);

    OrdenTrabajoCuadrillaEntity findByOrdenTrabajo_IdAndEsEliminadoFalse(Integer ordenTrabajoId);


    @Query("""
        SELECT new org.core.otass.application.dto.ListaCalendarioCuadrillaDTO(
            cua.id,
            cua.nombreCuadrilla,
            ord.id,
            ord.numeroOrden,
            ordCua.fechaProgramacion
        ) 
        FROM OrdenTrabajoCuadrillaEntity ordCua
        JOIN ordCua.ordenTrabajo ord
        JOIN ordCua.cuadrilla cua
        JOIN cua.eps eps
        WHERE eps.id = :nIdEps
        AND ordCua.esActual= false
        ORDER BY ordCua.fechaProgramacion
    """)
    List<ListaCalendarioCuadrillaDTO> listaCalendarioCuadrilla(@Param("nIdEps") Integer nIdEps);


    List<OrdenTrabajoCuadrillaEntity> findTopByOrdenTrabajo_IdAndEsEliminadoFalseOrderByFechaCreacionDesc(Integer ordenTrabajoId);

    @Query("""
        SELECT CASE WHEN COUNT(otc) > 0 THEN true ELSE false END
        FROM OrdenTrabajoCuadrillaEntity otc
        WHERE otc.cuadrilla.id = :cuadrillaId
        AND otc.esEliminado = false
        AND otc.ordenTrabajo.estadoOrdenTrabajo.codigo IN :codigos
        AND otc.ordenTrabajo.estadoOrdenTrabajo.identificador = 'O001'
    """)
    boolean existsCuadrillaConOrdenActiva(
            @Param("cuadrillaId") Integer cuadrillaId,
            @Param("codigos") List<String> codigos);


     @Query("""
        SELECT (
            ot.numeroOrden
        )
        FROM OrdenTrabajoCuadrillaEntity otc
        JOIN otc.ordenTrabajo ot
        WHERE otc.cuadrilla.id = :cuadrillaId
        AND otc.esEliminado = false
        AND otc.fechaProgramacion BETWEEN :inicioDelDia AND :finDelDia
    """)
    List<String> obtenerNumeroOrdenPorCuadrillaId(Integer cuadrillaId,
        LocalDateTime inicioDelDia,
        LocalDateTime finDelDia);

}
