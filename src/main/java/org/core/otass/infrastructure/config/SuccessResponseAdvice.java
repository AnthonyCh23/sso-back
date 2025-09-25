package org.core.otass.infrastructure.config;

import org.core.otass.application.dto.ApiResponseDTO;
import org.core.otass.application.dto.SuccessResponseDTO;
import org.core.otass.application.util.Constantes;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import io.swagger.v3.oas.annotations.Hidden;
import lombok.extern.slf4j.Slf4j;

import java.time.OffsetDateTime;
import java.util.List;

@Hidden
@Slf4j
@ControllerAdvice
public class SuccessResponseAdvice implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        Class<?> type = returnType.getParameterType();
        if (ResponseEntity.class.isAssignableFrom(type)) {
            try {
                var genericType = returnType.getGenericParameterType().getTypeName();
                if (genericType.contains("org.springframework.core.io.Resource")) {
                    return false;
                }
            } catch (Exception e) {
                log.error(e.getMessage(), e);
            }
        }

        // Evitar procesar directamente recursos binarios
        return !byte[].class.isAssignableFrom(type)
                && !org.springframework.core.io.Resource.class.isAssignableFrom(type);
    }

    @Override
    public Object beforeBodyWrite(
            Object body,
            MethodParameter returnType,
            org.springframework.http.MediaType selectedContentType,
            Class<? extends HttpMessageConverter<?>> selectedConverterType,
            org.springframework.http.server.ServerHttpRequest request,
            org.springframework.http.server.ServerHttpResponse response) {

        // No envolver si la respuesta ya es un byte[] (PDF, binarios)
        if (body instanceof byte[]) {
            return body;
        }

        // Ignorar respuestas relacionadas con Springdoc OpenAPI (Swagger)
        String path = request.getURI().getPath();
        if (path.startsWith("/api-docs") || path.startsWith("/swagger-ui")) {
            return body;
        }

        // Evitar envolver respuestas de error (4xx o 5xx)
        if (body instanceof ResponseEntity<?> entity) {
            HttpStatus status = HttpStatus.valueOf(entity.getStatusCode().value());

            // Si el código de estado es un error, devolver solo el cuerpo
            if (status.isError()) {
                return entity.getBody();
            }

            // Si el body es una lista vacía, devolver formato adecuado
            Object originalBody = entity.getBody();
            if (originalBody instanceof List<?> list && list.isEmpty()) {
                return new SuccessResponseDTO<>(
                        OffsetDateTime.now(),
                        HttpStatus.NO_CONTENT.value(),
                        Constantes.RESPUESTA_SIN_CONTENIDO,
                        null);
            }

            return new SuccessResponseDTO<>(
                    OffsetDateTime.now(),
                    status.value(),
                    getDefaultMessage(status),
                    originalBody);
        }

        // Si body es una lista vacía, devolver formato adecuado
        if (body instanceof List<?> list && list.isEmpty()) {
            return new SuccessResponseDTO<>(
                    OffsetDateTime.now(),
                    HttpStatus.NO_CONTENT.value(),
                    Constantes.RESPUESTA_SIN_CONTENIDO,
                    null);
        }

        // Si ya está envuelto en ApiResponseDTO o SuccessResponseDTO, devolver sin
        // modificar
        if (body instanceof ApiResponseDTO<?> || body instanceof SuccessResponseDTO<?>) {
            return body;
        }

        // Si body es null, devolver directamente el objeto sin ResponseEntity
        if (body == null) {
            return new SuccessResponseDTO<>(
                    OffsetDateTime.now(),
                    HttpStatus.NO_CONTENT.value(),
                    Constantes.RESPUESTA_SIN_CONTENIDO,
                    null);
        }

        // Envoltura estándar solo para respuestas exitosas
        return new SuccessResponseDTO<>(
                OffsetDateTime.now(),
                HttpStatus.OK.value(),
                "Operación exitosa.",
                body);
    }

    private String getDefaultMessage(HttpStatus status) {
        return switch (status) {
            case OK -> "Operación exitosa.";
            case CREATED -> "Recurso creado exitosamente.";
            case NO_CONTENT -> Constantes.RESPUESTA_SIN_CONTENIDO;
            default -> "Operación completada.";
        };
    }
}
