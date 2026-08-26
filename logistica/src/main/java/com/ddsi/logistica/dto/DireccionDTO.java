package com.ddsi.logistica.dto;

public class DireccionDTO {
    private float lat;
    private float lon;

    public DireccionDTO(float lat, float lon) {
        this.lat = lat;
        this.lon = lon;
    }

    public float getLatitude() {
        return lat;
    }

    public float getlon() {
        return lon;
    }
}
