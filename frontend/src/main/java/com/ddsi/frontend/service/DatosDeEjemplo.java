package com.ddsi.frontend.service;

import com.ddsi.frontend.model.DonacionEntregada;

import java.util.List;

/** Datos del diseño de Figma, usados cuando el servicio de donaciones no está disponible. */
final class DatosDeEjemplo {

    private DatosDeEjemplo() {
    }

    static final List<DonacionEntregada> DONACIONES_ENTREGADAS = List.of(
            new DonacionEntregada("1", "Alimentos secos", "12 kg de fideos", "Comedor Los Pibes de Lugano",
                    "Villa Lugano, CABA", "28 de mayo de 2025", "Foto de la donación de alimentos", null, -34.6804, -58.4654),
            new DonacionEntregada("2", "Frutas y verduras", "8 cajones surtidos", "Centro Comunitario El Ceibo",
                    "La Boca, CABA", "23 de mayo de 2025", "Foto de la entrega de frutas y verduras", null, -34.6356, -58.3647),
            new DonacionEntregada("3", "Abrigo", "23 camperas", "Parroquia San Cayetano",
                    "Barracas, CABA", "16 de mayo de 2025", "Foto de la donación de camperas", null, -34.6482, -58.3772),
            new DonacionEntregada("4", "Útiles escolares", "46 cuadernos", "Escuela N.º 17",
                    "Villa Fiorito, Lomas de Zamora", "9 de mayo de 2025", "Foto de la entrega de cuadernos", null, -34.7058, -58.4392),
            new DonacionEntregada("5", "Alimentos", "31 bolsas de mercadería", "Red Solidaria Saavedra",
                    "Saavedra, CABA", "6 de mayo de 2025", "Foto de las bolsas de mercadería", null, -34.5544, -58.4887),
            new DonacionEntregada("6", "Ropa", "17 cajas de ropa", "Asociación Puertas Abiertas",
                    "San Martín, Buenos Aires", "30 de abril de 2025", "Foto de las cajas de ropa", null, -34.5737, -58.5384),
            new DonacionEntregada("7", "Mochilas", "19 mochilas escolares", "Casa del Niño Esperanza",
                    "Quilmes, Buenos Aires", "25 de abril de 2025", "Foto de las mochilas escolares", null, -34.7207, -58.2545),
            new DonacionEntregada("8", "Alimentos", "54 paquetes de arroz", "Merendero Rayito de Sol",
                    "Lanús Oeste, Buenos Aires", "19 de abril de 2025", "Foto de la entrega de arroz", null, -34.7021, -58.3975)
    );
}
