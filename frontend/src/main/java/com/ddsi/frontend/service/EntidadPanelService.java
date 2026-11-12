package com.ddsi.frontend.service;

import com.ddsi.frontend.client.DonacionesApiDTOs.*;
import com.ddsi.frontend.client.DonacionesClient;
import com.ddsi.frontend.client.LogisticaClient;
import com.ddsi.frontend.model.EstadoDonacionVista;
import com.ddsi.frontend.panel.DatosPanel;
import com.ddsi.frontend.panel.Modelos.DonacionEntidad;
import com.ddsi.frontend.panel.Modelos.NecesidadEntidad;
import com.ddsi.frontend.panel.Modelos.Traslado;
import com.ddsi.frontend.service.CatalogoService.Catalogo;
import com.ddsi.frontend.service.TrasladosService.InfoTraslado;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

import static com.ddsi.frontend.service.DonantePanelService.corto;
import static com.ddsi.frontend.service.DonantePanelService.estado;

/**
 * Datos del panel de la entidad beneficiaria, armados con los servicios de donaciones y logística.
 * Los métodos lanzan RestClientException si un servicio no responde (el controlador muestra datos de ejemplo).
 */
@Service
public class EntidadPanelService {

    private final DonacionesClient donaciones;
    private final LogisticaClient logistica;
    private final CatalogoService catalogo;
    private final TrasladosService traslados;
    private final AlmacenFotos fotos;

    public EntidadPanelService(DonacionesClient donaciones, LogisticaClient logistica, CatalogoService catalogo,
                               TrasladosService traslados, AlmacenFotos fotos) {
        this.donaciones = donaciones;
        this.logistica = logistica;
        this.catalogo = catalogo;
        this.traslados = traslados;
        this.fotos = fotos;
    }

    // ---------- Mis necesidades ----------

    /** GET /entidadesBeneficiarias/{uuid}/necesidades: una fila por necesidad individual de cada campaña. */
    public List<NecesidadEntidad> necesidades(UUID entidad) {
        Catalogo cat = catalogo.cargar();
        Map<UUID, Integer> cantidadPorDonacion = new HashMap<>();
        donaciones.donacionesIndependientes(true).forEach(d -> cantidadPorDonacion.put(d.uuid(), d.cantidadBienes()));
        List<NecesidadEntidad> lista = new ArrayList<>();
        for (CampaniaNecesidad c : donaciones.necesidadesDeEntidad(entidad)) {
            if (c.necesidades() == null) continue;
            for (NecesidadIndividual n : c.necesidades()) {
                int recibido = n.donaciones() == null ? 0
                        : n.donaciones().stream().mapToInt(d -> cantidadPorDonacion.getOrDefault(d, 0)).sum();
                String estado = recibido <= 0 ? "Abierta" : recibido >= n.cantidadNecesaria() ? "Cubierta" : "Parcialmente cubierta";
                String descripcion = c.descripcion() != null ? c.descripcion()
                        : c.situacionExcepcional() != null ? c.situacionExcepcional() : "";
                NecesidadEntidad vista = new NecesidadEntidad(corto(n.uuid()), cat.nombreSubcategoria(n.subcategoria()),
                        cat.nombreCategoria(n.subcategoria()), cat.nombreSubcategoria(n.subcategoria()),
                        cat.cantidad(n.cantidadNecesaria(), n.subcategoria()), estado, descripcion);
                vista.campania = c.uuid() == null ? null : c.uuid().toString();
                lista.add(vista);
            }
        }
        return lista;
    }

    /** POST /entidadesBeneficiarias/{uuid}/necesidadesExtraordinarias */
    public void registrarNecesidad(UUID entidad, Long subcategoria, int cantidad, String bien, String descripcion) {
        String texto = bien == null || bien.isBlank() ? descripcion : bien + ": " + descripcion;
        donaciones.registrarNecesidad(entidad, new CampaniaPedido(List.of(new NecesidadPedido(subcategoria, cantidad)), texto, texto));
    }

    /** DELETE /campaniasNecesidad/{uuid}: la entidad da por terminada la necesidad. */
    public void desactivarNecesidad(UUID campania) {
        donaciones.eliminarCampania(campania);
    }

    // ---------- Asignaciones, recepción y entregas ----------

    /** Donaciones asignadas a necesidades de la entidad (GET /donaciones/independientes?asignadas=true). */
    public List<DonacionEntidad> asignadas(UUID entidad) {
        Catalogo cat = catalogo.cargar();
        Set<UUID> necesidades = necesidadesIds(entidad);
        Map<UUID, String> nombresDonantes = new HashMap<>();
        donaciones.donantes().forEach(d -> nombresDonantes.put(d.uuid(), d.getNombre()));
        Map<UUID, InfoTraslado> enViaje = traslados.porDonacion();
        List<DonacionEntidad> lista = new ArrayList<>();
        for (DonacionIndependiente d : donaciones.donacionesIndependientes(true)) {
            if (d.necesidad() == null || !necesidades.contains(d.necesidad())) continue;
            InfoTraslado t = enViaje.get(d.uuid());
            EstadoDonacionVista estado = estado(d.estadoActual());
            String entregada = d.comprobante() != null && d.comprobante().fechaHora() != null
                    ? DatosPanel.formatear(d.comprobante().fechaHora().toLocalDate()) : null;
            DonacionEntidad vista = new DonacionEntidad(d.uuid().toString(), cat.nombreSubcategoria(d.subcategoria()),
                    cat.nombreCategoria(d.subcategoria()) + " · " + cat.nombreSubcategoria(d.subcategoria()),
                    cat.cantidad(d.cantidadBienes(), d.subcategoria()), nombresDonantes.getOrDefault(d.donante(), "Donante"),
                    DatosPanel.formatear(d.fecha()), estado,
                    t != null ? t.camion() : d.comprobante() != null ? d.comprobante().camion() : null, entregada);
            vista.entregaId = t == null ? null : t.entrega().toString();
            // Se puede confirmar cuando el camión la está llevando y logística tiene la entrega abierta.
            vista.confirmable = t != null && estado == EstadoDonacionVista.EN_TRASLADO;
            vista.recepcionConfirmada = estado == EstadoDonacionVista.ENTREGADA;
            lista.add(vista);
        }
        return lista;
    }

    /**
     * Confirma la recepción: guarda las fotos, carga la primera en la entrega de logística
     * (PUT /entregas/{uuid}/foto) y la marca como entregada (POST /entregas/{uuid}/estado/entregada).
     */
    public void confirmarRecepcion(DonacionEntidad donacion, MultipartFile[] archivos) throws IOException {
        if (donacion.entregaId == null) throw new RestClientException("La donación no tiene una entrega de logística");
        UUID entrega = UUID.fromString(donacion.entregaId);
        String primeraFoto = null;
        for (MultipartFile f : archivos) {
            if (f == null || f.isEmpty()) continue;
            String url = fotos.guardar(f);
            if (primeraFoto == null) primeraFoto = url;
        }
        if (primeraFoto != null) logistica.cargarFoto(entrega, primeraFoto);
        logistica.marcarEntregada(entrega);
    }

    /** Donaciones de la entidad que están viajando, con camión y destino de logística. */
    public List<Traslado> entregasEnCamino(UUID entidad) {
        Catalogo cat = catalogo.cargar();
        Set<UUID> necesidades = necesidadesIds(entidad);
        Map<UUID, String> nombresDonantes = new HashMap<>();
        donaciones.donantes().forEach(d -> nombresDonantes.put(d.uuid(), d.getNombre()));
        Map<UUID, InfoTraslado> enViaje = traslados.porDonacion();
        List<Traslado> lista = new ArrayList<>();
        for (DonacionIndependiente d : donaciones.donacionesIndependientes(true)) {
            if (d.necesidad() == null || !necesidades.contains(d.necesidad())
                    || estado(d.estadoActual()) != EstadoDonacionVista.EN_TRASLADO) continue;
            InfoTraslado t = enViaje.get(d.uuid());
            Traslado traslado = new Traslado(corto(d.uuid()), cat.nombreSubcategoria(d.subcategoria()),
                    cat.cantidad(d.cantidadBienes(), d.subcategoria()), t == null || t.camion() == null ? "Sin asignar" : t.camion(),
                    null, null, null, nombresDonantes.getOrDefault(d.donante(), "Donante"),
                    t == null || t.direccion() == null ? "Sin ubicación informada" : t.direccion(), null, null, null,
                    t == null ? null : t.latitud(), t == null ? null : t.longitud());
            traslado.recorridoUrl = t == null ? null : t.recorridoUrl();
            lista.add(traslado);
        }
        return lista;
    }

    private Set<UUID> necesidadesIds(UUID entidad) {
        Set<UUID> ids = new HashSet<>();
        for (CampaniaNecesidad c : donaciones.necesidadesDeEntidad(entidad)) {
            if (c.necesidades() != null) c.necesidades().forEach(n -> ids.add(n.uuid()));
        }
        return ids;
    }
}
