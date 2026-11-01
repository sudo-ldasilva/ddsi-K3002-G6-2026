package com.ddsi.donaciones.dto;

public class PosicionDTO {
    private float lat;
    private float lon;

    public PosicionDTO() {
    }

    public PosicionDTO(float lat, float lon) {
        this.lat = lat;
        this.lon = lon;
    }

    public float getLat() {
        return lat;
    }

    public float getLon() {
        return lon;
    }

    public void setLat(float lat) {
        this.lat = lat;
    }

    public void setLon(float lon) {
        this.lon = lon;
    }
}
