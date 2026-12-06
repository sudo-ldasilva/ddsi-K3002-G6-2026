package com.ddsi.autenticacion.dto;

/**
 * Resultado de canjear un código de ingreso: la sesión (token + rol) y la cookie de la sesión HTTP de este
 * servicio ({@code NOMBRE=valor}). El frontend la guarda del lado del servidor y la reenvía a GET /sesion
 * para renovar el token, ya que el navegador no se la envía (otro dominio).
 */
public record CanjeIngresoDTO(SesionResponseDTO sesion, String cookieSesion) { }
