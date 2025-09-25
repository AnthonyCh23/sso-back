package org.core.otass.application.service;

import java.util.List;

import org.core.otass.application.dto.EventoMovilResponseDTO;
import org.core.otass.application.dto.eventos.EventoToListRequestDTO;
import org.core.otass.infrastructure.config.security.JwtAuthenticatedUser;
import org.core.otass.infrastructure.persistence.repository.JpaEventoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaUsuarioRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EventoService {
    
    private final JpaEventoRepository jpaEventoRepository;
    private final JpaUsuarioRepository jpaUsuarioRepository;

    public ResponseEntity<?> listarEventos(EventoToListRequestDTO request){
        return ResponseEntity.ok(jpaEventoRepository.listarEventos(request.getEpsId(), request.getTipoAlarmaId()));
    }

    public List<EventoMovilResponseDTO> obtenerEventosMovil(String identificador, String codigo){
        Integer usuarioId = JwtAuthenticatedUser.getIdUsuario();
        Integer epsId = jpaUsuarioRepository.obtenerEpsIdPorUsuarioId(usuarioId).orElse(null);
        return jpaEventoRepository.listarEventosMovil(epsId, identificador, codigo);
    }
}
