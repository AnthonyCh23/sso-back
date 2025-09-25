package org.core.otass.application.service;

import org.core.otass.application.dto.PersonalResponseDTO;
import org.core.otass.infrastructure.persistence.repository.JpaPersonalRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PersonalCuadrillaService {

    private final JpaPersonalRepository jpaPersonalRepository;

    public List<PersonalResponseDTO> consultarPersonal(Boolean esResponsable, Integer epsId) {

        return jpaPersonalRepository.obtenerPersonal(esResponsable, epsId);
    }
}
