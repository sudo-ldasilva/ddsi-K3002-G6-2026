package com.ddsi.logistica.dto;

public class ValhallaResponse {
    private ValhallaTrip trip;

    public ValhallaResponse(ValhallaTrip trip) {
        this.trip = trip;
    }

    public ValhallaTrip getTrip() {
        return trip;
    }
}
