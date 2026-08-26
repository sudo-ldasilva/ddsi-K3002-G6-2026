package com.ddsi.logistica.dto;

import java.util.ArrayList;

public class ValhallaRequest {
    private ArrayList<DireccionDTO> locations;
    private String costing;

    public ValhallaRequest(ArrayList<DireccionDTO> locations, String costing) {
        this.locations = locations;
        this.costing = costing;
    }

    public ArrayList<DireccionDTO> getLocations() {
        return locations;
    }

    public String getCosting() {
        return costing;
    }
}
