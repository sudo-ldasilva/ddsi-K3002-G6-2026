package com.ddsi.frontend.controller;

import com.ddsi.frontend.panel.DatosPanel;
import com.ddsi.frontend.panel.Modelos.EntregaRuta;
import com.ddsi.frontend.panel.Modelos.RutaChofer;
import com.ddsi.frontend.service.ChoferService;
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

/**
 * Panel del chofer: "Mis rutas" (ruta asignada a su camión, entregas en orden y rutas realizadas) y "Mi perfil".
 * Cómo ingresa el chofer se define más adelante (rol CHOFER).
 */
@Controller
public class ChoferPanelController {

    private static final Logger log = LoggerFactory.getLogger(ChoferPanelController.class);
    private static final String MIS_RUTAS = "redirect:/chofer/mis-rutas";

    private final DatosPanel datos;
    private final ChoferService servicio;

    public ChoferPanelController(DatosPanel datos, ChoferService servicio) {
        this.datos = datos;
        this.servicio = servicio;
    }

    @GetMapping({"/chofer", "/chofer/"})
    public String inicio() {
        return MIS_RUTAS;
    }

    @GetMapping("/chofer/mis-rutas")
    public String misRutas(Model model) {
        model.addAttribute("chofer", datos.chofer);
        model.addAttribute("ruta", servicio.rutaActual());
        model.addAttribute("realizadas", datos.rutasRealizadas);
        return "chofer/mis-rutas";
    }

    /** "Inicié mi recorrido": notifica a logística (POST /rutas/{uuid}/iniciar). */
    @PostMapping("/chofer/rutas/{id}/iniciar")
    public String iniciar(@PathVariable String id, RedirectAttributes redirect) {
        RutaChofer ruta = servicio.rutaActual();
        if (ruta == null || !ruta.id.equals(id)) return error(redirect, "La ruta ya no está asignada a tu camión.");
        if (ruta.iniciada) return error(redirect, "El recorrido ya estaba iniciado.");
        try {
            servicio.iniciar(ruta);
            redirect.addFlashAttribute("mensaje", "Recorrido iniciado. Logística ya fue notificada.");
        } catch (RestClientException | IllegalArgumentException e) {
            log.warn("No se pudo iniciar la ruta {}: {}", id, e.getMessage());
            return error(redirect, "No pudimos avisar a logística que iniciaste el recorrido. Intentá de nuevo.");
        }
        return MIS_RUTAS;
    }

    /**
     * Actualiza el estado de una entrega. Solo se puede actualizar la próxima entrega pendiente (en orden),
     * con el recorrido iniciado y una foto de recepción.
     */
    @PostMapping("/chofer/entregas/{id}")
    public String actualizarEntrega(@PathVariable String id, @RequestParam String estado,
                                    @RequestParam(name = "foto", required = false) MultipartFile foto,
                                    @RequestParam(required = false) String motivo, RedirectAttributes redirect) {
        RutaChofer ruta = servicio.rutaActual();
        if (ruta == null) return error(redirect, "No tenés ninguna ruta asignada.");
        if (!ruta.iniciada) return error(redirect, "Primero marcá “Inicié mi recorrido”.");
        EntregaRuta siguiente = ruta.getSiguiente();
        if (siguiente == null || !siguiente.id.equals(id)) {
            return error(redirect, "Actualizá las entregas en orden: primero la de " + (siguiente == null ? "la ruta" : siguiente.direccion) + ".");
        }
        boolean entregada = "ENTREGADA".equals(estado);
        if (!entregada && !"FALLIDA".equals(estado)) return error(redirect, "Elegí si la entrega fue entregada o fallida.");
        if (foto == null || foto.isEmpty()) return error(redirect, "Cargá la foto de recepción para actualizar la entrega.");
        if (!entregada && (motivo == null || motivo.isBlank())) return error(redirect, "Contá por qué no se pudo entregar.");
        try {
            servicio.registrarResultado(ruta, siguiente, entregada, foto, motivo);
        } catch (RestClientException | IOException | IllegalArgumentException e) {
            log.warn("No se pudo actualizar la entrega {}: {}", id, e.getMessage());
            return error(redirect, "No pudimos actualizar la entrega. Intentá de nuevo.");
        }
        redirect.addFlashAttribute("mensaje", ruta.isCompletada()
                ? "Ruta completada. Tu camión vuelve a estar disponible."
                : "Entrega " + (entregada ? "entregada" : "marcada como fallida") + ". Seguí con la próxima.");
        return MIS_RUTAS;
    }

    @GetMapping("/chofer/perfil")
    public String perfil(Model model) {
        model.addAttribute("chofer", datos.chofer);
        model.addAttribute("camion", datos.camionesDeEjemplo.stream()
                .filter(c -> c.patente.equalsIgnoreCase(datos.chofer.patente())).findFirst().orElse(null));
        model.addAttribute("disponible", !servicio.camionOcupado(datos.chofer.patente()));
        return "chofer/perfil";
    }

    private static String error(RedirectAttributes redirect, String mensaje) {
        redirect.addFlashAttribute("mensaje", mensaje);
        redirect.addFlashAttribute("mensajeError", true);
        return MIS_RUTAS;
    }
}
