package com.ddsi.logistica.dto;

public class ValhallaLocation {
    private float lat;
    private float lon;
    private Integer original_index;

    public ValhallaLocation(float lat, float lon, Integer original_index) {
        this.lat = lat;
        this.lon = lon;
        this.original_index = original_index;
    }

    public float getLat() {
        return lat;
    }

    public float getLon() {
        return lon;
    }

    public Integer getOriginal_index() {
        return original_index;
    }
}
