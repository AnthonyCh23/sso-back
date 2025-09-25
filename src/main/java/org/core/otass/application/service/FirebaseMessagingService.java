package org.core.otass.application.service;

import org.core.otass.application.dto.GrabarFcmTokenDTO;
import org.core.otass.application.dto.NotificationRequest;
import org.core.otass.infrastructure.persistence.repository.JpaUsuarioRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class FirebaseMessagingService {

    private final JpaUsuarioRepository jpaUsuarioRepository;

    
    public void sendNotification(String token, String title, String body) {
        try {
            Notification notification = Notification.builder()
                .setTitle(title)
                .setBody(body)
                .build();

            Message message = Message.builder()
                .setToken(token)
                .setNotification(notification)
                .build();
       
            FirebaseMessaging.getInstance().send(message);
        } catch (FirebaseMessagingException e) {
            log.warn("Hubo error al enviar la notificacion");
        }
    }

    @Async
    public void enviarNotificacion(NotificationRequest request) {
        String fcmToken = jpaUsuarioRepository.obtenerTokenFcm(request.getEpsId(), request.getUserEmail());

        if (fcmToken == null) {
            log.warn("No se encontro el Token FCM del usuario");
            return;
        }
        sendNotification(fcmToken, request.getTitle(), request.getBody());
    }

    public void updateFcmToken(GrabarFcmTokenDTO request) {
        int rowsAffected = jpaUsuarioRepository.actualizarTokenFcm(request.getEpsId(), request.getUserId(), request.getFcmToken());
        if (rowsAffected == 0) {
            throw new IllegalArgumentException("No se pudo actualizar el token FCM: usuario no encontrado");
        }
    }
}

