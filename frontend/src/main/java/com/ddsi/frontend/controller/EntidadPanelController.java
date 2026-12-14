package com.ddsi.frontend.controller;

import com.ddsi.frontend.client.DonacionesApiDTOs.NecesidadPedido;
import com.ddsi.frontend.model.EstadoDonacionVista;
import com.ddsi.frontend.panel.Modelos.DonacionEntidad;
import com.ddsi.frontend.panel.Modelos.NecesidadEntidad;
import com.ddsi.frontend.panel.Modelos.Opcion;
import com.ddsi.frontend.panel.Modelos.Traslado;
import com.ddsi.frontend.service.CatalogoService;
import com.ddsi.frontend.service.EntidadPanelService;
import com.ddsi.frontend.service.UsuarioActual;
import com.ddsi.frontend.service.UsuarioActual.Usuario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Panel de la entidad beneficiaria (siempre con datos reales de la entidad logueada).
 * - Mis necesidades: GET/POST de necesidades del servicio de donaciones.
 * - Asignaciones y entregas: GET /entidadesBeneficiarias/{uuid}/donacionesAsignadas + recorridos y entregas de logística.
 * - Confirmar recepción: la entidad confirma con una o varias fotos el día de llegada del camión (logística la marca entregada).
 * Si el servicio de donaciones no responde o el usuario no tiene entidad, la página lo avisa y queda vacía.
 */
@Controller
public class EntidadPanelController {

    private static final Logger log = LoggerFactory.getLogger(EntidadPanelController.class);
    private static final String DONACIONES = "el servicio de donaciones";
    /** Únicas unidades de medida admitidas para las necesidades. */
    public static final List<String> UNIDADES = List.of("kg", "l");

    private final EntidadPanelService servicio;
    private final CatalogoService catalogo;
    private final UsuarioActual usuarioActual;

    public EntidadPanelController(EntidadPanelService servicio, CatalogoService catalogo,
                                  UsuarioActual usuarioActual) {
        this.servicio = servicio;
        this.catalogo = catalogo;
        this.usuarioActual = usuarioActual;
    }

    @GetMapping("/entidad/mis-necesidades")
    public String misNecesidades(Model model) {
        List<NecesidadEntidad> necesidades = cargar(model, () -> servicio.necesidades(entidadId(model)), List.of());
        Map<String, Long> resumen = new LinkedHashMap<>();
        resumen.put("Abiertas", contar(necesidades, "Abierta"));
        resumen.put("Parciales", contar(necesidades, "Parcialmente cubierta"));
        resumen.put("Cubiertas", contar(necesidades, "Cubierta"));
        CatalogoService.Catalogo cat = cargar(model, catalogo::cargar, null);
        Map<String, List<Opcion>> categorias = cat == null ? Map.of() : cat.opcionesSubcategorias();
        model.addAttribute("necesidades", necesidades);
        model.addAttribute("campanias", agruparPorCampania(necesidades));
        model.addAttribute("resumen", resumen);
        model.addAttribute("categorias", categorias);
        model.addAttribute("periodos", EntidadPanelService.PERIODOS);
        return "entidad/mis-necesidades";
    }

    /**
     * Registra una campaña de necesidad con una o más necesidades individuales (cada una es una subcategoría + cantidad;
     * la subcategoría llega como id). La unidad de la cantidad no se carga: la define la subcategoría (unidadDeConteo).
     * La entidad pide por categoría y subcategoría, nunca por un bien en particular: eso lo decide quien dona.
     * tipo EXTRAORDINARIA: se publica una sola vez (POST .../necesidadesExtraordinarias).
     * tipo RECURRENTE: se vuelve a publicar en cada período (POST .../necesidadesRecurrentes).
     */
    @PostMapping("/entidad/mis-necesidades")
    public String registrarNecesidad(@ModelAttribute NecesidadesForm form, Model model, RedirectAttributes redirect) {
        List<NecesidadItemForm> items = form.getNecesidades() == null ? List.of() : form.getNecesidades();
        boolean recurrente = "RECURRENTE".equals(form.getTipo());
        String error = items.isEmpty() ? "Agregá al menos una necesidad."
                : items.stream().anyMatch(i -> !esId(i.getSubcategoria())) ? "Elegí la categoría y la subcategoría de cada necesidad."
                  : items.stream().anyMatch(i -> i.getCantidad() == null || i.getCantidad() < 1) ? "La cantidad de cada necesidad debe ser mayor a cero."
                    : items.stream().map(NecesidadItemForm::getSubcategoria).distinct().count() < items.size()
                      ? "No repitas la misma subcategoría en una campaña: sumá las cantidades en una sola necesidad."
                      : form.getDescripcion() == null || form.getDescripcion().isBlank() ? "Completá la descripción de la necesidad."
                        : recurrente && !EntidadPanelService.PERIODOS.contains(form.getPeriodo()) ? "Elegí cada cuánto se repite la necesidad."
                          : null;
        if (error != null) {
            redirect.addFlashAttribute("mensaje", error);
            redirect.addFlashAttribute("mensajeError", true);
            return "redirect:/entidad/mis-necesidades";
        }
        boolean varias = items.size() > 1;
        String exito = recurrente
                ? (varias ? "Necesidades recurrentes registradas: se van a publicar de nuevo " : "Necesidad recurrente registrada: se va a publicar de nuevo ")
                  + NecesidadEntidad.textoPeriodo(form.getPeriodo()) + "."
                : varias ? "Se registraron " + items.size() + " necesidades correctamente." : "Necesidad registrada correctamente.";
        try {
            List<NecesidadPedido> pedidos = items.stream()
                    .map(i -> new NecesidadPedido(Long.valueOf(i.getSubcategoria()), i.getCantidad()))
                    .toList();
            if (recurrente) {
                servicio.registrarNecesidadRecurrente(entidadId(model), pedidos, form.getDescripcion(), form.getPeriodo());
            } else {
                servicio.registrarNecesidadExtraordinaria(entidadId(model), pedidos, form.getDescripcion(), form.getSituacion());
            }
            redirect.addFlashAttribute("mensaje", exito);
        } catch (RestClientException | IllegalStateException | IllegalArgumentException e) {
            log.warn("No se pudo registrar la necesidad: {}", e.getMessage());
            redirect.addFlashAttribute("mensaje", "No pudimos registrar la necesidad. Intentá de nuevo.");
            redirect.addFlashAttribute("mensajeError", true);
        }
        return "redirect:/entidad/mis-necesidades";
    }

    /**
     * Agrupa las necesidades por campaña, respetando el orden en que llegan. Desactivar actúa sobre la campaña entera,
     * así que el listado muestra una campaña por bloque y una sola acción "Desactivar" por campaña. Una necesidad sin
     * campaña conocida (datos de ejemplo) queda como una campaña de una sola necesidad.
     */
    static List<CampaniaVista> agruparPorCampania(List<NecesidadEntidad> necesidades) {
        Map<String, List<NecesidadEntidad>> grupos = new LinkedHashMap<>();
        for (NecesidadEntidad n : necesidades) {
            String clave = n.campania != null && !n.campania.isBlank() ? n.campania : "necesidad-" + n.id;
            grupos.computeIfAbsent(clave, k -> new ArrayList<>()).add(n);
        }
        return grupos.values().stream().map(CampaniaVista::new).toList();
    }

    /** Una campaña de necesidad en el listado: sus datos y sus necesidades individuales. */
    public static class CampaniaVista {
        private final List<NecesidadEntidad> necesidades;

        CampaniaVista(List<NecesidadEntidad> necesidades) {
            this.necesidades = necesidades;
        }

        private NecesidadEntidad primera() { return necesidades.getFirst(); }

        public List<NecesidadEntidad> getNecesidades() { return necesidades; }
        /** Campaña del servicio de donaciones (lo que se desactiva). Null en los datos de ejemplo. */
        public String getCampania() { return primera().campania; }
        public String getCampaniaRecurrente() { return primera().campaniaRecurrente; }
        /** Identificador del bloque en el listado (la paginación cuenta por este id). */
        public String getId() { return getCampania() != null ? getCampania() : primera().id; }
        public boolean isRecurrente() { return primera().isRecurrente(); }
        /** Con la suscripción activa se ofrece "Desuscribirme" en lugar de "Desactivar campaña". */
        public boolean isSuscripta() { return primera().suscripta; }
        public String getTipo() { return primera().getTipo(); }
        public String getDetalleTipo() { return primera().getDetalleTipo(); }
        public String getDescripcion() { return primera().descripcion; }

        /**
         * True si alguna de sus necesidades ya recibió una asignación (está "Parcialmente cubierta" o "Cubierta").
         * Una campaña así no se puede desactivar (la suscripción de la que viene sí se puede cancelar).
         */
        public boolean isConAsignaciones() {
            return necesidades.stream().anyMatch(n -> !"Abierta".equals(n.estado));
        }

        /** "1 necesidad" o "3 necesidades". */
        public String getResumen() {
            return necesidades.size() + (necesidades.size() == 1 ? " necesidad" : " necesidades");
        }

        /** Texto de confirmación de "Desactivar": deja claro que se desactiva la campaña con todas sus necesidades. */
        public String getTextoDesactivar() {
            NecesidadEntidad n = primera();
            String que = necesidades.size() == 1
                    ? "La necesidad de " + n.bien + " (" + n.cantidad + ")"
                    : "La campaña con sus " + necesidades.size() + " necesidades";
            return que + " dejará de estar publicada para las personas donantes.";
        }
    }

    /** Campaña de necesidad del formulario: los datos de la campaña y una fila por necesidad individual (necesidades[i].campo). */
    public static class NecesidadesForm {
        private String tipo = "EXTRAORDINARIA";
        private String periodo, situacion, descripcion;
        private List<NecesidadItemForm> necesidades = new ArrayList<>();

        public String getTipo() { return tipo; }
        public void setTipo(String tipo) { this.tipo = tipo; }
        public String getPeriodo() { return periodo; }
        public void setPeriodo(String periodo) { this.periodo = periodo; }
        public String getSituacion() { return situacion; }
        public void setSituacion(String situacion) { this.situacion = situacion; }
        public String getDescripcion() { return descripcion; }
        public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
        public List<NecesidadItemForm> getNecesidades() { return necesidades; }
        public void setNecesidades(List<NecesidadItemForm> necesidades) { this.necesidades = necesidades; }
    }

    /** Una necesidad individual: subcategoría (id) y cantidad. La categoría solo sirve para filtrar el desplegable. */
    public static class NecesidadItemForm {
        private String subcategoria;
        private Integer cantidad;

        public String getSubcategoria() { return subcategoria; }
        public void setSubcategoria(String subcategoria) { this.subcategoria = subcategoria; }
        public Integer getCantidad() { return cantidad; }
        public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    }

    /**
     * La entidad da por terminada una campaña de necesidad activa (no hay fecha límite: se desactiva a mano).
     * Elimina la campaña en el servicio de donaciones. Las de una suscripción activa no se desactivan: ver desuscribir.
     * Una campaña que ya tiene donaciones asignadas no se puede desactivar.
     */
    @PostMapping("/entidad/mis-necesidades/{id}/desactivar")
    public String desactivarNecesidad(@PathVariable String id, @RequestParam(required = false) String campania,
                                      Model model, RedirectAttributes redirect) {
        if (campania != null && !campania.isBlank()) {
            try {
                // Se vuelve a consultar el estado actual: el botón puede estar desactualizado (la asignación pudo ocurrir
                // después de cargar la página) y el servicio de donaciones no valida esto por su cuenta.
                boolean conAsignaciones = agruparPorCampania(servicio.necesidades(entidadId(model))).stream()
                        .anyMatch(c -> campania.equals(c.getCampania()) && c.isConAsignaciones());
                if (conAsignaciones) {
                    redirect.addFlashAttribute("mensaje", "No se puede desactivar la campaña porque ya tiene donaciones asignadas.");
                    redirect.addFlashAttribute("mensajeError", true);
                    return "redirect:/entidad/mis-necesidades";
                }
                servicio.desactivarNecesidad(UUID.fromString(campania));
                redirect.addFlashAttribute("mensaje", "La campaña quedó desactivada.");
            } catch (RestClientException | IllegalStateException | IllegalArgumentException e) {
                log.warn("No se pudo desactivar la campaña: {}", e.getMessage());
                redirect.addFlashAttribute("mensaje", "No pudimos desactivar la campaña. Intentá de nuevo.");
                redirect.addFlashAttribute("mensajeError", true);
            }
        } else {
            redirect.addFlashAttribute("mensaje", "No pudimos identificar la campaña. Actualizá la página e intentá de nuevo.");
            redirect.addFlashAttribute("mensajeError", true);
        }
        return "redirect:/entidad/mis-necesidades";
    }

    /** Cancela la suscripción a una campaña recurrente, tenga o no donaciones asignadas. No elimina necesidades. */
    @PostMapping("/entidad/mis-necesidades/suscripciones/{campaniaRecurrente}/desuscribir")
    public String desuscribir(@PathVariable String campaniaRecurrente, Model model, RedirectAttributes redirect) {
        try {
            servicio.desuscribir(entidadId(model), UUID.fromString(campaniaRecurrente));
            redirect.addFlashAttribute("mensaje", "Te desuscribiste: no se van a publicar períodos nuevos.");
        } catch (RestClientException | IllegalStateException | IllegalArgumentException e) {
            log.warn("No se pudo cancelar la suscripción: {}", e.getMessage());
            redirect.addFlashAttribute("mensaje", "No pudimos desuscribirte. Intentá de nuevo.");
            redirect.addFlashAttribute("mensajeError", true);
        }
        return "redirect:/entidad/mis-necesidades";
    }

    /**
     * Perfil de la entidad: GET /entidadesBeneficiarias/{uuid} del servicio de donaciones (sin datos de ejemplo).
     * Si el usuario no está vinculado a una entidad o el servicio no responde, se muestra el motivo.
     */
    @GetMapping("/entidad/perfil")
    public String perfil(Model model) {
        UUID entidad;
        try {
            entidad = entidadId(model);
        } catch (IllegalStateException e) {
            model.addAttribute("perfilError", "Tu usuario no está vinculado a ninguna entidad beneficiaria registrada. "
                    + "Pedile a la administración de DonaTrack que revise tu cuenta.");
            return "entidad/perfil";
        } catch (RestClientException e) {
            log.warn("No se pudo consultar la entidad: {}", e.getMessage());
            model.addAttribute("perfilError", "No pudimos conectarnos con el servicio de donaciones. Probá de nuevo en unos minutos.");
            return "entidad/perfil";
        }
        try {
            model.addAttribute("perfil", servicio.perfil(entidad));
        } catch (RestClientException | IllegalStateException e) {
            log.warn("No se pudo armar el perfil de la entidad: {}", e.getMessage());
            model.addAttribute("perfilError", "No pudimos cargar el perfil de la entidad. Probá de nuevo en unos minutos.");
            return "entidad/perfil";
        }
        try {
            model.addAttribute("necesidadesActivas", servicio.necesidades(entidad).size());
        } catch (RestClientException e) {
            log.warn("No se pudieron contar las necesidades de la entidad: {}", e.getMessage());
        }
        return "entidad/perfil";
    }

    @GetMapping("/entidad/donaciones-asignadas")
    public String donacionesAsignadas(Model model) {
        List<DonacionEntidad> donaciones = asignadas(model);
        model.addAttribute("donaciones", donaciones);
        model.addAttribute("enTraslado", donaciones.stream().filter(d -> d.estado == EstadoDonacionVista.EN_TRASLADO).count());
        model.addAttribute("pendientes", donaciones.stream().filter(DonacionEntidad::isPendienteDeConfirmar).count());
        return "entidad/donaciones-asignadas";
    }

    @GetMapping("/entidad/confirmar-recepcion")
    public String confirmarRecepcion(@RequestParam(required = false) String id, Model model) {
        List<DonacionEntidad> donaciones = asignadas(model);
        DonacionEntidad donacion = donaciones.stream()
                .filter(d -> d.isPendienteDeConfirmar() && (id == null || d.id.equals(id)))
                .findFirst()
                .orElseGet(() -> donaciones.stream().filter(DonacionEntidad::isPendienteDeConfirmar).findFirst().orElse(null));
        model.addAttribute("donacion", donacion);
        // Una opción por entrega pendiente, cada una con todos sus bienes
        model.addAttribute("entregas", donaciones.stream()
                .filter(DonacionEntidad::isPendienteDeConfirmar)
                .collect(Collectors.groupingBy(DonacionEntidad::getClaveEntrega, LinkedHashMap::new, Collectors.toList()))
                .values());
        model.addAttribute("bienes", donacion == null ? List.of() : bienesDeLaEntrega(donaciones, donacion));
        model.addAttribute("confirmada", false);
        model.addAttribute("rechazada", false);
        migaAsignaciones(model);
        return "entidad/confirmar-recepcion";
    }

    @PostMapping("/entidad/confirmar-recepcion")
    public String procesarRecepcion(@RequestParam String id,
                                    @RequestParam(name = "fotos", required = false) MultipartFile[] fotos,
                                    Model model) {
        boolean hayFotos = fotos != null && Arrays.stream(fotos).filter(Objects::nonNull).anyMatch(f -> !f.isEmpty());
        if (!hayFotos) {
            model.addAttribute("mensaje", "Para confirmar necesitás cargar al menos una foto.");
            model.addAttribute("mensajeError", true);
            return confirmarRecepcion(id, model);
        }
        List<DonacionEntidad> donaciones = asignadas(model);
        DonacionEntidad donacion = donaciones.stream().filter(d -> d.id.equals(id)).findFirst().orElse(null);
        if (donacion == null) {
            return confirmarRecepcion(null, model);
        }
        List<DonacionEntidad> bienes = bienesDeLaEntrega(donaciones, donacion);
        try {
            servicio.confirmarRecepcion(donacion, fotos);
        } catch (IllegalArgumentException e) {
            model.addAttribute("mensaje", e.getMessage());
            model.addAttribute("mensajeError", true);
            return confirmarRecepcion(id, model);
        } catch (HttpClientErrorException.Conflict e) {
            log.warn("Logística rechazó la confirmación de la recepción: {}", e.getMessage());
            model.addAttribute("mensaje", "Esta entrega ya no se puede confirmar: venció el plazo para hacerlo.");
            model.addAttribute("mensajeError", true);
            return confirmarRecepcion(id, model);
        } catch (RestClientException | IOException e) {
            log.warn("No se pudo confirmar la recepción: {}", e.getMessage());
            model.addAttribute("mensaje", "No pudimos confirmar la recepción. Intentá de nuevo.");
            model.addAttribute("mensajeError", true);
            return confirmarRecepcion(id, model);
        }
        bienes.forEach(b -> b.recepcionConfirmada = true);
        model.addAttribute("bienes", bienes);
        model.addAttribute("mensaje", "Recepción confirmada.");
        model.addAttribute("donacion", donacion);
        model.addAttribute("confirmada", true);
        migaAsignaciones(model);
        return "entidad/confirmar-recepcion";
    }

    @PostMapping("/entidad/rechazar-recepcion")
    public String procesarNoRecepcion(@RequestParam String id,
                                      @RequestParam(required = false) String motivo,
                                      Model model) {
        List<DonacionEntidad> donaciones = asignadas(model);
        DonacionEntidad donacion = donaciones.stream().filter(d -> d.id.equals(id)).findFirst().orElse(null);
        if (donacion == null) {
            return confirmarRecepcion(null, model);
        }
        List<DonacionEntidad> bienes = bienesDeLaEntrega(donaciones, donacion);
        try {
            servicio.informarNoRecibida(donacion, motivo);
        } catch (IllegalArgumentException e) {
            model.addAttribute("mensaje", e.getMessage());
            model.addAttribute("mensajeError", true);
            return confirmarRecepcion(id, model);
        } catch (HttpClientErrorException.Conflict e) {
            log.warn("Logística rechazó informar la entrega como no recibida: {}", e.getMessage());
            model.addAttribute("mensaje", "Esta entrega ya no se puede modificar.");
            model.addAttribute("mensajeError", true);
            return confirmarRecepcion(id, model);
        } catch (RestClientException e) {
            log.warn("No se pudo informar la entrega como no recibida: {}", e.getMessage());
            model.addAttribute("mensaje", "No pudimos registrar el aviso. Intentá de nuevo.");
            model.addAttribute("mensajeError", true);
            return confirmarRecepcion(id, model);
        }
        model.addAttribute("mensaje", "Registramos que la entrega no se recibió correctamente.");
        model.addAttribute("donacion", donacion);
        model.addAttribute("bienes", bienes);
        model.addAttribute("confirmada", false);
        model.addAttribute("rechazada", true);
        migaAsignaciones(model);
        return "entidad/confirmar-recepcion";
    }

    @GetMapping("/entidad/entregas-en-camino")
    public String entregasEnCamino(Model model) {
        List<Traslado> traslados = cargar(model, () -> servicio.entregasEnCamino(entidadId(model)), List.of());
        model.addAttribute("traslados", traslados);
        model.addAttribute("trasladosMapa", DonantePanelController.paraMapa(traslados, true));
        return "entidad/entregas-en-camino";
    }

    // ---------- Auxiliares ----------

    /** Todos los bienes pendientes que viajan en la misma entrega que la donación elegida. */
    private static List<DonacionEntidad> bienesDeLaEntrega(List<DonacionEntidad> donaciones, DonacionEntidad elegida) {
        return donaciones.stream()
                .filter(d -> d.isPendienteDeConfirmar() && d.getClaveEntrega().equals(elegida.getClaveEntrega()))
                .toList();
    }

    private List<DonacionEntidad> asignadas(Model model) {
        return cargar(model, () -> servicio.asignadas(entidadId(model)), List.of());
    }

    /**
     * Pide los datos reales; si la entidad no se puede identificar o el servicio de donaciones no responde,
     * deja el motivo en "avisoPanel" (lo muestra el shell del panel) y devuelve el valor vacío. No hay datos de ejemplo.
     */
    private <T> T cargar(Model model, Supplier<T> real, T vacio) {
        try {
            return real.get();
        } catch (IllegalStateException e) {
            log.warn("Panel de entidad sin entidad vinculada: {}", e.getMessage());
            model.addAttribute("avisoPanel", "Tu usuario no está vinculado a ninguna entidad beneficiaria registrada. "
                    + "Pedile a la administración de DonaTrack que revise tu cuenta.");
        } catch (RestClientException e) {
            log.warn("Sin datos de {}: {}", DONACIONES, e.getMessage());
            model.addAttribute("avisoPanel", "No pudimos conectarnos con " + DONACIONES + ". Probá de nuevo en unos minutos.");
        }
        return vacio;
    }

    /** UUID de la entidad del representante logueado. */
    private UUID entidadId(Model model) {
        Usuario u = usuarioActual.entidad().orElseThrow(() -> new IllegalStateException("No hay una entidad para mostrar"));
        model.addAttribute("usuarioPanel", u);
        if (u.referenciaUuid() == null) throw new IllegalStateException("El usuario no está vinculado a una entidad");
        return u.referenciaUuid();
    }

    private static boolean esId(String valor) {
        return valor != null && valor.matches("\\d+");
    }

    /** "Confirmar recepción" se alcanza desde "Asignaciones realizadas": Inicio > Asignaciones realizadas > Confirmar recepción. */
    private static void migaAsignaciones(Model model) {
        model.addAttribute("migaPadreTitulo", "Asignaciones realizadas");
        model.addAttribute("migaPadreHref", "/entidad/donaciones-asignadas");
    }

    private static long contar(List<NecesidadEntidad> necesidades, String estado) {
        return necesidades.stream().filter(n -> n.estado.equals(estado)).count();
    }
}