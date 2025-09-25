package org.core.otass.infrastructure.controller;

import org.core.otass.application.dto.WhatsappRequestDTO;
import org.core.otass.application.dto.WhatsappMediaRequestDTO;
import org.core.otass.application.service.WhatsappService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.core.otass.application.dto.SuccessResponseDTO;
import org.core.otass.application.dto.WhatsappArchivoPlantillaRequestDTO;

import java.time.OffsetDateTime;
import java.util.concurrent.CompletableFuture;

import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/whatsapp")
@RequiredArgsConstructor
public class WhatsappController {

    private final WhatsappService whatsappService;

    @PostMapping("/enviar")
    @Operation(summary = "Enviar mensaje por WhatsApp", description = "Envía un mensaje de WhatsApp a un número destino usando la API externa.")
    public CompletableFuture<ResponseEntity<?>> enviarMensaje(@RequestBody WhatsappRequestDTO request) {
        return whatsappService.enviarMensaje(request.getNumeroDestino(), request.getMensaje())
            .thenApply(respuesta -> ResponseEntity.ok(new SuccessResponseDTO<>(
                OffsetDateTime.now(),
                HttpStatus.OK.value(),
                "Mensaje enviado.",
                respuesta
            )));
    }

    @PostMapping("/enviar-archivo")
    @Operation(summary = "Enviar archivo por WhatsApp", description = "Envía un archivo por WhatsApp a un número destino usando la API externa.")
    public ResponseEntity<?> enviarArchivo(@RequestBody WhatsappMediaRequestDTO request) {
        String respuesta = whatsappService.enviarArchivo(request);
        return ResponseEntity.ok(new SuccessResponseDTO<>(
            OffsetDateTime.now(),
            HttpStatus.OK.value(),
            "Archivo enviado.",
            respuesta));
    }

    @PostMapping("/enviar-archivo-plantilla")
    @Operation(
        summary = "Enviar archivo por WhatsApp usando plantilla",
        description = "Envía un archivo por WhatsApp a un número destino usando una plantilla de la base de datos y reemplazando variables."
    )
    public ResponseEntity<?> enviarArchivoPlantilla(@RequestBody WhatsappArchivoPlantillaRequestDTO request) {
        String respuesta = whatsappService.enviarArchivoConPlantilla(
            request.getNumeroDestino(),
            request.getCodigoPlantilla(),
            request.getEpsId(),
            request.getTipoMensajeId(),
            request.getValores(),
            request.getFileName(),
            request.getMimeType(),
            request.getBase64File()
        );
        return ResponseEntity.ok(new SuccessResponseDTO<>(
            OffsetDateTime.now(),
            HttpStatus.OK.value(),
            "Archivo enviado con plantilla.",
            respuesta));
    }
}
