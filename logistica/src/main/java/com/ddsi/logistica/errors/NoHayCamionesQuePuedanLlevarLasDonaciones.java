package com.ddsi.logistica.errors;

public class NoHayCamionesQuePuedanLlevarLasDonaciones extends RuntimeException {
    // Default no-argument constructor
    public NoHayCamionesQuePuedanLlevarLasDonaciones() {
        super();
    }

    // Constructor that accepts a custom error message
    public NoHayCamionesQuePuedanLlevarLasDonaciones(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public NoHayCamionesQuePuedanLlevarLasDonaciones(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public NoHayCamionesQuePuedanLlevarLasDonaciones(Throwable cause) {
        super(cause);
    }
}
