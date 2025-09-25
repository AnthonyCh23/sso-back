package org.core.otass.infrastructure.config.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class JwtAuthenticatedUser {

    private JwtAuthenticatedUser(){
        
    }

    public static JwtUsuario get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth != null && auth.getPrincipal() instanceof JwtUsuario userDetails) {
            return userDetails;
        }

        throw new IllegalStateException("Usuario no autenticado o principal inválido");
    }

    public static Integer getIdUsuario() {
        return get().getIdUsuario();
    }

    public static String getUsername() {
        return get().getUsername();
    }

    public static String getIp() {
        return get().getIp();
    }

    public static String getImei() {
        return get().getImei();
    }

    public static String getNavegador() {
        return get().getNavegador();
    }

}
