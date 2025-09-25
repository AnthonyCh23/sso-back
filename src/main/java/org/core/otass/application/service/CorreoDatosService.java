package org.core.otass.application.service;

import org.core.otass.application.dto.CorreoDatosDTO;
import org.core.otass.infrastructure.persistence.repository.JpaCorreoDatosRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CorreoDatosService {

    private final JpaCorreoDatosRepository jpaRepository;

    public CorreoDatosDTO obtenerDatosCorreoAsignar(Integer cuadrillaId, Integer epsId) {
        return jpaRepository.obtenerDatosCorreo(cuadrillaId,epsId);
    }
}
