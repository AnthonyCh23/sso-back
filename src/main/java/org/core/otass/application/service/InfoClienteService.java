package org.core.otass.application.service;

import java.util.List;

import org.core.otass.application.dto.ClienteResponseDTO;
import org.core.otass.application.dto.InfoClienteResponseDTO;
import org.core.otass.infrastructure.persistence.repository.JpaOrdenTrabajoRepository;
import org.core.otass.infrastructure.persistence.specification.OrdenTrabajoSpecification;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InfoClienteService {

    @Value("${url.datos.clientes.sedapar}")
    private String urlDatosClientesSedapar;
    private final RestTemplate restTemplate;
    private final JpaOrdenTrabajoRepository jpaOrdenTrabajoRepository;

    public ClienteResponseDTO obtenerInfoCliente(Integer epsId, String numeroConexion) {
        boolean existe = jpaOrdenTrabajoRepository.count(
                OrdenTrabajoSpecification.existePorNumeroConexionYEstadoDistinto(epsId, numeroConexion, List.of(4, 6, 7))
            ) > 0;

        ClienteResponseDTO clienteResponseDTO = new ClienteResponseDTO();
        if (!existe) {

            String url = urlDatosClientesSedapar + numeroConexion;

            HttpHeaders headers = new HttpHeaders();
            headers.set("user", "SEDAPAR");
            headers.set("pass", "S3DAPA4");

            HttpEntity<String> entity = new HttpEntity<>(headers);

            try {
                InfoClienteResponseDTO response = restTemplate
                        .exchange(url, org.springframework.http.HttpMethod.GET, entity, InfoClienteResponseDTO.class)
                        .getBody();

                if (response == null || responseEstaVacio(response)) {
                    return null;
                }

                clienteResponseDTO.setInfoCliente(response);
                return clienteResponseDTO;
            } catch (Exception ex) {
                return null;
            }
        } else {
            clienteResponseDTO.setMensaje("Ya existe una orden de trabajo en proceso para la conexión: " + numeroConexion);
            return clienteResponseDTO;
        }
    }

    private boolean responseEstaVacio(InfoClienteResponseDTO dto) {
        return dto.getCliente() == null &&
            dto.getDireccion() == null &&
            dto.getSituacion() == null &&
            dto.getEstado() == null &&
            dto.getDistrito() == null &&
            dto.getCircuito() == null &&
            dto.getGrupoFacturacion() == null &&
            dto.getLatitud() == null &&
            dto.getLongitud() == null &&
            dto.getUbigeo() == null &&
            dto.getConexion() == null &&
            dto.getSaldo() == null;
    }
    
}
