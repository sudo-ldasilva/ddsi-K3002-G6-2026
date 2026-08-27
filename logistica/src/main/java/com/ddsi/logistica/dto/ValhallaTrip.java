package com.ddsi.logistica.dto;

import java.util.ArrayList;

public class ValhallaTrip {
    private ArrayList<ValhallaLocation> locations;
    private int status;
    private String status_message;

    public ValhallaTrip() {
    }

    public ValhallaTrip(ArrayList<ValhallaLocation> locations, int status, String status_message) {
        this.locations = locations;
        this.status = status;
        this.status_message = status_message;
    }

    public ArrayList<ValhallaLocation> getLocations() {
        return locations;
    }

    public int getStatus() {
        return status;
    }

    public String getStatus_message() {
        return status_message;
    }

    public void setLocations(ArrayList<ValhallaLocation> locations) {
        this.locations = locations;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public void setStatus_message(String status_message) {
        this.status_message = status_message;
    }
}
