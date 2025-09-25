package org.core.otass.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.core.otass.application.dto.CuadrillaOrdenDTO;
import org.core.otass.application.dto.ListadoNombreCuadrillaDTO;
import org.core.otass.application.dto.cuadrillas.CuadrilaToNotificacionDTO;
import org.core.otass.infrastructure.persistence.entity.CuadrillaOrdenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaCuadrillaRepository extends JpaRepository<CuadrillaOrdenEntity, Integer> {
    Optional<CuadrillaOrdenEntity> findByIdAndEps_IdAndEsEliminadoFalse(Integer idCuadrilla, Integer epsId);
    Optional<CuadrillaOrdenEntity> findByNombreCuadrillaAndEps_IdAndEsEliminadoFalse(String nombreCuadrilla, Integer epsId);
    List<CuadrillaOrdenEntity> findByEps_IdAndEsEliminadoFalse(Integer epsId);
    Optional<CuadrillaOrdenEntity> findTopByEncargado_CorreoNotificacionAndEps_IdAndEsEliminadoFalseOrderByIdDesc(String correo, Integer epsId);
    List<CuadrillaOrdenEntity> findByTipoMovilidad_IdAndPlaca_IdAndEsEliminadoFalse(Integer tipoMovilidadId, Integer placaId);

     @Query("""
        SELECT new org.core.otass.application.dto.CuadrillaOrdenDTO(
            Cua.id AS IdCuadrilla, 
            Cua.nombreCuadrilla AS Cuadrilla, 
            CONCAT(COALESCE(Per.primerNombre, ''), ' ', COALESCE(Per.segundoNombre, ''),
                ' ', COALESCE(Per.apellidoPaterno, ''), ' ', COALESCE(Per.apellidoMaterno, '')) AS Encargado, 
            Tipo.nombre AS TipoCuadrilla, 
            Col.nombre AS Color, 
            Col.rgb AS RgbColor, 
            Icon.nombre AS Icono,
            Icon.link AS Link)
        FROM CuadrillaOrdenEntity Cua 
        join Cua.encargado Per
        join Cua.tipoCuadrilla Tipo
        join Cua.color Col
        join Cua.icono Icon
        WHERE Cua.id = :cuadrillaId
    """)
    CuadrillaOrdenDTO obtenerFiltradoCuadrillaOrden(@Param("cuadrillaId") Integer cuadrillaId);
    

    @Query("""
        SELECT new org.core.otass.application.dto.ListadoNombreCuadrillaDTO(
        coe.id,
        nombreCuadrilla
        )
        FROM CuadrillaOrdenEntity coe
        WHERE coe.eps.id = :epsId
        AND coe.esEliminado = false
            """)
    List<ListadoNombreCuadrillaDTO> obtenerNombresPorEpsId(@Param("epsId") Integer epsId);

    @Query("""
        SELECT NEW org.core.otass.application.dto.cuadrillas.CuadrilaToNotificacionDTO(
            col.rgb,
            ico.nombre,
            coe.nombreCuadrilla
        )
        FROM CuadrillaOrdenEntity coe
        JOIN coe.color col
        JOIN coe.icono ico
        WHERE coe.eps.id = :epsId
        AND coe.id = :cuadrillaId
        AND coe.esEliminado = false
            """)
    CuadrilaToNotificacionDTO obtenerParaNotificacion(@Param("epsId") Integer epsId,
        @Param("cuadrillaId") Integer cuadrillaId);
}
