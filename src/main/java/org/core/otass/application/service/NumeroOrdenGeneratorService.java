package org.core.otass.application.service;

import java.time.LocalDateTime;
import java.util.List;

import org.core.otass.infrastructure.persistence.repository.JpaOrdenTrabajoRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NumeroOrdenGeneratorService {

    private final JpaOrdenTrabajoRepository jpaOrdenTrabajoRepository;


    public String generarNumeroOrden(Integer epsId) {
        int anio = LocalDateTime.now().getYear();
        String prefijo = anio + "%";

        List<String> ultimoNumero = jpaOrdenTrabajoRepository.obtenerUltimoNumeroOrden(prefijo, PageRequest.of(0, 1), epsId); // Ej: "20250000042"

        int siguienteCorrelativo = 1;
        if (ultimoNumero != null) {
            String parteNumerica = ultimoNumero.get(0).substring(4); // "0000042"
            siguienteCorrelativo = Integer.parseInt(parteNumerica) + 1;
        }

        return anio + String.format("%07d", siguienteCorrelativo);
    }
}
