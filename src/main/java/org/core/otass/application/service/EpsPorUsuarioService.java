package org.core.otass.application.service;

import java.util.List;

import org.core.otass.application.dto.EpsPorUsuarioListadoDTO;
import org.core.otass.infrastructure.persistence.repository.JpaEpsxUsuarioRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
@Service
@RequiredArgsConstructor
public class EpsPorUsuarioService {
    private final JpaEpsxUsuarioRepository jpaEpsxUsuarioRepository ;

    public List<EpsPorUsuarioListadoDTO> listarEpsPorUsuario(int usuarioId) {
        return jpaEpsxUsuarioRepository.obtenerListaEpsPorUsuario(usuarioId);
    }
}
