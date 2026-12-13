package com.ddsi.frontend.controller;

import com.ddsi.frontend.panel.Modelos.ParadaRuta;
import com.ddsi.frontend.panel.Modelos.RutaChofer;
import com.ddsi.frontend.service.ChoferService;
import com.ddsi.frontend.service.UsuarioActual;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class ChoferPanelController {

    private static final Logger log = LoggerFactory.getLogger(ChoferPanelController.class);
    private static final String MIS_RUTAS = "redirect:/chofer/mis-rutas";

    private final ChoferService servicio;
    private final UsuarioActual usuarioActual;

    public ChoferPanelController(ChoferService servicio, UsuarioActual usuarioActual) {
        this.servicio = servicio;
        this.usuarioActual = usuarioActual;
    }

    @GetMapping({"/chofer", "/chofer/"})
    public String inicio() {
        return MIS_RUTAS;
    }

    @GetMapping("/chofer/mis-rutas")
    public String misRutas(Model model) {
        UsuarioActual.Usuario chofer = usuario(model);
        String patente = patente(chofer);
        RutaChofer ruta = null;
        List<RutaChofer> realizadas = List.of();
        try {
            ruta = servicio.rutaActual(patente);
            realizadas = servicio.rutasRealizadas(patente);
        } catch (RestClientException e) {
            log.warn("No se pudo consultar la ruta del chofer: {}", e.getMessage());
            model.addAttribute("avisoDemostracion", "No pudimos cargar tus rutas en este momento.");
        }
        model.addAttribute("ruta", ruta);
        model.addAttribute("realizadas", realizadas);
        model.addAttribute("patente", patente);
        return "chofer/mis-rutas";
    }

    @PostMapping("/chofer/rutas/{id}/iniciar")
    public String iniciar(@PathVariable String id, RedirectAttributes redirect) {
        RutaChofer ruta = rutaActual();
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

    @PostMapping("/chofer/rutas/{id}/paradas/{parada}/visitada")
    public String registrarLlegada(@PathVariable String id, @PathVariable String parada,
                                   @RequestParam(defaultValue = "true") boolean paso, RedirectAttributes redirect) {
        RutaChofer ruta = rutaActual();
        if (ruta == null || !ruta.id.equals(id)) return error(redirect, "La ruta ya no está asignada a tu camión.");
        if (!ruta.iniciada) return error(redirect, "Primero marcá “Inicié mi recorrido”.");
        ParadaRuta siguiente = ruta.getSiguiente();
        if (siguiente == null) return error(redirect, "Ya volviste al depósito: no quedan paradas por registrar.");
        if (!siguiente.id.equals(parada)) return error(redirect, "Registrá las paradas en orden: la próxima es " + siguiente.nombre + ".");
        if (!paso) {
            if (siguiente.deposito) return error(redirect, "El regreso al depósito no se puede saltear.");
            try {
                servicio.registrarNoVisita(ruta, siguiente);
            } catch (RestClientException | IllegalArgumentException e) {
                log.warn("No se pudo informar que no se pasó por la parada {} de la ruta {}: {}", parada, id, e.getMessage());
                return error(redirect, "No pudimos registrar el aviso. Intentá de nuevo.");
            }
            redirect.addFlashAttribute("mensaje", "Registramos que no pasaste por " + siguiente.nombre
                    + ". La entrega quedó como fallida.");
            return MIS_RUTAS;
        }
        try {
            servicio.registrarLlegada(ruta, siguiente);
        } catch (RestClientException | IllegalArgumentException e) {
            log.warn("No se pudo registrar la llegada a la parada {} de la ruta {}: {}", parada, id, e.getMessage());
            return error(redirect, "No pudimos registrar tu llegada a la parada. Intentá de nuevo.");
        }
        redirect.addFlashAttribute("mensaje", siguiente.deposito
                ? "Llegaste al depósito. Contanos si el camión queda disponible para nuevas entregas."
                : "Llegada a " + siguiente.nombre + " registrada. Seguí con la próxima parada.");
        return MIS_RUTAS;
    }

    @PostMapping("/chofer/rutas/{id}/disponibilidad")
    public String informarDisponibilidad(@PathVariable String id, @RequestParam(required = false) String disponible,
                                         RedirectAttributes redirect) {
        RutaChofer ruta = rutaActual();
        if (ruta == null || !ruta.id.equals(id)) return error(redirect, "La ruta ya no está asignada a tu camión.");
        if (!ruta.isFinalizada()) return error(redirect, "Primero registrá tu llegada al depósito.");
        if (!"SI".equals(disponible) && !"NO".equals(disponible)) return error(redirect, "Elegí si el camión queda disponible o no.");
        boolean queda = "SI".equals(disponible);
        try {
            servicio.informarDisponibilidad(ruta, queda);
        } catch (RestClientException | IllegalArgumentException e) {
            log.warn("No se pudo informar la disponibilidad del camión de la ruta {}: {}", id, e.getMessage());
            return error(redirect, "No pudimos avisar a logística la disponibilidad del camión. Intentá de nuevo.");
        }
        redirect.addFlashAttribute("mensaje", queda
                ? "Ruta completada. El camión quedó disponible para nuevas entregas."
                : "Ruta completada. El camión quedó como no disponible.");
        return MIS_RUTAS;
    }

    @GetMapping("/chofer/perfil")
    public String perfil(Model model) {
        UsuarioActual.Usuario chofer = usuario(model);
        String patente = patente(chofer);
        RutaChofer ruta = null;
        Boolean disponible = null;
        try {
            ruta = servicio.rutaActual(patente);
            // Lo que figura en logística (lo informa el chofer al volver al depósito)
            disponible = servicio.camionDisponible(patente);
        } catch (RestClientException e) {
            log.warn("No se pudo consultar la ruta del chofer: {}", e.getMessage());
        }
        model.addAttribute("patente", patente);
        model.addAttribute("disponible", disponible != null ? disponible : ruta == null);
        model.addAttribute("camion", null);
        return "chofer/perfil";
    }

    private RutaChofer rutaActual() {
        try {
            return servicio.rutaActual(patente(usuarioActual.logueado().orElse(null)));
        } catch (RestClientException e) {
            return null;
        }
    }

    private UsuarioActual.Usuario usuario(Model model) {
        UsuarioActual.Usuario u = usuarioActual.logueado().orElse(null);
        if (u != null) model.addAttribute("usuarioPanel", u);
        return u;
    }

    private static String patente(UsuarioActual.Usuario u) {
        if (u == null || u.referencia() == null) return "";
        return u.referencia().trim();
    }

    private static String error(RedirectAttributes redirect, String mensaje) {
        redirect.addFlashAttribute("mensaje", mensaje);
        redirect.addFlashAttribute("mensajeError", true);
        return MIS_RUTAS;
    }
}