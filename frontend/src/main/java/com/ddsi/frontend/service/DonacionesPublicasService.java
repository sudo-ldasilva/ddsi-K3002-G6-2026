package com.ddsi.frontend.service;

import com.ddsi.frontend.client.DonacionesApiDTOs.Categoria;
import com.ddsi.frontend.client.DonacionesApiDTOs.DonacionIndependiente;
import com.ddsi.frontend.client.DonacionesApiDTOs.Subcategoria;
import com.ddsi.frontend.client.DonacionesClient;
import com.ddsi.frontend.client.LogisticaClient;
import com.ddsi.frontend.client.LogisticaClient.DireccionLogistica;
import com.ddsi.frontend.client.LogisticaClient.DonacionEnEntrega;
import com.ddsi.frontend.client.LogisticaClient.Entrega;
import com.ddsi.frontend.model.DonacionEntregada;
import com.ddsi.frontend.model.ResultadoDonaciones;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Registro público de entregas realizadas (inicio, galería y mapa).
 * Las entregas salen de GET /entregas?estado=ENTREGADA del servicio de logística: ahí queda registrado
 * cuando el chofer o la entidad confirman la recepción. Cada donación de la entrega es una tarjeta, con la
 * foto del bien donado (si la tiene; la foto de recepción no se muestra) y la ubicación de la entidad.
 * El servicio de donaciones completa el bien, la cantidad, la fecha y la foto; si no responde, se muestran igual.
 * Si logística no responde, la lista queda vacía y la página avisa (no hay datos de ejemplo).
 */
@Service
public class DonacionesPublicasService {

    private static final Logger log = LoggerFactory.getLogger(DonacionesPublicasService.class);
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("es-AR"));

    private final LogisticaClient logistica;
    private final DonacionesClient donaciones;

    public DonacionesPublicasService(LogisticaClient logistica, DonacionesClient donaciones) {
        this.logistica = logistica;
        this.donaciones = donaciones;
    }

    public ResultadoDonaciones donacionesEntregadas() {
        List<Entrega> entregas;
        try {
            entregas = logistica.entregas("ENTREGADA");
        } catch (RestClientException e) {
            log.warn("No se pudieron consultar las entregas realizadas en logística: {}", e.getMessage());
            return new ResultadoDonaciones(List.of(), true);
        }
        if (entregas.isEmpty()) return new ResultadoDonaciones(List.of(), false);

        Map<UUID, DonacionIndependiente> detalle = new HashMap<>();
        Map<Long, Subcategoria> subcategorias = new HashMap<>();
        try {
            donaciones.todasLasIndependientes().forEach(d -> detalle.put(d.uuid(), d));
            subcategorias = subcategoriasPorId();
        } catch (RestClientException e) {
            log.warn("Sin detalle del servicio de donaciones para las entregas: {}", e.getMessage());
        }

        record Tarjeta(DonacionEntregada vista, LocalDate fecha) {
        }
        List<Tarjeta> tarjetas = new ArrayList<>();
        for (Entrega entrega : entregas) {
            if (entrega.donaciones() == null) continue;
            for (DonacionEnEntrega d : entrega.donaciones()) {
                if (d == null || d.uuid() == null) continue;
                DonacionIndependiente info = detalle.get(d.uuid());
                LocalDate fecha = fecha(info);
                tarjetas.add(new Tarjeta(aVista(entrega, d, info, info == null ? null : subcategorias.get(info.subcategoria()), fecha), fecha));
            }
        }
        // Las más recientes primero (las que no tienen fecha, al final)
        tarjetas.sort(Comparator.comparing(Tarjeta::fecha, Comparator.nullsLast(Comparator.reverseOrder())));
        return new ResultadoDonaciones(tarjetas.stream().map(Tarjeta::vista).toList(), false);
    }

    private DonacionEntregada aVista(Entrega entrega, DonacionEnEntrega donacion, DonacionIndependiente info,
                                     Subcategoria subcategoria, LocalDate fecha) {
        String nombreBien = subcategoria != null ? subcategoria.nombre() : "Bien donado";
        String cantidad;
        if (info != null) {
            String unidad = subcategoria != null && subcategoria.unidadDeConteo() != null
                    ? " " + subcategoria.unidadDeConteo().toLowerCase(Locale.ROOT) : "";
            cantidad = info.cantidadBienes() + unidad + " de " + nombreBien.toLowerCase(Locale.ROOT);
        } else {
            cantidad = "Donación entregada";
        }
        String entidad = primeroConTexto(donacion.razonSocial(), entrega.razonSocial(), "Entidad beneficiaria");
        DireccionLogistica destino = donacion.direccionEntidad();
        boolean conUbicacion = destino != null && destino.latitud() != null && destino.longitud() != null
                && (destino.latitud() != 0 || destino.longitud() != 0);
        // Foto del bien donado (link cargado desde el back), no la de recepción; sin foto queda el placeholder
        String foto = info == null || info.fotos() == null ? null
                : info.fotos().stream().map(AlmacenFotos::paraMostrar).filter(Objects::nonNull).findFirst().orElse(null);
        return new DonacionEntregada(
                donacion.uuid().toString(),
                nombreBien,
                cantidad,
                entidad,
                fecha != null ? FORMATO_FECHA.format(fecha) : "",
                foto != null ? "Foto de " + nombreBien.toLowerCase(Locale.ROOT) : "Sin foto del bien",
                foto,
                conUbicacion ? destino.latitud() : null,
                conUbicacion ? destino.longitud() : null);
    }

    /** Fecha de la entrega: la del comprobante si existe; si no, la de la donación. */
    private static LocalDate fecha(DonacionIndependiente info) {
        if (info == null) return null;
        if (info.comprobante() != null && info.comprobante().fechaHora() != null) {
            return info.comprobante().fechaHora().toLocalDate();
        }
        return info.fecha();
    }

    private static String primeroConTexto(String... opciones) {
        for (String o : opciones) if (o != null && !o.isBlank()) return o;
        return "";
    }

    private Map<Long, Subcategoria> subcategoriasPorId() {
        Map<Long, Subcategoria> resultado = new HashMap<>();
        for (Categoria categoria : donaciones.categorias()) {
            donaciones.subcategorias(categoria.id()).forEach(s -> resultado.put(s.id(), s));
        }
        return resultado;
    }
}
