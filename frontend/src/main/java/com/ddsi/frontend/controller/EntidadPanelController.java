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
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.*;
import java.util.function.Supplier;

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
        List<Opcion> bienes = cat == null ? List.of() : cat.opcionesBienes();
        model.addAttribute("necesidades", necesidades);
        model.addAttribute("bienes", bienes);
        model.addAttribute("resumen", resumen);
        model.addAttribute("categorias", categorias);
        model.addAttribute("periodos", EntidadPanelService.PERIODOS);
        return "entidad/mis-necesidades";
    }

    /**
     * Registra la necesidad en el servicio de donaciones (la subcategoría llega como id).
     * tipo EXTRAORDINARIA: se publica una sola vez (POST .../necesidadesExtraordinarias).
     * tipo RECURRENTE: se vuelve a publicar en cada período (POST .../necesidadesRecurrentes).
     * Si el servicio no responde, en modo demostración se agrega a los datos de ejemplo.
     */
    @PostMapping("/entidad/mis-necesidades")
    public String registrarNecesidad(@RequestParam String bien, @RequestParam(required = false) String categoria,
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
        String exito = recurrente
                ? "Necesidad recurrente registrada: se va a publicar de nuevo " + NecesidadEntidad.textoPeriodo(periodo) + "."
                : "Necesidad registrada correctamente.";
        if (esId(subcategoria)) {
            try {
                // El bien se elige de un desplegable del catálogo: llega su id y se valida que exista y pertenezca a la
                // subcategoría elegida (no se acepta texto libre). El nombre del bien sale del catálogo.
                String nombreBien = nombreDeBienDelCatalogo(bien, Long.valueOf(subcategoria));
                if (nombreBien == null) {
                    redirect.addFlashAttribute("mensaje", "Elegí un bien de la lista que corresponda a la subcategoría.");
                    redirect.addFlashAttribute("mensajeError", true);
                    return "redirect:/entidad/mis-necesidades";
                }
                if (recurrente) {
                    servicio.registrarNecesidadRecurrente(entidadId(model), Long.valueOf(subcategoria), cantidad, nombreBien, descripcion, periodo);
                } else {
                    servicio.registrarNecesidadExtraordinaria(entidadId(model), Long.valueOf(subcategoria), cantidad, nombreBien, descripcion, situacion);
                }
                redirect.addFlashAttribute("mensaje", exito);
            } catch (RestClientException | IllegalStateException | IllegalArgumentException e) {
                log.warn("No se pudo registrar la necesidad: {}", e.getMessage());
                redirect.addFlashAttribute("mensaje", "No pudimos registrar la necesidad. Intentá de nuevo.");
                redirect.addFlashAttribute("mensajeError", true);
            }
        } else {
            redirect.addFlashAttribute("mensaje", "Elegí la categoría y la subcategoría del bien.");
            redirect.addFlashAttribute("mensajeError", true);
        }
        return "redirect:/entidad/mis-necesidades";
    }

    /**
     * La entidad da por terminada una necesidad activa (no hay fecha límite: se desactiva a mano).
     * Elimina la campaña en el servicio de donaciones (y, si es recurrente, deja de repetirla).
     */
    @PostMapping("/entidad/mis-necesidades/{id}/desactivar")
    public String desactivarNecesidad(@PathVariable String id, @RequestParam(required = false) String campania,
                                      @RequestParam(required = false) String campaniaRecurrente,
                                      RedirectAttributes redirect) {
        if (campania != null && !campania.isBlank()) {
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
        } else {
            redirect.addFlashAttribute("mensaje", "No pudimos identificar la necesidad. Actualizá la página e intentá de nuevo.");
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
        model.addAttribute("confirmada", false);
        model.addAttribute("rechazada", false);
        model.addAttribute("historial", Historial.de(donacion == null ? EstadoDonacionVista.ENTREGADA : donacion.estado));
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
        DonacionEntidad donacion = asignadas(model).stream().filter(d -> d.id.equals(id)).findFirst().orElse(null);
        if (donacion == null) {
            return confirmarRecepcion(null, model);
        }
        try {
            servicio.confirmarRecepcion(donacion, fotos);
        } catch (IllegalArgumentException e) {
            model.addAttribute("mensaje", e.getMessage());
            model.addAttribute("mensajeError", true);
            return confirmarRecepcion(id, model);
        } catch (HttpClientErrorException.Conflict e) {
            log.warn("Logística rechazó la confirmación de la recepción: {}", e.getMessage());
            model.addAttribute("mensaje", "Esta entrega ya no se puede confirmar: la recepción se confirma el mismo día en que llega el camión.");
            model.addAttribute("mensajeError", true);
            return confirmarRecepcion(id, model);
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

    @PostMapping("/entidad/rechazar-recepcion")
    public String procesarNoRecepcion(@RequestParam String id,
                                      @RequestParam(required = false) String motivo,
                                      Model model) {
        DonacionEntidad donacion = asignadas(model).stream().filter(d -> d.id.equals(id)).findFirst().orElse(null);
        if (donacion == null) {
            return confirmarRecepcion(null, model);
        }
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

    private List<DonacionEntidad> asignadas(Model model) {
        return cargar(model, () -> servicio.asignadas(entidadId(model)), List.of());
    }

    /**
     * Pide los datos reales; si la entidad no se puede identificar o el servicio de donaciones no responde,
     * deja el motivo en "avisoPanel" (lo muestra el shell del panel) y devuelve el valor vacío. No hay datos de ejemplo.
     */
    /** Descripción del bien del catálogo con ese id, solo si pertenece a la subcategoría; si no, null. */
    private String nombreDeBienDelCatalogo(String bienId, Long subcategoria) {
        if (!esId(bienId)) return null;
        long id = Long.parseLong(bienId);
        return catalogo.bienes().stream()
                .filter(b -> b.id() != null && b.id() == id && subcategoria.equals(b.subcategoria()))
                .map(b -> b.descripcion())
                .findFirst().orElse(null);
    }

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
