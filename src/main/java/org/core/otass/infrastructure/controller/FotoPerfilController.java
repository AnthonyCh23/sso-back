package org.core.otass.infrastructure.controller;

import java.util.Map;

import org.core.otass.application.service.FotoPerfiService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/api/foto-perfil")
@RequiredArgsConstructor
public class FotoPerfilController {

    private final FotoPerfiService fotoPerfiService;

    @PostMapping(value = "/upload")
    public ResponseEntity<?> subirImagen(@RequestPart(value = "imagen", required = true) MultipartFile imagenFile,
            @RequestParam("personaId") Integer personaId) {
        try {

            String nombreUnico = fotoPerfiService.guardarImagen(imagenFile, personaId);

            return ResponseEntity.ok(Map.of(
                    "fileName", nombreUnico));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/download")
    public ResponseEntity<?> descargarImagen(@RequestParam String fileName) {
        try {
            return ResponseEntity.ok(fotoPerfiService.recuperarArchivoBase64(fileName));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }

    }

}
