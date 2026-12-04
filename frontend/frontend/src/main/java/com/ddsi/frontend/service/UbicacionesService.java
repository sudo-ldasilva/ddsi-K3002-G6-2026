package com.ddsi.frontend.service;

import com.ddsi.frontend.client.DonacionesApiDTOs.Ciudad;
import com.ddsi.frontend.client.DonacionesClient;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Países, provincias y ciudades del frontend, tomados siempre del servicio de donaciones
 * (GET /paises, /paises/{id}/provincias, /provincias/{id}/ciudades y /ciudades/{id}).
 * El frontend no tiene una lista propia: los ids que se muestran y se envían (por ejemplo ciudadId
 * al registrar un donante) son los mismos que los del servicio de donaciones.
 * Los métodos lanzan RestClientException si el servicio no responde.
 */
@Service
public class UbicacionesService {

    /** Opción de un select: id del servicio de donaciones (como texto) y nombre. */
    public record Ubicacion(String id, String nombre) {
    }

    private static final Comparator<Ubicacion> POR_NOMBRE = Comparator.comparing(u -> u.nombre().toLowerCase());

    private final DonacionesClient donaciones;
    /** Las ciudades casi no cambian: se guardan las ya consultadas por id para mostrar su nombre. */
    private final Map<Long, Ciudad> ciudadesPorId = new ConcurrentHashMap<>();

    public UbicacionesService(DonacionesClient donaciones) {
        this.donaciones = donaciones;
    }

    public List<Ubicacion> paises() {
        return donaciones.paises().stream()
                .map(p -> new Ubicacion(String.valueOf(p.id()), p.nombre())).sorted(POR_NOMBRE).toList();
    }

    public List<Ubicacion> provincias(Integer pais) {
        return donaciones.provincias(pais).stream()
                .map(p -> new Ubicacion(String.valueOf(p.id()), p.nombre())).sorted(POR_NOMBRE).toList();
    }

    public List<Ubicacion> ciudades(Long provincia) {
        return donaciones.ciudades(provincia).stream()
                .peek(c -> ciudadesPorId.put(c.id(), c))
                .map(c -> new Ubicacion(String.valueOf(c.id()), c.nombre())).sorted(POR_NOMBRE).toList();
    }

    /** País que se elige de entrada: Argentina si está cargada, si no el primero. */
    public Optional<Ubicacion> paisPorDefecto(List<Ubicacion> paises) {
        return paises.stream().filter(p -> p.nombre() != null && p.nombre().toLowerCase().startsWith("argentin"))
                .findFirst().or(() -> paises.stream().findFirst());
    }

    /** Ciudad por id (GET /ciudades/{id}), para mostrar su nombre. Vacío si no existe o el servicio no responde. */
    public Optional<Ciudad> ciudad(Long id) {
        if (id == null) return Optional.empty();
        Ciudad guardada = ciudadesPorId.get(id);
        if (guardada != null) return Optional.of(guardada);
        try {
            Optional<Ciudad> ciudad = Optional.ofNullable(donaciones.ciudad(id));
            ciudad.ifPresent(c -> ciudadesPorId.put(id, c));
            return ciudad;
        } catch (RestClientException e) {
            return Optional.empty();
        }
    }

    /** "CABA, CABA" (ciudad y provincia) o vacío si no se conoce la ciudad. */
    public String nombreCiudad(Long id) {
        return ciudad(id).map(c -> c.provincia() == null || c.provincia().nombre() == null
                        || c.provincia().nombre().equalsIgnoreCase(c.nombre())
                        ? c.nombre() : c.nombre() + ", " + c.provincia().nombre())
                .orElse("");
    }
}
