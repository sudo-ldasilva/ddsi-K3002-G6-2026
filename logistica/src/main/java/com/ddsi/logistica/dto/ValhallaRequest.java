package com.ddsi.logistica.dto;

import java.util.ArrayList;

public class ValhallaRequest {
    private ArrayList<PosicionDTO> locations;
    private String costing;

    public ValhallaRequest(ArrayList<PosicionDTO> locations, String costing) {
        this.locations = locations;
        this.costing = costing;
    }

    public ArrayList<PosicionDTO> getLocations() {
        return locations;
    }

    public String getCosting() {
        return costing;
    }
}
