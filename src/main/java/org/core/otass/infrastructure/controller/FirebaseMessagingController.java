package org.core.otass.infrastructure.controller;

import java.util.Map;

import org.core.otass.application.dto.GrabarFcmTokenDTO;
import org.core.otass.application.dto.NotificationRequest;
import org.core.otass.application.service.FirebaseMessagingService;
import org.core.otass.application.util.Constantes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fcm")
public class FirebaseMessagingController {

    @Autowired
    private FirebaseMessagingService firebaseMessagingService;

    @PostMapping("/token")
    public ResponseEntity<?> grabarFcmToken(@RequestBody GrabarFcmTokenDTO request) {
        firebaseMessagingService.updateFcmToken(request);
        return ResponseEntity.ok(Map.of(Constantes.MENSAJE_LABEL, "Token actualizado exitosamente"));
    }

    @PostMapping("/enviar-notificacion")
    public ResponseEntity<?> enviarNotificacion(@RequestBody NotificationRequest request) {
        firebaseMessagingService.enviarNotificacion(request);
        return ResponseEntity.ok(Map.of(Constantes.MENSAJE_LABEL, "Notificación enviada: "));
    }
}
