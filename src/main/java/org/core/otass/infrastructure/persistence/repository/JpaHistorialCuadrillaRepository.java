package org.core.otass.infrastructure.persistence.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.core.otass.application.dto.HistorialCuadrillaResponseDTO;
import org.core.otass.infrastructure.persistence.entity.HistorialCuadrillaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaHistorialCuadrillaRepository extends JpaRepository<HistorialCuadrillaEntity, Integer> {


    List<HistorialCuadrillaEntity> findByCuadrilla_Id(Integer cuadrillaId);

    HistorialCuadrillaEntity findByCuadrilla_IdAndPersonal_IdAndFechaEliminacionIsNull(Integer cuadrillaId, Integer personalId);

     @Query("""
            SELECT new org.core.otass.application.dto.HistorialCuadrillaResponseDTO(
                ord.id as id,
                sup.id as personalId,
                CONCAT(COALESCE(sup.primerNombre, ''), ' ', COALESCE(sup.segundoNombre, ''),
                ' ', COALESCE(sup.apellidoPaterno, ''), ' ', COALESCE(sup.apellidoMaterno, '')) AS nombrePersona,
                cua.id as cuadrillaId,
                cua.nombreCuadrilla as nombreCuarilla,
                ord.esEncargado as esEncargado,
                ord.fechaCreacion as fechaCreacion,
                ord.fechaEliminacion as fechaEliminacion,
                ord.rol as rol
            )
            FROM HistorialCuadrillaEntity ord
            JOIN ord.personal sup
            JOIN ord.eps eps
            JOIN ord.cuadrilla cua
            WHERE 
            eps.id = :epsId
            AND (:idCuadrilla IS NULL OR cua.id = :idCuadrilla)
            AND (
            (:fechaDesde IS NULL OR ord.fechaEliminacion IS NULL OR ord.fechaEliminacion >= :fechaDesde)
            AND
            (:fechaHasta IS NULL OR ord.fechaCreacion <= :fechaHasta)
          )
                      ORDER BY ord.fechaCreacion DESC
                      """)
    Page<HistorialCuadrillaResponseDTO> obtenerListaHistorialConFiltros(@Param("idCuadrilla") Integer idCuadrilla,
            @Param("epsId") Integer epsId, 
            @Param("fechaDesde") LocalDateTime fechaDesde, @Param("fechaHasta") LocalDateTime fechaHasta, Pageable pageable);

    List<HistorialCuadrillaEntity> findByCuadrilla_IdAndCuadrilla_Eps_IdAndFechaEliminacionIsNull(Integer cuadrillaId, Integer epsId);

}
