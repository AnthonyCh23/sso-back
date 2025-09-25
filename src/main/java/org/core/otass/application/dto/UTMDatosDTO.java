package org.core.otass.application.dto;

public class UTMDatosDTO {
    private double posicionX;
    private double posicionY;
    private int zona;
    private String hemisferio;

    public UTMDatosDTO() {}

    // Constructor
    public UTMDatosDTO(double posicionX, double posicionY, int zona, String hemisferio) {
        this.posicionX = posicionX;
        this.posicionY = posicionY;
        this.zona = zona;
        this.hemisferio = hemisferio;
    }

    public double getPosicionX() {
        return posicionX;
    }

    public double getPosicionY() {
        return posicionY;
    }

    public int getZona() {
        return zona;
    }

    public String getHemisferio() {
        return hemisferio;
    }
}