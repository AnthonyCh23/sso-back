package org.core.otass.infrastructure.persistence.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.core.otass.application.dto.materiales.UltimoMovimientoDTO;
import org.core.otass.application.dto.movimientos.KardexMovimientoDTO;
import org.core.otass.infrastructure.persistence.entity.MaterialMovimientoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaMaterialMovimientoRepository extends JpaRepository<MaterialMovimientoEntity, Integer> {
    @Query("""
        SELECT new org.core.otass.application.dto.materiales.UltimoMovimientoDTO(
            m.id,
            m.nombre,
            m.unidadMedida.nombre,
            mm.cantidadSalida,
            mm.precioUnitario,
            mm.valor,
            mm.cantidadRequerida
        )
        FROM MaterialMovimientoEntity mm
        JOIN mm.movimientoAlmacen ma
        JOIN ma.eps e
        JOIN ma.almacen a
        JOIN mm.material m
        WHERE e.id = :epsId
        AND a.id = :almacenId
        AND LOWER(m.nombre) LIKE LOWER(CONCAT('%', :materialNombre, '%'))
        AND ma.fecha = (
            SELECT MAX(ma2.fecha)
            FROM MaterialMovimientoEntity mm2
            JOIN mm2.movimientoAlmacen ma2
            WHERE mm2.material.id = mm.material.id
        )
    """)
    List<UltimoMovimientoDTO> findUltimosMovimientosByNombre(
            @Param("epsId") Integer epsId,
            @Param("almacenId") Integer almacenId,
            @Param("materialNombre") String materialNombre
    );

    @Query("""
        SELECT new org.core.otass.application.dto.movimientos.KardexMovimientoDTO(
            mat.id,
            mov.almacen.id,
            mat.codigo,
            mat.nombre,
            mat.unidadMedida.nombre,
            mov.fecha,
            mov.numeroMovimientoAlmacen,
            mov.tipoMovimiento.nombre,
            CASE WHEN mov.tipoMovimiento.codigo = '0001' THEN m.cantidadSalida ELSE null END,
            CASE WHEN mov.tipoMovimiento.codigo = '0002' THEN m.cantidadSalida ELSE null END
        )
        FROM MaterialMovimientoEntity m
        JOIN m.movimientoAlmacen mov
        JOIN m.material mat
        WHERE mov.eps.id = :epsId
        AND mat.id = :matId
        AND mov.almacen.id = :almacenId
        ORDER BY mat.id, mov.almacen.id, mov.fecha ASC, mov.numeroMovimientoAlmacen ASC
        """)
    List<KardexMovimientoDTO> listarMovimientosKardex(
            @Param("epsId") Integer epsId, 
            @Param("almacenId") Integer almacenId, 
            @Param("matId") Integer matId);

    @Query("""
        SELECT new org.core.otass.application.dto.movimientos.KardexMovimientoDTO(
            mat.id,
            mov.almacen.id,
            mat.codigo,
            mat.nombre,
            mat.unidadMedida.nombre,
            mov.fecha,
            mov.numeroMovimientoAlmacen,
            mov.tipoMovimiento.nombre,
            CASE WHEN mov.tipoMovimiento.codigo = '0001' THEN m.cantidadSalida ELSE null END,
            CASE WHEN mov.tipoMovimiento.codigo = '0002' THEN m.cantidadSalida ELSE null END
        )
        FROM MaterialMovimientoEntity m
        JOIN m.movimientoAlmacen mov
        JOIN m.material mat
        WHERE mov.eps.id = :epsId
        AND mat.id = :matId
        AND mov.almacen.id = :almacenId
        AND mov.fecha >= :fechaInicio AND mov.fecha < :fechaFin
        ORDER BY mat.id, mov.almacen.id, mov.fecha ASC, mov.numeroMovimientoAlmacen ASC
    """)
    List<KardexMovimientoDTO> listarMovimientosKardexPorMes(
            @Param("epsId") Integer epsId,
            @Param("almacenId") Integer almacenId,
            @Param("matId") Integer matId,
            @Param("fechaInicio") LocalDateTime fechaInicio,
            @Param("fechaFin") LocalDateTime fechaFin);

}
