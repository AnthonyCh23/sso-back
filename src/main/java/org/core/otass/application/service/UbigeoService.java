package org.core.otass.application.service;

import java.util.List;

import org.core.otass.application.dto.UbigeoDTO;
import org.core.otass.application.dto.UbigeoDetalleDTO;
import org.core.otass.infrastructure.persistence.repository.JpaUbigeoRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UbigeoService {

    private final JpaUbigeoRepository jpaRepository;


    public List<UbigeoDTO> listarDepartamentos() {
        return jpaRepository.obtenerUbigeoPorNivel(1);
    }

    public List<UbigeoDTO> listarProvinciasPorDepartamento(String departamentoId) {
        return jpaRepository.obtenerUbigeoPorNivelYParent(2, departamentoId);
    }

    public List<UbigeoDTO> listarDistritosPorProvincia(String provinciaId) {
        return jpaRepository.obtenerUbigeoPorNivelYParent(3, provinciaId);
    }

    public UbigeoDetalleDTO obtenerDetalleUbigeo(String codigoUbigeoCompleto) {
        return jpaRepository.obtenerDetallePorCodigo(codigoUbigeoCompleto);
    }
    
}
