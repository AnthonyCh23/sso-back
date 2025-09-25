package org.core.otass.infrastructure.config.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Base64;

@Component
public class JwtUtil {

    private final JwtProperties jwtProperties;
    
    public JwtUtil(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }
    
    private Key getSigningKey() {
        String secret = jwtProperties.getSecret();
        return Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret));
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token);
            return true;
        } catch (JwtException e) {
            return false;
        }
    }

    public String getUsername(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

     public Claims getAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public Integer getUserId(String token) {
        Claims claims = getAllClaims(token);
        return claims.get("idUsuario", Integer.class); // Este es el claim enviado por el AuthService
    }
    public String getIp(String token) {
        Claims claims = getAllClaims(token);
        return claims.get("ip", String.class); // Este es el claim enviado por el AuthService
    }
    public String getImei(String token) {
        Claims claims = getAllClaims(token);
        return claims.get("imei", String.class); // Este es el claim enviado por el AuthService
    }
    public String getNavegador(String token) {
        Claims claims = getAllClaims(token);
        return claims.get("navegador", String.class); // Este es el claim enviado por el AuthService
    }
    
}
