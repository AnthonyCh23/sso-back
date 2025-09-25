package org.core.otass.infrastructure.auditoria;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.core.otass.application.service.LogAuditoriaAccionesService;
import org.core.otass.application.util.Constantes;
import org.core.otass.infrastructure.config.security.JwtAuthenticatedUser;
import org.core.otass.infrastructure.persistence.entity.MaestroTipoEntity;
import org.core.otass.infrastructure.persistence.entity.UsuarioEntity;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroTipoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaUsuarioRepository;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Aspect
@Component
@RequiredArgsConstructor
public class AuditoriaAspect {
    private final LogAuditoriaAccionesService logService;
    private final JpaMaestroTipoRepository maestroTipoRepository;
    private final JpaUsuarioRepository jpaUsuarioRepository;
    @AfterReturning(pointcut = "@annotation(auditable)", returning = "result")
    public void auditarOperacion(JoinPoint joinPoint, Auditable auditable, Object result) {
        try {
            Integer idUsuario = JwtAuthenticatedUser.getIdUsuario();
            Integer epsId = jpaUsuarioRepository.obtenerEpsIdPorUsuarioId(idUsuario).orElse(null);

            String ip = JwtAuthenticatedUser.getIp();
            String imei = JwtAuthenticatedUser.getImei();
            String navegador = JwtAuthenticatedUser.getNavegador();

            // Construimos el usuario solo con ID
            UsuarioEntity usuario = new UsuarioEntity();
            usuario.setId(idUsuario);

            MaestroTipoEntity accion = maestroTipoRepository
                    .findByEpsIdAndCodigoAndIdentificadorAndEsEliminadoFalse(epsId, auditable.accion(), Constantes.IDENTIFICADOR_ACCION)
                    .orElse(null);

            MaestroTipoEntity modulo = AuditoriaContext.getModulo()
                    .orElseGet(() -> maestroTipoRepository.findByEpsIdAndCodigoAndIdentificadorAndEsEliminadoFalse(epsId, auditable.modulo(), Constantes.IDENTIFICADOR_MODULO)
                            .orElse(null));

            logService.registrarAuditoria(
                    epsId,
                    accion,
                    modulo,
                    auditable.actividad(),
                    usuario,
                    ip,
                    imei,
                    navegador,
                    "",
                    AuditoriaContext.getValorAnterior().orElse(null),
                    AuditoriaContext.getValorNuevo().orElse(null));
        } finally {
            AuditoriaContext.clear();
        }
    }
}
