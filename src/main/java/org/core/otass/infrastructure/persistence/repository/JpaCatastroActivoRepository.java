package org.core.otass.infrastructure.persistence.repository;

import java.util.List;

import org.core.otass.application.dto.catastro.CatastroListadoDTO;
import org.core.otass.application.dto.catastro.ListaCatastroRequestDTO;
import org.core.otass.infrastructure.persistence.entity.CatastroActivoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface JpaCatastroActivoRepository extends JpaRepository<CatastroActivoEntity, Integer> {
    boolean existsByCodigoCatastroAndIdNot(String codigoCatastro, int id);
    @Query("""
        SELECT new org.core.otass.application.dto.catastro.CatastroListadoDTO(
            c.id as id, 
            c.nroCatastro as nroCatastro, 
            c.codigoCatastro as codCatastro,
            ord.numeroOrden as nroOrden,
            activo.nombre as activoCatastro,
            estado.nombre as estadoCatastro,
            estado.color as colorEstado,
            c.fechaCreacion as fechaCreacion
        )
        FROM CatastroActivoEntity c
        JOIN c.ordenTrabajo ord
        JOIN c.tipoActivo activo
        JOIN c.maestroEstado estado
        JOIN ord.eps eps
        WHERE eps.id = :#{#filtro.epsId}
        AND (:#{#filtro.nroCatastro} IS NULL OR c.nroCatastro=:#{#filtro.nroCatastro})
        AND (:#{#filtro.codigoCatastro} IS NULL OR c.codigoCatastro = :#{#filtro.codigoCatastro})
        AND (:#{#filtro.numeroOrden} IS NULL OR ord.numeroOrden = :#{#filtro.numeroOrden})
        AND (:#{#filtro.activoCatastroId} IS NULL OR activo.id = :#{#filtro.activoCatastroId})
        AND (:#{#filtro.fechaDesde} IS NULL OR c.fechaCreacion >= :#{#filtro.fechaDesde})
        AND (:#{#filtro.fechaHasta} IS NULL OR c.fechaCreacion <= :#{#filtro.fechaHasta})
        AND (:#{#filtro.estadoCatastroId} IS NULL OR estado.id = :#{#filtro.estadoCatastroId})
        ORDER BY c.fechaCreacion DESC
    """)
    Page<CatastroListadoDTO> ListadoPaginadoCatastroActivo(
        @Param("filtro") ListaCatastroRequestDTO filtro, 
        Pageable pageable);

    @Query(value = """
                            SELECT
                ta.cNombre AS nombreActivo,
                c.cDescripcion AS descripcion,
                c.nLatitud AS latitud,
                c.nLongitud AS longitud,
                c.cDireccion AS direccion,
                c.cReferencia AS referencia,
                c.cSectorOperacional AS sectorOperacional,
                c.cActivoOrigen AS activoOrigen,
                c.dfechaIntervencion AS fechaIntervencion,
                c.cCodigoCatastro AS codigoCatastro,
                c.cDiametro1 AS diametro1,
                c.cDiametro2 AS diametro2,
                c.cProfundidad AS profundidad,
                m.cNombre AS nombreMaterial,
                c.cClase AS clase,
                e.cNombre AS nombreEstado,
                c.nN_emboquillados AS nEmboquillados,
                c.nVueltas_totales AS vueltasTotales,
                c.nVueltas_abierta AS vueltasAbierta,
                empl.cNombre AS nombreEmplazamiento,
                op.cNombre AS nombreOperatividad,
                c.cPresion_up AS presionUp,
                c.cPresion_down AS presionDown,
                o.cNroOrden AS numeroOrden,
                me.cNombre AS nombreMaestroEstado,
                me.cCodigo AS codigoMaestroEstado,
                c.cNroCatastro AS nroCatastro,
                ud1.cNombre AS nombreUnidadDiametro1,
                ud2.cNombre AS nombreUnidadDiametro2,
                d1.cDescripcion AS descripcionDiametroId1,
                d2.cDescripcion AS descripcionDiametroId2,
                cl.cDescripcion AS descripcionClaseId,
                c.nTipoActivoId AS idActivo,
                c.nLongitudActivo AS longitudActivo,
                tc.cNombre AS nombreTipoCatastro,
                p.cNombre AS nombrePavimento
            FROM CatastroActivos c
            LEFT JOIN OrdenTrabajo o ON c.nOrdenTrabajoId = o.nOrdenTrabajoId
            LEFT JOIN MaestroTipoActivo ta ON c.nTipoActivoId = ta.nTipoActivoId
            LEFT JOIN MaestroTipoActivo m ON c.nMaterialId = m.nTipoActivoId
            LEFT JOIN MaestroTipoActivo e ON c.nEstadoId = e.nTipoActivoId
            LEFT JOIN MaestroTipoActivo empl ON c.nEmplazamientoId = empl.nTipoActivoId
            LEFT JOIN MaestroTipoActivo op ON c.nOperatividadId = op.nTipoActivoId
            LEFT JOIN MaestroEstado me ON c.nMaestroEstadoId = me.nMaestroEstadoId
            LEFT JOIN MaestroTipoActivo ud1 ON c.nUnidadMedidaDiametro1Id = ud1.nTipoActivoId
            LEFT JOIN MaestroTipoActivo ud2 ON c.nUnidadMedidaDiametro2Id = ud2.nTipoActivoId
            LEFT JOIN MaestroTipoActivo d1 ON c.nDiametro1Id = d1.nTipoActivoId
            LEFT JOIN MaestroTipoActivo d2 ON c.nDiametro2Id = d2.nTipoActivoId
            LEFT JOIN MaestroTipoActivo cl ON c.nClaseId = cl.nTipoActivoId
            LEFT JOIN MaestroTipoActivo tc ON c.nTipoCatastro = tc.nTipoActivoId
            LEFT JOIN MaestroTipoActivo p ON c.nPavimentoId = p.nTipoActivoId
            WHERE c.nCatastroActivosId = :catastroId
            AND (c.bEsEliminado = 0 OR c.bEsEliminado IS NULL)
                        """, nativeQuery = true)
            List<Object[]> verDatosCatastroActivo(@Param("catastroId") Integer catastroId);

    @Query(value = """
        SELECT
            ta.cNombre AS nombreActivo,
            c.cDescripcion AS descripcion,
            c.nLatitud AS latitud,
            c.nLongitud AS longitud,
            c.cDireccion AS direccion,
            c.cReferencia AS referencia,
            c.cSectorOperacional AS sectorOperacional,
            c.cActivoOrigen AS activoOrigen,
            c.dfechaIntervencion AS fechaIntervencion,
            c.cCodigoCatastro AS codigoCatastro,
            c.cDiametro1 AS diametro1,
            c.cDiametro2 AS diametro2,
            c.cProfundidad AS profundidad,
            m.cNombre AS nombreMaterial,
            c.cClase AS clase,
            e.cNombre AS nombreEstado,
            c.nN_emboquillados AS nEmboquillados,
            c.nVueltas_totales AS vueltasTotales,
            c.nVueltas_abierta AS vueltasAbierta,
            empl.cNombre AS nombreEmplazamiento,
            op.cNombre AS nombreOperatividad,
            c.cPresion_up AS presionUp,
            c.cPresion_down AS presionDown,
            o.cNroOrden AS numeroOrden,
            me.cNombre AS nombreMaestroEstado,
            me.cCodigo AS codigoMaestroEstado,
            c.cNroCatastro AS nroCatastro,
            ud1.cNombre AS nombreUnidadDiametro1,
            ud2.cNombre AS nombreUnidadDiametro2,
            d1.cDescripcion AS descripcionDiametroId1,
            d2.cDescripcion AS descripcionDiametroId2,
            cl.cDescripcion AS descripcionClaseId,
            c.nTipoActivoId AS idActivo,
            c.nLongitudActivo AS longitudActivo,
            tc.cNombre AS nombreTipoCatastro,
            p.cNombre AS nombrePavimento
        FROM CatastroActivos c
        LEFT JOIN OrdenTrabajo o ON c.nOrdenTrabajoId = o.nOrdenTrabajoId
        LEFT JOIN MaestroTipoActivo ta ON c.nTipoActivoId = ta.nTipoActivoId
        LEFT JOIN MaestroTipoActivo m ON c.nMaterialId = m.nTipoActivoId
        LEFT JOIN MaestroTipoActivo e ON c.nEstadoId = e.nTipoActivoId
        LEFT JOIN MaestroTipoActivo empl ON c.nEmplazamientoId = empl.nTipoActivoId
        LEFT JOIN MaestroTipoActivo op ON c.nOperatividadId = op.nTipoActivoId
        LEFT JOIN MaestroEstado me ON c.nMaestroEstadoId = me.nMaestroEstadoId
        LEFT JOIN MaestroTipoActivo ud1 ON c.nUnidadMedidaDiametro1Id = ud1.nTipoActivoId
        LEFT JOIN MaestroTipoActivo ud2 ON c.nUnidadMedidaDiametro2Id = ud2.nTipoActivoId
        LEFT JOIN MaestroTipoActivo d1 ON c.nDiametro1Id = d1.nTipoActivoId
        LEFT JOIN MaestroTipoActivo d2 ON c.nDiametro2Id = d2.nTipoActivoId
        LEFT JOIN MaestroTipoActivo cl ON c.nClaseId = cl.nTipoActivoId
        LEFT JOIN MaestroTipoActivo tc ON c.nTipoCatastro = tc.nTipoActivoId
        LEFT JOIN MaestroTipoActivo p ON c.nPavimentoId = p.nTipoActivoId
        WHERE (c.dfechaIntervencion >= :fechaDesde OR :fechaDesde IS NULL)
        AND (c.dfechaIntervencion <= :fechaHasta OR :fechaHasta IS NULL)
        AND (o.cNroOrden = :numeroOrden OR :numeroOrden IS NULL)
        AND (c.bEsEliminado = 0 OR c.bEsEliminado IS NULL)
        """, nativeQuery = true)
    List<Object[]> buscarCatastroPorFechasYOrden(
        @Param("fechaDesde") java.sql.Timestamp fechaDesde,
        @Param("fechaHasta") java.sql.Timestamp fechaHasta,
        @Param("numeroOrden") String numeroOrden
    );
        
}