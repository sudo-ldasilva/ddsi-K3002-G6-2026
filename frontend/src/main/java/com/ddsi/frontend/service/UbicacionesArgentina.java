package com.ddsi.frontend.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Provincias argentinas (las 23 provincias y la Ciudad Autónoma de Buenos Aires) con sus ciudades principales.
 * Se usan en los selects de "Registrar donante" cuando el servicio de donaciones no responde
 * o todavía no tiene cargadas las provincias o ciudades.
 */
public final class UbicacionesArgentina {

    private UbicacionesArgentina() {
    }

    public static final Map<String, List<String>> CIUDADES_POR_PROVINCIA = new LinkedHashMap<>();

    static {
        CIUDADES_POR_PROVINCIA.put("Buenos Aires", List.of("Avellaneda", "Bahía Blanca", "Berazategui", "Florencio Varela", "General San Martín", "Junín", "La Matanza", "La Plata", "Lanús", "Lomas de Zamora", "Mar del Plata", "Merlo", "Moreno", "Morón", "Pergamino", "Pilar", "Quilmes", "San Isidro", "San Nicolás de los Arroyos", "Tandil", "Tigre", "Tres de Febrero", "Vicente López", "Zárate"));
        CIUDADES_POR_PROVINCIA.put("Ciudad Autónoma de Buenos Aires", List.of("Ciudad Autónoma de Buenos Aires"));
        CIUDADES_POR_PROVINCIA.put("Catamarca", List.of("San Fernando del Valle de Catamarca", "Andalgalá", "Belén", "Santa María", "Tinogasta", "Valle Viejo"));
        CIUDADES_POR_PROVINCIA.put("Chaco", List.of("Resistencia", "Barranqueras", "Charata", "Juan José Castelli", "Presidencia Roque Sáenz Peña", "Villa Ángela"));
        CIUDADES_POR_PROVINCIA.put("Chubut", List.of("Rawson", "Comodoro Rivadavia", "Esquel", "Puerto Madryn", "Trelew"));
        CIUDADES_POR_PROVINCIA.put("Córdoba", List.of("Córdoba", "Alta Gracia", "Carlos Paz", "Jesús María", "Río Cuarto", "Río Tercero", "San Francisco", "Villa María"));
        CIUDADES_POR_PROVINCIA.put("Corrientes", List.of("Corrientes", "Curuzú Cuatiá", "Goya", "Mercedes", "Paso de los Libres", "Santo Tomé"));
        CIUDADES_POR_PROVINCIA.put("Entre Ríos", List.of("Paraná", "Colón", "Concepción del Uruguay", "Concordia", "Gualeguay", "Gualeguaychú", "Victoria"));
        CIUDADES_POR_PROVINCIA.put("Formosa", List.of("Formosa", "Clorinda", "El Colorado", "Las Lomitas", "Pirané"));
        CIUDADES_POR_PROVINCIA.put("Jujuy", List.of("San Salvador de Jujuy", "Humahuaca", "La Quiaca", "Libertador General San Martín", "Palpalá", "San Pedro de Jujuy"));
        CIUDADES_POR_PROVINCIA.put("La Pampa", List.of("Santa Rosa", "General Acha", "General Pico", "Realicó", "Toay"));
        CIUDADES_POR_PROVINCIA.put("La Rioja", List.of("La Rioja", "Aimogasta", "Chamical", "Chilecito", "Chepes"));
        CIUDADES_POR_PROVINCIA.put("Mendoza", List.of("Mendoza", "General Alvear", "Godoy Cruz", "Guaymallén", "Las Heras", "Luján de Cuyo", "Maipú", "San Martín", "San Rafael"));
        CIUDADES_POR_PROVINCIA.put("Misiones", List.of("Posadas", "Eldorado", "Leandro N. Alem", "Oberá", "Puerto Iguazú"));
        CIUDADES_POR_PROVINCIA.put("Neuquén", List.of("Neuquén", "Centenario", "Cutral Có", "Plottier", "San Martín de los Andes", "Zapala"));
        CIUDADES_POR_PROVINCIA.put("Río Negro", List.of("Viedma", "Allen", "Cipolletti", "General Roca", "San Carlos de Bariloche", "Villa Regina"));
        CIUDADES_POR_PROVINCIA.put("Salta", List.of("Salta", "Cafayate", "General Güemes", "Orán", "Rosario de la Frontera", "Tartagal"));
        CIUDADES_POR_PROVINCIA.put("San Juan", List.of("San Juan", "Caucete", "Chimbas", "Pocito", "Rawson", "Rivadavia"));
        CIUDADES_POR_PROVINCIA.put("San Luis", List.of("San Luis", "Justo Daract", "La Punta", "Merlo", "Villa Mercedes"));
        CIUDADES_POR_PROVINCIA.put("Santa Cruz", List.of("Río Gallegos", "Caleta Olivia", "El Calafate", "Pico Truncado", "Puerto Deseado"));
        CIUDADES_POR_PROVINCIA.put("Santa Fe", List.of("Santa Fe", "Rafaela", "Reconquista", "Rosario", "Venado Tuerto", "Villa Constitución", "Villa Gobernador Gálvez"));
        CIUDADES_POR_PROVINCIA.put("Santiago del Estero", List.of("Santiago del Estero", "Añatuya", "Frías", "La Banda", "Termas de Río Hondo"));
        CIUDADES_POR_PROVINCIA.put("Tierra del Fuego", List.of("Ushuaia", "Río Grande", "Tolhuin"));
        CIUDADES_POR_PROVINCIA.put("Tucumán", List.of("San Miguel de Tucumán", "Aguilares", "Banda del Río Salí", "Concepción", "Tafí Viejo", "Yerba Buena"));
    }

    /** Ciudades de la provincia (por nombre, sin distinguir mayúsculas ni tildes). Vacío si no la conoce. */
    public static List<String> ciudades(String provincia) {
        if (provincia == null) return List.of();
        String buscada = normalizar(provincia);
        return CIUDADES_POR_PROVINCIA.entrySet().stream()
                .filter(e -> normalizar(e.getKey()).equals(buscada)
                        || (buscada.contains("ciudad") && buscada.contains("buenos aires") && normalizar(e.getKey()).startsWith("ciudad")))
                .map(Map.Entry::getValue).findFirst().orElse(List.of());
    }

    private static String normalizar(String texto) {
        return java.text.Normalizer.normalize(texto, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase().trim();
    }
}
