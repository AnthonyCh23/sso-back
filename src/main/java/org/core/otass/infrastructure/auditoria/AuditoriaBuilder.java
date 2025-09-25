package org.core.otass.infrastructure.auditoria;

import org.core.otass.application.service.LogAuditoriaAccionesService;
import org.core.otass.infrastructure.persistence.entity.MaestroTipoEntity;
import org.core.otass.infrastructure.persistence.entity.UsuarioEntity;

import io.micrometer.common.lang.NonNull;
import lombok.Builder;

@Builder
public class AuditoriaBuilder {

    @NonNull private final LogAuditoriaAccionesService auditoriaService;
    @NonNull private final MaestroTipoEntity accion;
    @NonNull private final MaestroTipoEntity modulo;
    @NonNull private final UsuarioEntity usuario;
    private String actividad;
    private String ip;
    private String imei;
    private String navegador;
    private String observacion;
    private String valorAnterior;
    private String valorNuevo;

    public void buildAndLog() {
        auditoriaService.registrarAuditoria(
            usuario.getEpsId(),
            accion,
            modulo,
            actividad,
            usuario,
            ip,
            imei,
            navegador,
            observacion,
            valorAnterior,
            valorNuevo
        );
    }
}
