package org.core.otass.application.service;

import java.util.Arrays;
import java.util.List;

import org.core.otass.application.dto.ClienteResponseDTO;
import org.core.otass.application.dto.InfoClienteResponseDTO;
import org.core.otass.application.dto.SyscoResponseDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.infrastructure.persistence.repository.JpaOrdenTrabajoRepository;
import org.core.otass.infrastructure.persistence.specification.OrdenTrabajoSpecification;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class InfoClienteAlnService {

    @Value("${url.datos.clientes.aln}")
    private String urlDatosClientesAln;

    private final JpaOrdenTrabajoRepository jpaOrdenTrabajoRepository;
    private final RestTemplate restTemplate;

    public ClienteResponseDTO obtenerDatosPorCodigo(Integer epsId, String numeroConexion) {
        if (existeOrdenEnProceso(epsId, numeroConexion)) {
            return crearResponseConMensaje(String.format(Constantes.MSG_ORDEN_EN_PROCESO, numeroConexion));
        }

        try {
            String url = construirUrlConsulta(numeroConexion);
            log.info(String.format(Constantes.LOG_CONSULTA_CLIENTE, numeroConexion));
            log.info(String.format(Constantes.LOG_URL_CONSULTA, url));

            String responseBody = ejecutarConsultaExterna(url);
            if (responseBody == null || !esRespuestaJsonArray(responseBody)) {
                log.warn(String.format(Constantes.WARN_RESPUESTA_INVALIDA, numeroConexion));
                return null;
            }

            List<SyscoResponseDTO> syscos = parsearRespuestaExterna(responseBody);
            if (syscos.isEmpty()) {
                log.info(String.format(Constantes.INFO_NO_DATOS, numeroConexion));
                return null;
            }

            SyscoResponseDTO sysco = syscos.get(0);
            InfoClienteResponseDTO info = mapearInfoCliente(sysco);
            return crearResponseConInfoCliente(info);

        } catch (HttpClientErrorException | HttpServerErrorException e) {
            log.error(String.format(Constantes.ERROR_HTTP_CONSULTA, numeroConexion, e.getMessage()));
            return null;
        } catch (JsonProcessingException e) {
            log.error(String.format(Constantes.ERROR_JSON_PARSING, numeroConexion, e.getMessage()));
            return null;
        } catch (NumberFormatException e) {
            log.error(String.format(Constantes.ERROR_COORDENADAS_PARSING, numeroConexion, e.getMessage()));
            return null;
        } catch (Exception e) {
            log.error(String.format(Constantes.ERROR_INESPERADO, numeroConexion, e.getMessage()), e);
            return null;
        }
    }

    private boolean existeOrdenEnProceso(Integer epsId, String numeroConexion) {
        long count = jpaOrdenTrabajoRepository.count(
                OrdenTrabajoSpecification.existePorNumeroConexionYEstadoDistinto(
                        epsId, numeroConexion, Arrays.asList(
                                Constantes.ESTADO_ORDEN_CERRADO_INTEGER,
                                Constantes.ESTADO_ORDEN_CANCELADO_INTEGER,
                                Constantes.ESTADO_ORDEN_FINALIZADO_INTEGER
                        )
                )
        );
        return count > 0;
    }

    private ClienteResponseDTO crearResponseConMensaje(String mensaje) {
        ClienteResponseDTO response = new ClienteResponseDTO();
        response.setMensaje(mensaje);
        return response;
    }

    private String construirUrlConsulta(String numeroConexion) {
        return urlDatosClientesAln + numeroConexion;
    }

    private String ejecutarConsultaExterna(String url) {
        HttpHeaders headers = new HttpHeaders();
        headers.set(Constantes.HEADER_USER, Constantes.USER_CAJERO);
        headers.set(Constantes.HEADER_PASS, Constantes.PASS_CAJERO);
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON, MediaType.TEXT_HTML));

        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                url, HttpMethod.GET, requestEntity, String.class
        );

        return response.getBody();
    }

    private boolean esRespuestaJsonArray(String body) {
        if (body == null || body.trim().isEmpty()) {
            return false;
        }
        return body.trim().startsWith("[");
    }

    private List<SyscoResponseDTO> parsearRespuestaExterna(String responseBody) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        SyscoResponseDTO[] array = mapper.readValue(responseBody, SyscoResponseDTO[].class);
        return Arrays.asList(array);
    }

    private InfoClienteResponseDTO mapearInfoCliente(SyscoResponseDTO sysco) {
        InfoClienteResponseDTO info = new InfoClienteResponseDTO();
        info.setConexion(sysco.getCodcliente());
        info.setCliente(sysco.getCliente());
        info.setSaldo(obtenerSaldo(sysco.getDeudames()));
        info.setEstado(sysco.getEstado());
        info.setDireccion(sysco.getDir());
        info.setDistrito(sysco.getZona());
        info.setNromed(sysco.getNromed());
        info.setLatitud(safeParseDouble(sysco.getLatitud()));
        info.setLongitud(safeParseDouble(sysco.getLongitud()));
        info.setUbigeo(sysco.getUbigeo());
        return info;
    }

    private ClienteResponseDTO crearResponseConInfoCliente(InfoClienteResponseDTO info) {
        ClienteResponseDTO response = new ClienteResponseDTO();
        response.setInfoCliente(info);
        return response;
    }

    private Double obtenerSaldo(String saldo) {
        if (saldo == null || saldo.trim().isEmpty()) {
            return 0.0;
        }
        try {
            return Double.parseDouble(saldo);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private Double safeParseDouble(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(valor);
        } catch (NumberFormatException e) {
            log.warn(String.format(Constantes.WARN_COORDENADAS_INVALIDAS, valor, e.getMessage()));
            return null;
        }
    }
}