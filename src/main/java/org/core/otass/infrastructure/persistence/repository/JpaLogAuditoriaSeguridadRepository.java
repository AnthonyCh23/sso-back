package org.core.otass.infrastructure.persistence.repository;

import java.time.LocalDateTime;

import org.core.otass.application.dto.LogAuditoriaSeguridadResponseDTO;
import org.core.otass.infrastructure.persistence.entity.AuditoriaSeguridadLogEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaLogAuditoriaSeguridadRepository extends JpaRepository<AuditoriaSeguridadLogEntity, Integer> {

    @Query("""
            SELECT new org.core.otass.application.dto.LogAuditoriaSeguridadResponseDTO(
                a.id,
                accion.nombre,
                modulo.nombre,
                a.actividad,
                a.fechaCreacion,
                CONCAT(usuario.nombre, ' ', usuario.apellidoPaterno) as nombreUsuario,
                a.ip,
                a.imei,
                a.navegador,
                a.observacion,
                a.valorAnterior,
                a.valorNuevo
            )
            FROM AuditoriaSeguridadLogEntity a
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
    Page<LogAuditoriaSeguridadResponseDTO> obtenerDatosAuditoriaSeguridad(
        @Param("epsId") Integer epsId,
        @Param("moduloId") Integer moduloId,
        @Param("accionId") Integer accionId,
        @Param("fechaInicio") LocalDateTime fechaInicio,
        @Param("fechaFin") LocalDateTime fechaFin,
        @Param("usuarioId") Integer usuarioId,
        Pageable pageable
    );
}
