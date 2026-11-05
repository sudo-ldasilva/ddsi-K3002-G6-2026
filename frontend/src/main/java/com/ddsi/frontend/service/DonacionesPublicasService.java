package com.ddsi.frontend.service;

import com.ddsi.frontend.client.DonacionesApiDTOs.Categoria;
import com.ddsi.frontend.client.DonacionesApiDTOs.DonacionIndependiente;
import com.ddsi.frontend.client.DonacionesApiDTOs.EntidadBeneficiaria;
import com.ddsi.frontend.client.DonacionesApiDTOs.Subcategoria;
import com.ddsi.frontend.client.DonacionesClient;
import com.ddsi.frontend.model.DonacionEntregada;
import com.ddsi.frontend.model.EstadoDonacionVista;
import com.ddsi.frontend.model.ResultadoDonaciones;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Arma el registro público de donaciones entregadas a partir del servicio de donaciones.
 * Si el servicio no responde, devuelve datos de ejemplo para que las páginas sigan funcionando.
 */
@Service
public class DonacionesPublicasService {

    private static final Logger log = LoggerFactory.getLogger(DonacionesPublicasService.class);
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("es-AR"));

    private final DonacionesClient client;

    public DonacionesPublicasService(DonacionesClient client) {
        this.client = client;
    }

    public ResultadoDonaciones donacionesEntregadas() {
        try {
            return new ResultadoDonaciones(consultarEntregadas(), false);
        } catch (RestClientException e) {
            log.warn("No se pudo consultar el servicio de donaciones: {}", e.getMessage());
            return new ResultadoDonaciones(DatosDeEjemplo.DONACIONES_ENTREGADAS, true);
        }
    }

    private List<DonacionEntregada> consultarEntregadas() {
        List<DonacionIndependiente> entregadas = client.donacionesIndependientes(true).stream()
                .filter(d -> EstadoDonacionVista.ENTREGADA.name().equals(d.estadoActual()))
                .sorted(Comparator.comparing(DonacionIndependiente::fecha,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
        if (entregadas.isEmpty()) {
            return List.of();
        }

        Map<Long, Subcategoria> subcategorias = subcategoriasPorId();
        Map<UUID, String> entidadPorNecesidad = entidadPorNecesidad();

        return entregadas.stream()
                .map(d -> aVista(d, subcategorias.get(d.subcategoria()), entidadPorNecesidad.get(d.necesidad())))
                .toList();
    }

    private DonacionEntregada aVista(DonacionIndependiente donacion, Subcategoria subcategoria, String entidad) {
        String nombreBien = subcategoria != null ? subcategoria.nombre() : "Bien donado";
        String unidad = subcategoria != null && subcategoria.unidadDeConteo() != null
                ? " " + subcategoria.unidadDeConteo().toLowerCase(Locale.ROOT) : "";
        String cantidad = donacion.cantidadBienes() + unidad + " de " + nombreBien.toLowerCase(Locale.ROOT);

        LocalDate fecha = donacion.comprobante() != null && donacion.comprobante().fechaHora() != null
                ? donacion.comprobante().fechaHora().toLocalDate()
                : donacion.fecha();
        String foto = donacion.comprobante() != null && donacion.comprobante().fotos() != null
                && !donacion.comprobante().fotos().isEmpty()
                ? donacion.comprobante().fotos().getFirst() : null;

        return new DonacionEntregada(
                donacion.uuid().toString(),
                nombreBien,
                cantidad,
                entidad != null ? entidad : "Entidad beneficiaria",
                "",
                fecha != null ? FORMATO_FECHA.format(fecha) : "",
                "Foto de la entrega de " + nombreBien.toLowerCase(Locale.ROOT),
                foto,
                null, // El servicio de donaciones todavía no expone coordenadas de entrega.
                null);
    }

    private Map<Long, Subcategoria> subcategoriasPorId() {
        Map<Long, Subcategoria> resultado = new HashMap<>();
        for (Categoria categoria : client.categorias()) {
            client.subcategorias(categoria.id()).forEach(s -> resultado.put(s.id(), s));
        }
        return resultado;
    }

    private Map<UUID, String> entidadPorNecesidad() {
        Map<UUID, String> resultado = new HashMap<>();
        for (EntidadBeneficiaria entidad : client.entidadesBeneficiarias()) {
            client.necesidadesDeEntidad(entidad.id()).forEach(campania -> {
                if (campania.necesidades() != null) {
                    campania.necesidades().forEach(n -> resultado.put(n.uuid(), entidad.razonSocial()));
                }
            });
        }
        return resultado;
    }
}
