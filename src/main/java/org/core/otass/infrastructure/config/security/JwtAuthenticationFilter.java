package org.core.otass.infrastructure.config.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");

        log.info("[JwtFilter] Ejecutando filtro para: " + request.getRequestURI());

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        final String token = authHeader.substring(7);
        
        try {

            if (jwtUtil.validateToken(token)) {
                String username = jwtUtil.getUsername(token);
                Integer idUsuario = jwtUtil.getUserId(token);
                String ip = jwtUtil.getIp(token);
                String imei = jwtUtil.getImei(token);
                String navegador = jwtUtil.getNavegador(token);

                JwtUsuario userDetails = new JwtUsuario(username, idUsuario, ip, imei, navegador);
                var authToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, Collections.emptyList());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authToken);
            } else {
                // Token inválido o expirado → 401
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token inválido o expirado");
                return;
            }

        } catch (Exception e) {
            // Cualquier excepción en la validación del token → 401
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token inválido o error interno");
            return;
        }
        
        filterChain.doFilter(request, response);
        
    }
}
