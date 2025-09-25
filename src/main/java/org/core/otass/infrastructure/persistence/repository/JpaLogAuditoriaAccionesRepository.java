package org.core.otass.infrastructure.persistence.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.core.otass.application.dto.AuditoriaDatosDTO;
import org.core.otass.application.dto.ListaAuditoriaDTO;
import org.core.otass.infrastructure.persistence.entity.AuditoriaLogEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaLogAuditoriaAccionesRepository extends JpaRepository<AuditoriaLogEntity, Integer> {
    @Query("""
                    SELECT new org.core.otass.application.dto.ListaAuditoriaDTO(
                a.id,
                accion.nombre,
                modulo.nombre,
                a.actividad,
                a.fechaCreacion,
                CONCAT(usuario.nombre, ' ', usuario.apellidoPaterno) as nombreUsuario,
                a.ip,
                a.imei,
                a.navegador
            )
            FROM AuditoriaLogEntity a
            JOIN a.accion accion
            JOIN a.modulo modulo
            JOIN a.usuarioRegistra usuario
            WHERE a.epsId = :epsId
                AND (:accionId IS NULL OR accion.id = :accionId)
                AND (:moduloId IS NULL OR modulo.id = :moduloId)
                AND (:fechaInicio IS NULL OR a.fechaCreacion >= :fechaInicio)
                AND (:fechaFin IS NULL OR a.fechaCreacion <= :fechaFin)
                AND (:usuarioId IS NULL OR usuario.id = :usuarioId)
            ORDER BY a.fechaCreacion DESC
                """)
    List<ListaAuditoriaDTO> findAllAuditoriaLogsDTO(@Param("epsId") Integer epsId,
            @Param("accionId") Integer accionId, @Param("moduloId") Integer moduloId,
            @Param("fechaInicio") LocalDateTime fechaInicio, @Param("fechaFin") LocalDateTime fechaFin,
            @Param("usuarioId") Integer usuarioId);


    @Query("""
                    SELECT new org.core.otass.application.dto.ListaAuditoriaDTO(
                a.id,
                accion.nombre,
                modulo.nombre,
                a.actividad,
                a.fechaCreacion,
                CONCAT(usuario.nombre, ' ', usuario.apellidoPaterno) as nombreUsuario,
                a.ip,
                a.imei,
                a.navegador
            )
            FROM AuditoriaLogEntity a
            JOIN a.accion accion
            JOIN a.modulo modulo
            JOIN a.usuarioRegistra usuario
            WHERE a.epsId = :epsId
                AND (:accionId IS NULL OR accion.id = :accionId)
                AND (:moduloId IS NULL OR modulo.id = :moduloId)
                AND (:fechaInicio IS NULL OR a.fechaCreacion >= :fechaInicio)
                AND (:fechaFin IS NULL OR a.fechaCreacion <= :fechaFin)
                AND (:usuarioId IS NULL OR usuario.id = :usuarioId)
            ORDER BY a.fechaCreacion DESC
                """)
    Page<ListaAuditoriaDTO> findAllAuditoriaLogsPaginadoDTO(@Param("epsId") Integer epsId,
            @Param("accionId") Integer accionId, @Param("moduloId") Integer moduloId,
            @Param("fechaInicio") LocalDateTime fechaInicio, @Param("fechaFin") LocalDateTime fechaFin,
            @Param("usuarioId") Integer usuarioId, Pageable pageable);

    @Query("""
            SELECT new org.core.otass.application.dto.AuditoriaDatosDTO(
                a.id,
                accion.nombre,
                modulo.nombre,
                a.actividad,
                a.fechaCreacion,
                CONCAT(usuario.nombre, ' ', usuario.apellidoPaterno) as usuarioRegistra,
                a.ip,
                a.imei,
                a.navegador,
                a.valorAnterior,
                a.valorNuevo,
                a.observacion
            )
            FROM AuditoriaLogEntity a
            JOIN a.accion accion
            JOIN a.modulo modulo
            JOIN a.usuarioRegistra usuario
            WHERE a.id = :idAuditoria
            """)
    List<AuditoriaDatosDTO> findAuditoriaLogById(@Param("idAuditoria") Integer idAuditoria);

}
