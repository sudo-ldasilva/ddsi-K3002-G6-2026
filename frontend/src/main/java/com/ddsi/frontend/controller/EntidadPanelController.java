package com.ddsi.frontend.controller;

import com.ddsi.frontend.model.EstadoDonacionVista;
import com.ddsi.frontend.panel.DatosPanel;
import com.ddsi.frontend.panel.Historial;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

import static com.ddsi.frontend.controller.Respaldo.conRespaldo;
import static com.ddsi.frontend.controller.Respaldo.esDemostracion;

/**
 * Panel de la entidad beneficiaria.
 * - Mis necesidades: GET/POST de necesidades del servicio de donaciones.
 * - Asignaciones y entregas: donaciones independientes + recorridos y entregas de logística.
 * - Confirmar recepción: foto y estado "entregada" de la entrega en logística.
 * Si un servicio no responde se muestran (y modifican en memoria) los datos de ejemplo de {@link DatosPanel}.
 */
@Controller
public class EntidadPanelController {

    private static final Logger log = LoggerFactory.getLogger(EntidadPanelController.class);
    private static final String DONACIONES = "el servicio de donaciones";

    private final DatosPanel datos;
    private final EntidadPanelService servicio;
    private final CatalogoService catalogo;
    private final UsuarioActual usuarioActual;

    public EntidadPanelController(DatosPanel datos, EntidadPanelService servicio, CatalogoService catalogo,
                                  UsuarioActual usuarioActual) {
        this.datos = datos;
        this.servicio = servicio;
        this.catalogo = catalogo;
        this.usuarioActual = usuarioActual;
    }

    @GetMapping("/entidad/mis-necesidades")
    public String misNecesidades(Model model) {
        List<NecesidadEntidad> necesidades = conRespaldo(model, DONACIONES,
                () -> servicio.necesidades(entidadId(model)), () -> datos.necesidades);
        Map<String, Long> resumen = new LinkedHashMap<>();
        resumen.put("Abiertas", contar(necesidades, "Abierta"));
        resumen.put("Parciales", contar(necesidades, "Parcialmente cubierta"));
        resumen.put("Cubiertas", contar(necesidades, "Cubierta"));
        resumen.put("Vencidas", contar(necesidades, "Vencida"));
        Map<String, List<Opcion>> categorias = esDemostracion(model) ? CatalogoService.opcionesDeEjemplo()
                : conRespaldo(model, DONACIONES, () -> catalogo.cargar().opcionesSubcategorias(), CatalogoService::opcionesDeEjemplo);
        model.addAttribute("necesidades", necesidades);
        model.addAttribute("resumen", resumen);
        model.addAttribute("categorias", categorias);
        return "entidad/mis-necesidades";
    }

    /**
     * Registra la necesidad en el servicio de donaciones (la subcategoría llega como id).
     * Si el servicio no responde, en modo demostración se agrega a los datos de ejemplo.
     */
    @PostMapping("/entidad/mis-necesidades")
    public String registrarNecesidad(@RequestParam String bien, @RequestParam String categoria,
                                     @RequestParam String subcategoria, @RequestParam String descripcion,
                                     @RequestParam int cantidad, @RequestParam String unidad,
                                     @RequestParam(required = false) LocalDate fechaLimite,
                                     Model model, RedirectAttributes redirect) {
        if (esId(subcategoria)) {
            try {
                servicio.registrarNecesidad(entidadId(model), Long.valueOf(subcategoria), cantidad, bien, descripcion);
                redirect.addFlashAttribute("mensaje", "Necesidad registrada correctamente.");
            } catch (RestClientException | IllegalStateException e) {
                log.warn("No se pudo registrar la necesidad: {}", e.getMessage());
                redirect.addFlashAttribute("mensaje", "No pudimos registrar la necesidad. Intentá de nuevo.");
                redirect.addFlashAttribute("mensajeError", true);
            }
        } else {
            datos.necesidades.addFirst(new NecesidadEntidad(datos.siguienteId("NEC"), bien, categoria, subcategoria,
                    cantidad + " " + unidad, "Abierta", DatosPanel.formatear(fechaLimite), descripcion));
            redirect.addFlashAttribute("mensaje", "Necesidad registrada correctamente (datos de ejemplo).");
        }
        return "redirect:/entidad/mis-necesidades";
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
        model.addAttribute("confirmada", false);
        model.addAttribute("historial", Historial.de(donacion == null ? EstadoDonacionVista.ENTREGADA : donacion.estado));
        migaAsignaciones(model);
        return "entidad/confirmar-recepcion";
    }

    @PostMapping("/entidad/confirmar-recepcion")
    public String procesarRecepcion(@RequestParam String id,
                                    @RequestParam(name = "fotos", required = false) MultipartFile[] fotos,
                                    @RequestParam(required = false) String observaciones,
                                    Model model) {
        boolean hayFotos = fotos != null && Arrays.stream(fotos).filter(Objects::nonNull).anyMatch(f -> !f.isEmpty());
        if (!hayFotos) {
            model.addAttribute("mensaje", "Para confirmar necesitás cargar al menos una foto.");
            model.addAttribute("mensajeError", true);
            return confirmarRecepcion(id, model);
        }
        DonacionEntidad donacion = asignadas(model).stream().filter(d -> d.id.equals(id)).findFirst().orElse(null);
        if (donacion == null) {
            return confirmarRecepcion(null, model);
        }
        if (!esDemostracion(model)) {
            try {
                servicio.confirmarRecepcion(donacion, fotos);
            } catch (RestClientException | IOException e) {
                log.warn("No se pudo confirmar la recepción: {}", e.getMessage());
                model.addAttribute("mensaje", "No pudimos confirmar la recepción. Intentá de nuevo.");
                model.addAttribute("mensajeError", true);
                return confirmarRecepcion(id, model);
            }
        }
        donacion.recepcionConfirmada = true;
        model.addAttribute("mensaje", "Recepción confirmada.");
        model.addAttribute("donacion", donacion);
        model.addAttribute("confirmada", true);
        migaAsignaciones(model);
        return "entidad/confirmar-recepcion";
    }

    @GetMapping("/entidad/entregas-en-camino")
    public String entregasEnCamino(Model model) {
        List<Traslado> traslados = conRespaldo(model, DONACIONES,
                () -> servicio.entregasEnCamino(entidadId(model)), () -> datos.trasladosEntidad);
        model.addAttribute("traslados", traslados);
        model.addAttribute("trasladosMapa", DonantePanelController.paraMapa(traslados, true));
        return "entidad/entregas-en-camino";
    }

    // ---------- Auxiliares ----------

    private List<DonacionEntidad> asignadas(Model model) {
        return conRespaldo(model, DONACIONES, () -> servicio.asignadas(entidadId(model)), () -> datos.donacionesEntidad);
    }

    /** UUID de la entidad del panel (la del representante logueado o la de demostración). */
    private UUID entidadId(Model model) {
        Usuario u = usuarioActual.entidad().orElseThrow(() -> new IllegalStateException("No hay una entidad para mostrar"));
        model.addAttribute("usuarioPanel", u);
        if (u.referenciaId() == null) throw new IllegalStateException("El usuario no está vinculado a una entidad");
        return u.referenciaId();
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
