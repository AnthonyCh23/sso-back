package org.core.otass.application.service;

import java.util.List;

import org.core.otass.application.dto.ListaTipoServicioDTO;
import org.core.otass.application.dto.MaestroEstadoDTO;
import org.core.otass.application.dto.MaestroTipoDTO;
import org.core.otass.application.dto.ServicioDTO;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroEstadoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroTipoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaServicioRepository;
import org.core.otass.infrastructure.persistence.repository.JpaTipoServicioRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CatalogoService {
    private final JpaMaestroTipoRepository jpaMaestroTipoRepository;
    private final JpaServicioRepository jpaServicioRepository;
    private final JpaMaestroEstadoRepository jpaMaestroEstadoRepository;
    private final JpaTipoServicioRepository jpaTipoServicioRepository;

    public List<MaestroTipoDTO> obtenerMaestroTipos(Integer epsId, String identificador) {
        return jpaMaestroTipoRepository.findByEpsIdAndIdentificadorAndEsEliminadoFalse(epsId, identificador);
    }

    public List<ServicioDTO> obtenerServicios(Integer tipoServicioId) {
        return jpaServicioRepository.obtenerServicioPorTipo(tipoServicioId);
    }

    public List<MaestroEstadoDTO> obtenerMaestroEstados(Integer epsId, String identificador) {
        return jpaMaestroEstadoRepository.findByEpsIdAndIdentificadorAndEsEliminadoFalse(epsId, identificador);
    }

    public List<MaestroEstadoDTO> obtenerMaestroEstadosAsignacion(Integer epsId, String identificador) {
        return jpaMaestroEstadoRepository.findByEpsIdAndIdentificadorAndEsEliminadoFalseAndbHabilitaReasignacion(epsId, identificador);
    }

    public List<ListaTipoServicioDTO> obtenerTipoServiciosPorEps(Integer epsId) {
        return jpaTipoServicioRepository.listadoTipoServicioEps(epsId);
    }

    public String obtenerNombreMaestroTipo(Integer maestroTipoId) {
        return jpaMaestroTipoRepository.findById(maestroTipoId)
            .map(m -> m.getNombre())
            .orElse("Desconocido");
    }

    public List<MaestroEstadoDTO> buscarMaestroEstadosOpcional(Integer epsId, String identificador, String codigo) {
    return jpaMaestroEstadoRepository.buscarEstadosOpcional(
        epsId != null && epsId != 0 ? epsId : null,
        (identificador != null && !identificador.isEmpty()) ? identificador : null,
        (codigo != null && !codigo.isEmpty()) ? codigo : null
    );
    }

    public List<MaestroTipoDTO> buscarMaestroTiposOpcional(Integer epsId, String identificador, String codigo) {
    return jpaMaestroTipoRepository.buscarTiposOpcional(
        epsId != null && epsId != 0 ? epsId : null,
        (identificador != null && !identificador.isEmpty()) ? identificador : null,
        (codigo != null && !codigo.isEmpty()) ? codigo : null
    );
    }

}
