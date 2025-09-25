package org.core.otass.application.service;

import java.util.List;

import org.core.otass.application.dto.OrdenTipoListaDTO;
import org.core.otass.infrastructure.persistence.repository.JpaOrdenTipoRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrdenTipoService {

    private final JpaOrdenTipoRepository jpaOrdenTipoRepository;

    public List<OrdenTipoListaDTO> listarOrdenTipo(){
        return jpaOrdenTipoRepository.obtenerTiposOrdenes();
    }
}
