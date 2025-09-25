package org.core.otass.domain.repository;

import java.util.List;

import org.core.otass.infrastructure.persistence.projection.UbicacionCuadrillaProjection;
public interface UbicacionGpsRepository {
    List<UbicacionCuadrillaProjection> obtenerUbicacionCuadrillaPorEpsId(Integer epsId);
    UbicacionCuadrillaProjection obtenerUbicacionCuadrillaPorEpsIdYCuadrilla(Integer epsId, Integer cuadrillaId);
}

