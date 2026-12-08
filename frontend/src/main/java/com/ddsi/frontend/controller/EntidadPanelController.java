package com.ddsi.frontend.controller;

import com.ddsi.frontend.model.EstadoDonacionVista;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.*;

/**
 * Panel de la entidad beneficiaria.
 */
@Controller
public class EntidadPanelController {

    private static final Logger log = LoggerFactory.getLogger(EntidadPanelController.class);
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
        List<NecesidadEntidad> necesidades = List.of();
        Map<String, List<Opcion>> categorias = Map.of();
        try {
            necesidades = servicio.necesidades(entidadId(model));
        } catch (RestClientException | IllegalStateException e) {
            log.warn("No se pudieron cargar las necesidades: {}", e.getMessage());
            model.addAttribute("avisoDemostracion", "No pudimos cargar tus necesidades en este momento.");
        }
        try {
            categorias = catalogo.cargar().opcionesSubcategorias();
        } catch (RestClientException e) {
            log.warn("No se pudo cargar el catálogo: {}", e.getMessage());
        }
        Map<String, Long> resumen = new LinkedHashMap<>();
        resumen.put("Abiertas", contar(necesidades, "Abierta"));
        resumen.put("Parciales", contar(necesidades, "Parcialmente cubierta"));
        resumen.put("Cubiertas", contar(necesidades, "Cubierta"));
        model.addAttribute("necesidades", necesidades);
        model.addAttribute("resumen", resumen);
        model.addAttribute("categorias", categorias);
        model.addAttribute("periodos", EntidadPanelService.PERIODOS);
        return "entidad/mis-necesidades";
    }

    @PostMapping("/entidad/mis-necesidades")
    public String registrarNecesidad(@RequestParam String bien, @RequestParam String categoria,
                                     @RequestParam String subcategoria, @RequestParam String descripcion,
                                     @RequestParam int cantidad, @RequestParam String unidad,
                                     @RequestParam(defaultValue = "EXTRAORDINARIA") String tipo,
                                     @RequestParam(required = false) String periodo,
                                     @RequestParam(required = false) String situacion,
                                     Model model, RedirectAttributes redirect) {
        if (unidad == null || !UNIDADES.contains(unidad) || cantidad < 1) {
            redirect.addFlashAttribute("mensaje", "La cantidad debe ser mayor a cero y la unidad, kg. o l.");
            redirect.addFlashAttribute("mensajeError", true);
            return "redirect:/entidad/mis-necesidades";
        }
        boolean recurrente = "RECURRENTE".equals(tipo);
        if (recurrente && !EntidadPanelService.PERIODOS.contains(periodo)) {
            redirect.addFlashAttribute("mensaje", "Elegí cada cuánto se repite la necesidad.");
            redirect.addFlashAttribute("mensajeError", true);
            return "redirect:/entidad/mis-necesidades";
        }
        if (!esId(subcategoria)) {
            redirect.addFlashAttribute("mensaje", "No pudimos registrar la necesidad. Intentá de nuevo.");
            redirect.addFlashAttribute("mensajeError", true);
            return "redirect:/entidad/mis-necesidades";
        }
        String exito = recurrente
                ? "Necesidad recurrente registrada: se va a publicar de nuevo " + NecesidadEntidad.textoPeriodo(periodo) + "."
                : "Necesidad registrada correctamente.";
        try {
            if (recurrente) {
                servicio.registrarNecesidadRecurrente(entidadId(model), Long.valueOf(subcategoria), cantidad, bien, descripcion, periodo);
            } else {
                servicio.registrarNecesidadExtraordinaria(entidadId(model), Long.valueOf(subcategoria), cantidad, bien, descripcion, situacion);
            }
            redirect.addFlashAttribute("mensaje", exito);
        } catch (RestClientException | IllegalStateException | IllegalArgumentException e) {
            log.warn("No se pudo registrar la necesidad: {}", e.getMessage());
            redirect.addFlashAttribute("mensaje", "No pudimos registrar la necesidad. Intentá de nuevo.");
            redirect.addFlashAttribute("mensajeError", true);
        }
        return "redirect:/entidad/mis-necesidades";
    }

    @PostMapping("/entidad/mis-necesidades/{id}/desactivar")
    public String desactivarNecesidad(@PathVariable String id, @RequestParam(required = false) String campania,
                                      @RequestParam(required = false) String campaniaRecurrente,
                                      RedirectAttributes redirect) {
        if (campania == null || campania.isBlank()) {
            redirect.addFlashAttribute("mensaje", "No pudimos desactivar la necesidad. Intentá de nuevo.");
            redirect.addFlashAttribute("mensajeError", true);
            return "redirect:/entidad/mis-necesidades";
        }
        try {
            UUID recurrente = campaniaRecurrente == null || campaniaRecurrente.isBlank() ? null : UUID.fromString(campaniaRecurrente);
            servicio.desactivarNecesidad(UUID.fromString(campania), recurrente);
            redirect.addFlashAttribute("mensaje", recurrente == null ? "La necesidad quedó desactivada."
                    : "La necesidad quedó desactivada y no se va a volver a publicar.");
        } catch (RestClientException | IllegalArgumentException e) {
            log.warn("No se pudo desactivar la necesidad: {}", e.getMessage());
            redirect.addFlashAttribute("mensaje", "No pudimos desactivar la necesidad. Intentá de nuevo.");
            redirect.addFlashAttribute("mensajeError", true);
        }
        return "redirect:/entidad/mis-necesidades";
    }

    @GetMapping("/entidad/perfil")
    public String perfil(Model model) {
        Usuario u = null;
        try {
            u = usuarioActual.entidad().orElse(null);
            if (u != null) model.addAttribute("usuarioPanel", u);
        } catch (RestClientException e) {
            log.warn("No se pudo cargar la entidad: {}", e.getMessage());
        }
        String nombre = u == null || u.nombre() == null || u.nombre().isBlank() ? "Entidad beneficiaria" : u.nombre();
        String iniciales = nombre.equals("Entidad beneficiaria") ? "?" : u.getIniciales();
        model.addAttribute("perfil", new com.ddsi.frontend.panel.Modelos.PerfilEntidad(nombre, iniciales,
                "No informado", "No informado", "No informado", "No informado", "No informado", "No informado", "No informado"));
        int necesidadesActivas = 0;
        try {
            UUID id = u != null ? u.referenciaId() : null;
            if (id != null) necesidadesActivas = servicio.necesidades(id).size();
        } catch (RestClientException | IllegalStateException e) {
            log.warn("No se pudo contar necesidades: {}", e.getMessage());
        }
        model.addAttribute("necesidadesActivas", necesidadesActivas);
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
        try {
            servicio.confirmarRecepcion(donacion, fotos);
        } catch (RestClientException | IOException e) {
            log.warn("No se pudo confirmar la recepción: {}", e.getMessage());
            model.addAttribute("mensaje", "No pudimos confirmar la recepción. Intentá de nuevo.");
            model.addAttribute("mensajeError", true);
            return confirmarRecepcion(id, model);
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
        List<Traslado> traslados = List.of();
        try {
            traslados = servicio.entregasEnCamino(entidadId(model));
        } catch (RestClientException | IllegalStateException e) {
            log.warn("No se pudieron cargar las entregas en camino: {}", e.getMessage());
            model.addAttribute("avisoDemostracion", "No pudimos cargar las entregas en camino en este momento.");
        }
        model.addAttribute("traslados", traslados);
        model.addAttribute("trasladosMapa", DonantePanelController.paraMapa(traslados, true));
        return "entidad/entregas-en-camino";
    }

    private List<DonacionEntidad> asignadas(Model model) {
        try {
            return servicio.asignadas(entidadId(model));
        } catch (RestClientException | IllegalStateException e) {
            log.warn("No se pudieron cargar las asignaciones: {}", e.getMessage());
            model.addAttribute("avisoDemostracion", "No pudimos cargar las donaciones asignadas en este momento.");
            return List.of();
        }
    }

    private UUID entidadId(Model model) {
        Usuario u = usuarioActual.entidad().orElseThrow(() -> new IllegalStateException("No hay una entidad para mostrar"));
        model.addAttribute("usuarioPanel", u);
        if (u.referenciaId() == null) throw new IllegalStateException("El usuario no está vinculado a una entidad");
        return u.referenciaId();
    }

    private static boolean esId(String valor) {
        return valor != null && valor.matches("\\d+");
    }

    private static void migaAsignaciones(Model model) {
        model.addAttribute("migaPadreTitulo", "Asignaciones realizadas");
        model.addAttribute("migaPadreHref", "/entidad/donaciones-asignadas");
    }

    private static long contar(List<NecesidadEntidad> necesidades, String estado) {
        return necesidades.stream().filter(n -> n.estado.equals(estado)).count();
    }
}
