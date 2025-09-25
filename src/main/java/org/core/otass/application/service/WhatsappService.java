package org.core.otass.application.service;

import org.core.otass.application.dto.WhatsappMediaRequestDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.infrastructure.persistence.entity.PlantillaCorreoEntity;
import org.core.otass.infrastructure.persistence.repository.JpaPlantillaCorreoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class WhatsappService {

    @Autowired
    private final JpaPlantillaCorreoRepository plantillaRepo;

    @Value("${whatsapp.api.token}")
    private String token;

    @Async
    public CompletableFuture<String> enviarMensaje(String numeroDestino, String mensaje) {
        try {
            String url = String.format(Constantes.WHATSAPP_API_URL_MESSAGE, numeroDestino, token);

            Map<String, Object> body = new HashMap<>();
            body.put(Constantes.WHATSAPP_PARAM_MESSAGE, mensaje);
            body.put(Constantes.WHATSAPP_PARAM_TYPING, Constantes.WHATSAPP_VALUE_TYPING);
            body.put(Constantes.WHATSAPP_PARAM_NOWAIT, Constantes.WHATSAPP_VALUE_TRUE);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            return CompletableFuture.completedFuture(response.getBody());
        } catch (Exception e) {
            return CompletableFuture.completedFuture(Constantes.ERROR_ENVIAR_MENSAJE + e.getMessage());
        }
    }

    public String enviarArchivo(WhatsappMediaRequestDTO dto) {
        String url = String.format(Constantes.WHATSAPP_API_URL_MEDIA, dto.getNumeroDestino(), token);

        Map<String, Object> body = new HashMap<>();
        body.put(Constantes.WHATSAPP_PARAM_CAPTION, dto.getCaption());
        body.put(Constantes.WHATSAPP_PARAM_TYPING, Constantes.WHATSAPP_VALUE_TYPING);
        body.put(Constantes.WHATSAPP_PARAM_NOWAIT, Constantes.WHATSAPP_VALUE_TRUE);
        body.put(Constantes.WHATSAPP_PARAM_TYPE, dto.getMimeType());
        body.put(Constantes.WHATSAPP_PARAM_TITLE, dto.getFileName());
        body.put(Constantes.WHATSAPP_PARAM_MEDIA, dto.getBase64File());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        RestTemplate restTemplate = new RestTemplate();
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            return response.getBody();
        } catch (Exception e) {
            return Constantes.ERROR_ENVIAR_ARCHIVO + e.getMessage();
        }
    }

    public String enviarArchivoConPlantilla(
            String numeroDestino,
            String codigoPlantilla,
            Integer epsId,
            Integer tipoMensajeId,
            Map<String, String> valores,
            String fileName,
            String mimeType,
            String base64File
    ) {
        String plantilla = obtenerPlantillaPorCodigo(codigoPlantilla, epsId, tipoMensajeId);

        String mensaje = plantilla;
        if (valores != null) {
            for (Map.Entry<String, String> entry : valores.entrySet()) {
                mensaje = mensaje.replace("${" + entry.getKey() + "}", entry.getValue());
            }
        }

        String url = String.format(Constantes.WHATSAPP_API_URL_MEDIA, numeroDestino, token);

        Map<String, Object> body = new HashMap<>();
        body.put(Constantes.WHATSAPP_PARAM_CAPTION, mensaje);
        body.put(Constantes.WHATSAPP_PARAM_TYPING, Constantes.WHATSAPP_VALUE_TYPING);
        body.put(Constantes.WHATSAPP_PARAM_NOWAIT, Constantes.WHATSAPP_VALUE_TRUE);
        body.put(Constantes.WHATSAPP_PARAM_TYPE, mimeType);
        body.put(Constantes.WHATSAPP_PARAM_TITLE, fileName);
        body.put(Constantes.WHATSAPP_PARAM_MEDIA, base64File);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        RestTemplate restTemplate = new RestTemplate();
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            return response.getBody();
        } catch (Exception e) {
            return Constantes.ERROR_ENVIAR_ARCHIVO + e.getMessage();
        }
    }

    private String obtenerPlantillaPorCodigo(String codigoPlantilla, Integer epsId, Integer tipoMensajeId) {
        PlantillaCorreoEntity plantilla = plantillaRepo.findByCodigoAndEps_IdAndTipoMensaje_IdAndEsEliminadoFalse(codigoPlantilla, epsId, tipoMensajeId)
            .orElseThrow(() -> new EntityNotFoundException(Constantes.PLANTILLA_NO_ENCONTRADA + codigoPlantilla));
        return plantilla.getCuerpoHtml();
    }
}