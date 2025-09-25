package org.core.otass.application.service;

import org.core.otass.infrastructure.persistence.entity.EpsEntity;
import org.core.otass.infrastructure.persistence.entity.MaestroEstadoEntity;
import org.core.otass.infrastructure.persistence.entity.MaestroTipoEntity;
import org.core.otass.infrastructure.persistence.entity.PersonalEntity;
import org.core.otass.infrastructure.persistence.entity.ServicioEntity;
import org.core.otass.infrastructure.persistence.entity.TipoServicioEntity;
import org.core.otass.infrastructure.persistence.entity.UbigeoEntity;
import org.core.otass.infrastructure.persistence.entity.UsuarioEntity;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class OrdenTrabajoContext {
    MaestroTipoEntity tipoOrden;
    MaestroEstadoEntity estadoOrden;
    PersonalEntity supervisor;
    UbigeoEntity departamento;
    UbigeoEntity provincia;
    UbigeoEntity distrito;
    MaestroTipoEntity circuito;
    TipoServicioEntity tipoServicio;
    ServicioEntity servicio;
    EpsEntity eps;
    MaestroTipoEntity prioridad;
    MaestroTipoEntity modalidadAtencion;
    UsuarioEntity usuarioCreacion;
}
