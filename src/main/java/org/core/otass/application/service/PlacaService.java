package org.core.otass.application.service;

import org.core.otass.application.dto.PlacaDTO;
import org.core.otass.application.dto.placa.PlacaCodigoDTO;
import org.core.otass.infrastructure.persistence.repository.JpaPlacaRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PlacaService {

    private final JpaPlacaRepository jpaPlacaRepository;


    public List<PlacaDTO> obtenerPlacasPorEpsYTipoVehiculo(Integer epsId, Integer tipoVehiculoId) {
        return jpaPlacaRepository.obtenerPlacasPorTipoVehiculo(epsId, tipoVehiculoId);
    }

    public List<PlacaCodigoDTO> listarPlacasConCodigoNumerico(Integer epsId) {
        return jpaPlacaRepository.findByEps_IdAndEsEliminadoFalse(epsId).stream()
            .map(placa -> {
                String codigo = placa.getCodigo();
                String numero = null;

                if (codigo != null && codigo.contains(":")) {
                    numero = codigo.split(":")[0].trim();
                }

                return new PlacaCodigoDTO(placa.getId(), numero, placa.getTipoVehiculo().getId());
            })
            .toList();
    }
}
