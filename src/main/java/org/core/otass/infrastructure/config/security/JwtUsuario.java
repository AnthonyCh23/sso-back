package org.core.otass.infrastructure.config.security;

public class JwtUsuario {
    private final String username;
    private final Integer idUsuario;
    private String ip;
    private String imei;
    private String navegador;

    public JwtUsuario(String username, Integer idUsuario, String ip, String imei, String navegador) {
        this.username = username;
        this.idUsuario = idUsuario;
        this.ip = ip;
        this.imei = imei;
        this.navegador = navegador;
    }

    public String getUsername() {
        return username;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }
    public String getIp() {
        return ip;
    }

    public String getImei() {
        return imei;
    }

    public String getNavegador() {
        return navegador;
    }
}
