package org.core.otass.infrastructure.persistence.adapter;

import java.util.List;

import org.core.otass.domain.repository.UbicacionGpsRepository;
import org.core.otass.infrastructure.persistence.projection.UbicacionCuadrillaProjection;
import org.core.otass.infrastructure.persistence.repository.JpaUbicacionGpsRepository;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UbicacionGpsAdapter implements UbicacionGpsRepository {

    private final JpaUbicacionGpsRepository repository;

    @Override
    public List<UbicacionCuadrillaProjection> obtenerUbicacionCuadrillaPorEpsId(Integer epsId) {
        return repository.obtenerUbicacionCuadrillaPorEps(epsId);
    }

    @Override
    public UbicacionCuadrillaProjection obtenerUbicacionCuadrillaPorEpsIdYCuadrilla(Integer epsId, Integer cuadrillaId) {
        return repository.obtenerUbicacionCuadrillaPorEpsPorIdCuadrilla(epsId, cuadrillaId);
    }
}

