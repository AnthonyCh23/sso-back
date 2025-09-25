package org.core.otass.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.core.otass.application.dto.PersonalResponseDTO;
import org.core.otass.infrastructure.persistence.entity.PersonalEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaPersonalRepository extends JpaRepository<PersonalEntity, Integer>, JpaSpecificationExecutor<PersonalEntity> {
    Optional<PersonalEntity> findByIdAndEsEliminadoFalse(Integer id);
    Optional<PersonalEntity> findByIdAndEsEliminadoFalseAndEps_Id(Integer id, Integer epsId);
    List<PersonalEntity> findByEsEliminadoFalseAndEsResponsableCuadrillaTrueAndEps_Id(Integer epsId);
    List<PersonalEntity> findByEps_IdAndCargo_IdAndEsEliminadoFalse(Integer epsId, Integer cargoId);

    @Query("""
        SELECT new org.core.otass.application.dto.PersonalResponseDTO(
            pe.id as personalId,
            CONCAT(COALESCE(pe.primerNombre, ''), ' ', COALESCE(pe.segundoNombre, ''),
                ' ', COALESCE(pe.apellidoPaterno, ''), ' ', COALESCE(pe.apellidoMaterno, '')) as nombreCompleto,
            pe.numeroTelefono as celular,
            0.0 as porcentajeOrdenesFinalizadas
        )
        FROM PersonalEntity pe
        JOIN pe.eps eps
        WHERE pe.esResponsableCuadrilla = :esResponsable
        AND eps.id = :epsId
        AND pe.esEliminado = false
            """)
    List<PersonalResponseDTO> obtenerPersonal(@Param("esResponsable") Boolean esResponsable,
        @Param("epsId") Integer epsId);
    
    @Query("""
        SELECT new org.core.otass.application.dto.PersonalResponseDTO(
            pe.id as personalId,
            CONCAT(
                TRIM(COALESCE(pe.primerNombre, '')), ' ',
                TRIM(COALESCE(pe.segundoNombre, '')), ' ',
                TRIM(COALESCE(pe.apellidoPaterno, '')), ' ',
                TRIM(COALESCE(pe.apellidoMaterno, ''))
            ) as nombreCompleto,
            pe.numeroTelefono as celular,
            0.0 as porcentajeOrdenesFinalizadas
        )
        FROM PersonalEntity pe
        JOIN pe.eps eps
        WHERE pe.esResponsableCuadrilla = :esResponsable
        AND eps.id = :epsId
        AND pe.esEliminado = false
        AND pe.id NOT IN (
            SELECT c.encargado.id 
            FROM CuadrillaOrdenEntity c 
            WHERE c.esEliminado = false
            AND c.encargado IS NOT NULL
        )
    """)
    List<PersonalResponseDTO> obtenerPersonalDisponible(
            @Param("esResponsable") Boolean esResponsable,
            @Param("epsId") Integer epsId);
    
    @Query("""
        SELECT new org.core.otass.application.dto.PersonalResponseDTO(
            pe.id as personalId,
            CONCAT(
                TRIM(COALESCE(pe.primerNombre, '')), ' ',
                TRIM(COALESCE(pe.segundoNombre, '')), ' ',
                TRIM(COALESCE(pe.apellidoPaterno, '')), ' ',
                TRIM(COALESCE(pe.apellidoMaterno, ''))
            ) as nombreCompleto,
            pe.numeroTelefono as celular,
            0.0 as porcentajeOrdenesFinalizadas
        )
        FROM PersonalEntity pe
        JOIN pe.eps eps
        WHERE pe.esResponsableCuadrilla = :esResponsable
        AND eps.id = :epsId
        AND pe.esEliminado = false
        AND (
            pe.id NOT IN (
                SELECT c.encargado.id 
                FROM CuadrillaOrdenEntity c 
                WHERE c.esEliminado = false
                AND c.encargado IS NOT NULL
                AND c.id <> :idCuadrilla
            )
            OR pe.id = (
                SELECT c2.encargado.id
                FROM CuadrillaOrdenEntity c2
                WHERE c2.id = :idCuadrilla
            )
        )
    """)
    List<PersonalResponseDTO> obtenerPersonalDisponibleEdicion(
            @Param("esResponsable") Boolean esResponsable,
            @Param("epsId") Integer epsId,
            @Param("idCuadrilla") Integer idCuadrilla);

    @Query("""
        SELECT new org.core.otass.application.dto.PersonalResponseDTO(
            pe.id as personalId,
            CONCAT(
                TRIM(COALESCE(pe.primerNombre, '')), ' ',
                TRIM(COALESCE(pe.segundoNombre, '')), ' ',
                TRIM(COALESCE(pe.apellidoPaterno, '')), ' ',
                TRIM(COALESCE(pe.apellidoMaterno, ''))
            ) as nombreCompleto,
            pe.numeroTelefono as celular,
            0.0 as porcentajeOrdenesFinalizadas
        )
        FROM PersonalEntity pe
        JOIN pe.eps eps
        WHERE pe.esResponsableCuadrilla = :esResponsable
        AND eps.id = :epsId
        AND pe.correoNotificacion = :correo
        AND pe.esResponsableCuadrilla = true
        AND pe.esEliminado = false
    """)
    List<PersonalResponseDTO> obtenerPersonalPorCorreo(
            @Param("esResponsable") Boolean esResponsable,
            @Param("epsId") Integer epsId,
            @Param("correo") String correoNotificacion);
    
    @Query("""
        SELECT new org.core.otass.application.dto.PersonalResponseDTO(
            pe.id as personalId,
            CONCAT(COALESCE(pe.primerNombre, ''), ' ', COALESCE(pe.segundoNombre, ''),
                ' ', COALESCE(pe.apellidoPaterno, ''), ' ', COALESCE(pe.apellidoMaterno, '')) as nombreCompleto,
            pe.numeroTelefono as celular,
            0.0 as porcentajeOrdenesFinalizadas
        )
        FROM PersonalEntity pe
        JOIN pe.eps eps
        JOIN pe.cargo c
        WHERE eps.id = :epsId
        AND pe.esEliminado = false
        AND c.codigo = :codigoCargo
            """)
    List<PersonalResponseDTO> obtenerPersonalPorCargo(@Param("epsId") Integer epsId, String codigoCargo);

}
