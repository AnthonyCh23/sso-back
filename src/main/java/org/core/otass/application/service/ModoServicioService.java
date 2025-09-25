package org.core.otass.application.service;

import java.util.List;
import java.util.stream.Collectors;

import org.core.otass.application.dto.ModoServicioDTO;
import org.core.otass.infrastructure.persistence.repository.JpaModoServicioRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ModoServicioService {
    
    private final JpaModoServicioRepository modoServicioRepository;

    public List<ModoServicioDTO> obtenerPorEpsId(Integer epsId) {
        return modoServicioRepository.findByEpsId(epsId)
                .stream()
                .map(modo -> new ModoServicioDTO(
                        modo.getId(),
                        modo.getNombre(),
                        modo.getCodigo(),
                        modo.getDescripcion()))
                .collect(Collectors.toList());
    }
}
