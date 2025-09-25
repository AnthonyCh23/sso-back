package org.core.otass.application.service;

import org.core.otass.application.dto.CatastroAccesorioDTO;
import org.core.otass.application.dto.CatastroActivoDTO;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class CatastroService {

    private final RestTemplate restTemplate = new RestTemplate();
    private static final String CAT_URL = "https://www.aguasdelimanorte.com/api-accesorios-catastro/api_accesorios_catastro.php";

    public List<CatastroActivoDTO> listarActivos() {
        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    CAT_URL,
                    HttpMethod.GET,
                    null,
                    String.class
            );

            String body = response.getBody();

            if (body != null && body.trim().startsWith("[")) {
                ObjectMapper mapper = new ObjectMapper();
                CatastroAccesorioDTO[] rawArray = mapper.readValue(body, CatastroAccesorioDTO[].class);

                return Arrays.stream(rawArray)
                        .map(raw -> {
                            CatastroActivoDTO dto = new CatastroActivoDTO();
                            dto.setCodigo(raw.getCodAccesorio());
                            dto.setClase(raw.getAccesorio());
                            dto.setDireccion(raw.getDireccion());
                            dto.setReferencia(raw.getReferencia());
                            dto.setLatitud(raw.getCoordenadaY() != null ? Double.parseDouble(raw.getCoordenadaY()) : null);
                            dto.setLongitud(raw.getCoordenadaX() != null ? Double.parseDouble(raw.getCoordenadaX()) : null);
                            dto.setUbigeo(raw.getUbigeo());
                            dto.setSectorOperacional(raw.getSector());
                            return dto;
                        })
                        .collect(Collectors.toList());
            } else {
                return Collections.emptyList();
            }

        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    public List<String> listarTiposActivos() {
    List<CatastroActivoDTO> activos = listarActivos();
    return activos.stream()
        .map(CatastroActivoDTO::getClase) // o getAccesorio si usas el DTO original
        .filter(Objects::nonNull)
        .distinct()
        .collect(Collectors.toList());
    }

    public List<String> listarCodigosPorTipo(String tipo, String query) {
        return listarActivos().stream()
            .filter(dto -> dto.getClase() != null && dto.getClase().equalsIgnoreCase(tipo))
            .map(CatastroActivoDTO::getCodigo)
            .filter(Objects::nonNull)
            .filter(codigo -> query == null || codigo.toLowerCase().contains(query.toLowerCase()))
            .distinct()
            .collect(Collectors.toList());
    }

    public CatastroActivoDTO obtenerPorCodigo(String codigo) {
    return listarActivos().stream()
        .filter(dto -> dto.getCodigo() != null && dto.getCodigo().equalsIgnoreCase(codigo))
        .findFirst()
        .orElse(null);
}
}
