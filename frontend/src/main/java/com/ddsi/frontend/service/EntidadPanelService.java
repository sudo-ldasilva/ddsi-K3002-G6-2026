package com.ddsi.frontend.service;

import com.ddsi.frontend.client.DonacionesApiDTOs.*;
import com.ddsi.frontend.client.DonacionesClient;
import com.ddsi.frontend.client.LogisticaClient;
import com.ddsi.frontend.model.EstadoDonacionVista;
import com.ddsi.frontend.panel.DatosPanel;
import com.ddsi.frontend.panel.Modelos.DonacionEntidad;
import com.ddsi.frontend.panel.Modelos.ContactoVista;
import com.ddsi.frontend.panel.Modelos.EventoEstado;
import com.ddsi.frontend.panel.Modelos.NecesidadEntidad;
import com.ddsi.frontend.panel.Modelos.PerfilEntidad;
import com.ddsi.frontend.panel.Modelos.Traslado;
import com.ddsi.frontend.service.CatalogoService.Catalogo;
import com.ddsi.frontend.service.TrasladosService.InfoTraslado;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static com.ddsi.frontend.service.DonantePanelService.corto;
import static com.ddsi.frontend.service.DonantePanelService.estado;

/**
 * Datos del panel de la entidad beneficiaria, armados con los servicios de donaciones y logística.
 * Los métodos lanzan RestClientException si el servicio de donaciones no responde (el controlador avisa; no hay datos de ejemplo).
 * Si logística no responde, las donaciones se muestran igual, sin camión ni recorrido.
 */
@Service
public class EntidadPanelService {

    private final DonacionesClient donaciones;
    private final LogisticaClient logistica;
    private final CatalogoService catalogo;
    private final TrasladosService traslados;
    private final AlmacenFotos fotos;
    private final UbicacionesService ubicaciones;

    public EntidadPanelService(DonacionesClient donaciones, LogisticaClient logistica, CatalogoService catalogo,
                               TrasladosService traslados, AlmacenFotos fotos, UbicacionesService ubicaciones) {
        this.ubicaciones = ubicaciones;
        this.donaciones = donaciones;
        this.logistica = logistica;
        this.catalogo = catalogo;
        this.traslados = traslados;
        this.fotos = fotos;
    }

    // ---------- Perfil ----------

    /**
     * Perfil de la entidad: GET /entidadesBeneficiarias/{uuid} y su dirección (GET /direcciones/{uuid} + ciudad).
     * Si la dirección no se puede consultar, el perfil se muestra igual con la dirección vacía.
     */
    public PerfilEntidad perfil(UUID entidad) {
        EntidadBeneficiaria e = donaciones.entidadBeneficiaria(entidad);
        if (e == null) throw new IllegalStateException("El servicio de donaciones no devolvió la entidad");
        String direccion = "";
        if (e.direccion() != null) {
            try {
                Direccion d = donaciones.direccion(e.direccion());
                List<String> partes = new ArrayList<>();
                String calle = String.join(" ", Objects.requireNonNullElse(d.callePrincipal(), ""),
                        Objects.requireNonNullElse(d.altura(), "")).trim();
                if (!calle.isEmpty()) partes.add(calle);
                if (d.nroDepartamento() != null && !d.nroDepartamento().isBlank()) partes.add("Depto. " + d.nroDepartamento().trim());
                String ciudad = ubicaciones.nombreCiudad(d.ciudadId());
                if (!ciudad.isBlank()) partes.add(ciudad);
                direccion = String.join(", ", partes);
            } catch (RestClientException ignorada) {
                // la dirección queda vacía
            }
        }
        List<ContactoVista> representantes = e.representantes() == null ? List.of() : e.representantes().stream()
                .filter(r -> r != null && r.contacto() != null && r.contacto().direccion() != null)
                .map(r -> new ContactoVista(tipoContacto(r.contacto().tipoContacto()), r.contacto().direccion()))
                .toList();
        String nombre = e.razonSocial() == null || e.razonSocial().isBlank() ? "Entidad beneficiaria" : e.razonSocial();
        return new PerfilEntidad(nombre, new UsuarioActual.Usuario(nombre, null, null, null).getIniciales(),
                e.tipo(), e.telefono(), direccion, representantes);
    }

    private static String tipoContacto(String tipo) {
        if (tipo == null) return "Contacto";
        return switch (tipo) {
            case "MAIL" -> "Email";
            case "TELEFONO" -> "Teléfono";
            case "WHATSAPP" -> "WhatsApp";
            case "SMS" -> "SMS";
            default -> tipo;
        };
    }

    // ---------- Mis necesidades ----------

    /** Períodos que acepta el servicio de donaciones (enum Periodo), en el orden en que se muestran. */
    public static final List<String> PERIODOS = List.of("SEMANAL", "MENSUAL", "CUATRIMESTRAL", "ANUAL");

    /**
     * GET /entidadesBeneficiarias/{uuid}/necesidades: una fila por necesidad individual de cada campaña activa.
     * Las campañas "Periodo" las genera una campaña recurrente; su período sale de GET .../necesidadesRecurrentes.
     */
    public List<NecesidadEntidad> necesidades(UUID entidad) {
        Catalogo cat = catalogo.cargar();
        Map<UUID, Integer> cantidadPorDonacion = new HashMap<>();
        donaciones.donacionesAsignadasAEntidad(entidad).forEach(d -> cantidadPorDonacion.put(d.uuid(), d.cantidadBienes()));
        Map<UUID, CampaniaRecurrente> recurrentes = new HashMap<>();
        donaciones.necesidadesRecurrentesDeEntidad(entidad).forEach(r -> recurrentes.put(r.uuid(), r));
        List<NecesidadEntidad> lista = new ArrayList<>();
        for (CampaniaNecesidad c : donaciones.necesidadesDeEntidad(entidad)) {
            if (c.necesidades() == null) continue;
            CampaniaRecurrente recurrente = c.esDePeriodo() && c.campaniaRecurrente() != null
                    ? recurrentes.get(c.campaniaRecurrente()) : null;
            // Una recurrente desactivada ya no se muestra aunque su último período siga abierto
            if (recurrente != null && Boolean.FALSE.equals(recurrente.activo())) continue;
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
                vista.necesidadesEnCampania = c.necesidades().size();
                if (c.esDePeriodo()) {
                    vista.campaniaRecurrente = c.campaniaRecurrente() == null ? null : c.campaniaRecurrente().toString();
                    vista.periodo = recurrente != null && recurrente.periodo() != null ? recurrente.periodo() : "";
                }
                lista.add(vista);
            }
        }
        return lista;
    }

    /** POST /entidadesBeneficiarias/{uuid}/necesidadesExtraordinarias: se publica una sola vez. */
    public void registrarNecesidadExtraordinaria(UUID entidad, List<NecesidadPedido> necesidades,
                                                 String descripcion, String situacionExcepcional) {
        String situacion = situacionExcepcional == null || situacionExcepcional.isBlank() ? descripcion : situacionExcepcional.trim();
        donaciones.registrarNecesidad(entidad, new CampaniaPedido(necesidades, descripcion, situacion));
    }

    /**
     * POST /entidadesBeneficiarias/{uuid}/necesidadesRecurrentes: el servicio de donaciones publica el primer período
     * en el momento y vuelve a publicarla al empezar cada período nuevo.
     */
    public void registrarNecesidadRecurrente(UUID entidad, List<NecesidadPedido> necesidades,
                                             String descripcion, String periodo) {
        if (!PERIODOS.contains(periodo)) throw new IllegalArgumentException("Período no válido: " + periodo);
        donaciones.registrarNecesidadRecurrente(entidad, new CampaniaRecurrentePedido(periodo, descripcion,
                necesidades, true));
    }

    /**
     * La entidad da por terminada la necesidad: DELETE /campaniasNecesidad/{uuid} la saca de la lista.
     * Si es recurrente, además se desactiva la campaña recurrente (PUT /campaniasNecesidadRecurrente/{uuid} con
     * activo=false, conservando el resto de sus datos) para que no se vuelva a publicar en el próximo período.
     */
    public void desactivarNecesidad(UUID campania, UUID campaniaRecurrente) {
        if (campaniaRecurrente != null) {
            CampaniaRecurrente actual = donaciones.campaniaRecurrente(campaniaRecurrente);
            donaciones.actualizarCampaniaRecurrente(campaniaRecurrente, new CampaniaRecurrentePedido(actual.periodo(),
                    actual.descripcion(), actual.necesidadesBase() == null ? List.of() : actual.necesidadesBase(), false));
        }
        donaciones.eliminarCampania(campania);
    }

    // ---------- Asignaciones, recepción y entregas ----------

    /** Donaciones asignadas a necesidades de la entidad (GET /entidadesBeneficiarias/{uuid}/donacionesAsignadas). */
    public List<DonacionEntidad> asignadas(UUID entidad) {
        Catalogo cat = catalogo.cargar();
        Map<UUID, String> nombresDonantes = nombresDonantes();
        Map<UUID, InfoTraslado> enViaje = traslados.porDonacion();
        List<DonacionEntidad> lista = new ArrayList<>();
        for (DonacionIndependiente d : donaciones.donacionesAsignadasAEntidad(entidad)) {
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
            vista.historialReal = historialDe(d, t);
            // Se puede confirmar cuando el camión la está llevando y logística tiene la entrega abierta.
            vista.confirmable =
                    t != null
                            && t.paradaVisitada()
                            && "EN_TRASLADO".equals(t.estadoEntrega())
                            && (t.fechaLimiteConfirmacion() == null
                            || LocalDateTime.now().isBefore(t.fechaLimiteConfirmacion()));
            if (t != null && t.fechaLimiteConfirmacion() != null) {
                vista.confirmarHasta = t.fechaLimiteConfirmacion()
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy 'a las' HH:mm"));
            }
            vista.recepcionConfirmada = estado == EstadoDonacionVista.ENTREGADA;
            lista.add(vista);
        }
        return lista;
    }

    /**
     * Historial de estados con las fechas y horas reales. Lo ideal es el historial que guarda el servicio de
     * donaciones (cada estado con el momento en que empezó). Si la respuesta no lo trae, se arma solo con lo que se
     * sabe: ingreso desde el servicio de donaciones, salida en la ruta de logística y entrega desde el comprobante.
     * Nunca se muestran fechas de ejemplo.
     */
    private static List<EventoEstado> historialDe(DonacionIndependiente d, InfoTraslado t) {
        if (d.historial() != null) {
            List<EventoEstado> real = d.historial().stream()
                    .filter(c -> c.estado() != null && c.fechaInicio() != null)
                    .sorted(Comparator.comparing(CambioDeEstado::fechaInicio))
                    .map(c -> new EventoEstado(estado(c.estado()), DatosPanel.formatear(c.fechaInicio().toLocalDate()), hora(c.fechaInicio())))
                    .toList();
            if (!real.isEmpty()) return real;
        }
        List<EventoEstado> historial = new ArrayList<>();
        if (d.fecha() != null) {
            historial.add(new EventoEstado(EstadoDonacionVista.EN_DEPOSITO, DatosPanel.formatear(d.fecha()), null));
        }
        if (t != null && t.fecha() != null) {
            historial.add(new EventoEstado(EstadoDonacionVista.EN_TRASLADO, DatosPanel.formatear(t.fecha()), null));
        }
        LocalDateTime entrega = d.comprobante() == null ? null : d.comprobante().fechaHora();
        if (entrega != null) {
            historial.add(new EventoEstado(EstadoDonacionVista.ENTREGADA, DatosPanel.formatear(entrega.toLocalDate()), hora(entrega)));
        }
        return historial;
    }

    private static String hora(LocalDateTime momento) {
        return String.format("%02d:%02d", momento.getHour(), momento.getMinute());
    }

    /**
     * Confirma la recepción: valida el formato de todas las fotos, sube la primera a Catbox, carga ese link en la
     * entrega de logística (PUT /entregas/{uuid}/foto, que guarda una sola foto) y la marca como entregada
     * (POST /entregas/{uuid}/estado/entregada).
     */
    public void confirmarRecepcion(DonacionEntidad donacion, MultipartFile[] archivos) throws IOException {
        if (donacion.entregaId == null) throw new RestClientException("La donación no tiene una entrega de logística");
        UUID entrega = UUID.fromString(donacion.entregaId);
        List<MultipartFile> cargadas = archivos == null ? List.of()
                : Arrays.stream(archivos).filter(f -> f != null && !f.isEmpty()).toList();
        if (cargadas.isEmpty()) throw new IllegalArgumentException("Para confirmar necesitás cargar al menos una foto.");
        cargadas.forEach(AlmacenFotos::validar); // antes de subir nada, para no dejar fotos sueltas si alguna es inválida
        List<String> links = new ArrayList<>();
        for (MultipartFile foto : cargadas) {
            links.add(fotos.guardar(foto));
        }
        logistica.confirmarRecepcion(entrega, links);
    }

    public void informarNoRecibida(DonacionEntidad donacion, String motivo) {
        if (donacion.entregaId == null) throw new RestClientException("La donación no tiene una entrega de logística");
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("Contanos por qué no se pudo recibir la entrega.");
        }
        logistica.informarNoRecibida(UUID.fromString(donacion.entregaId), motivo.trim());
    }

    /** Donaciones de la entidad que están viajando, con camión y destino de logística. */
    public List<Traslado> entregasEnCamino(UUID entidad) {
        Catalogo cat = catalogo.cargar();
        Map<UUID, String> nombresDonantes = nombresDonantes();
        Map<UUID, InfoTraslado> enViaje = traslados.porDonacion();
        List<Traslado> lista = new ArrayList<>();
        for (DonacionIndependiente d : donaciones.donacionesAsignadasAEntidad(entidad)) {
            if (estado(d.estadoActual()) != EstadoDonacionVista.EN_TRASLADO) continue;
            InfoTraslado t = enViaje.get(d.uuid());
            Traslado traslado = new Traslado(String.valueOf(d.uuid()), cat.nombreSubcategoria(d.subcategoria()),
                    cat.cantidad(d.cantidadBienes(), d.subcategoria()), t == null || t.camion() == null ? "Sin asignar" : t.camion(),
                    null, null, null, nombresDonantes.getOrDefault(d.donante(), "Donante"),
                    t == null || t.direccion() == null ? "Sin ubicación informada" : t.direccion(), null, null, null,
                    t == null ? null : t.latitud(), t == null ? null : t.longitud());
            if (t != null) {
                traslado.recorridoUrl = t.recorridoUrl();
                traslado.recorrido = t.recorrido();
                traslado.posicionCamion = t.posicionCamion();
            }
            lista.add(traslado);
        }
        return lista;
    }

    /** Nombre de cada donante; si el listado de donantes no responde, las tarjetas dicen "Donante". */
    private Map<UUID, String> nombresDonantes() {
        Map<UUID, String> nombres = new HashMap<>();
        try {
            donaciones.donantes().forEach(d -> nombres.put(d.uuid(), d.getNombre()));
        } catch (RestClientException ignorada) {
            // se muestran sin nombre
        }
        return nombres;
    }
}