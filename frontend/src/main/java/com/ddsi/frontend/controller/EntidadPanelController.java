package com.ddsi.frontend.controller;

import com.ddsi.frontend.model.EstadoDonacionVista;
import com.ddsi.frontend.panel.DatosPanel;
import com.ddsi.frontend.panel.Historial;
import com.ddsi.frontend.panel.Modelos.DonacionEntidad;
import com.ddsi.frontend.panel.Modelos.NecesidadEntidad;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Panel de la entidad beneficiaria. Por ahora usa los datos de ejemplo de {@link DatosPanel}.
 * TODO: registrar necesidades con POST /entidadesBeneficiarias/{uuid}/necesidadesExtraordinarias y
 * confirmar recepciones con PUT /donaciones/independientes/{uuid}/comprobante cuando la entidad
 * logueada tenga un UUID real (requiere el servicio de autenticación).
 */
@Controller
public class EntidadPanelController {

    private final DatosPanel datos;

    public EntidadPanelController(DatosPanel datos) {
        this.datos = datos;
    }

    @GetMapping("/entidad/mis-necesidades")
    public String misNecesidades(Model model) {
        Map<String, Long> resumen = new LinkedHashMap<>();
        resumen.put("Abiertas", contar("Abierta"));
        resumen.put("Parciales", contar("Parcialmente cubierta"));
        resumen.put("Cubiertas", contar("Cubierta"));
        resumen.put("Vencidas", contar("Vencida"));
        model.addAttribute("necesidades", datos.necesidades);
        model.addAttribute("resumen", resumen);
        model.addAttribute("categorias", DatosPanel.CATEGORIAS);
        return "entidad/mis-necesidades";
    }

    @PostMapping("/entidad/mis-necesidades")
    public String registrarNecesidad(@RequestParam String bien, @RequestParam String categoria,
                                     @RequestParam String subcategoria, @RequestParam String descripcion,
                                     @RequestParam int cantidad, @RequestParam String unidad,
                                     @RequestParam(required = false) LocalDate fechaLimite,
                                     RedirectAttributes redirect) {
        datos.necesidades.addFirst(new NecesidadEntidad(datos.siguienteId("NEC"), bien, categoria, subcategoria,
                cantidad + " " + unidad, "Abierta", DatosPanel.formatear(fechaLimite), descripcion));
        redirect.addFlashAttribute("mensaje", "Necesidad registrada correctamente.");
        return "redirect:/entidad/mis-necesidades";
    }

    @GetMapping("/entidad/donaciones-asignadas")
    public String donacionesAsignadas(Model model) {
        model.addAttribute("donaciones", datos.donacionesEntidad);
        model.addAttribute("enTraslado", datos.donacionesEntidad.stream().filter(d -> d.estado == EstadoDonacionVista.EN_TRASLADO).count());
        model.addAttribute("pendientes", datos.donacionesEntidad.stream().filter(DonacionEntidad::isPendienteDeConfirmar).count());
        return "entidad/donaciones-asignadas";
    }

    @GetMapping("/entidad/confirmar-recepcion")
    public String confirmarRecepcion(@RequestParam(required = false) String id, Model model) {
        DonacionEntidad donacion = datos.donacionesEntidad.stream()
                .filter(d -> d.isPendienteDeConfirmar() && (id == null || d.id.equals(id)))
                .findFirst()
                .orElseGet(() -> datos.donacionesEntidad.stream().filter(DonacionEntidad::isPendienteDeConfirmar).findFirst().orElse(null));
        model.addAttribute("donacion", donacion);
        model.addAttribute("confirmada", false);
        model.addAttribute("historial", Historial.de(EstadoDonacionVista.ENTREGADA));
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
        DonacionEntidad donacion = datos.donacionesEntidad.stream().filter(d -> d.id.equals(id)).findFirst().orElse(null);
        if (donacion == null) {
            return confirmarRecepcion(null, model);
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
        model.addAttribute("traslados", datos.trasladosEntidad);
        model.addAttribute("trasladosMapa", DonantePanelController.paraMapa(datos.trasladosEntidad, true));
        return "entidad/entregas-en-camino";
    }

    /** "Confirmar recepción" se alcanza desde "Asignaciones realizadas": Inicio > Asignaciones realizadas > Confirmar recepción. */
    private static void migaAsignaciones(Model model) {
        model.addAttribute("migaPadreTitulo", "Asignaciones realizadas");
        model.addAttribute("migaPadreHref", "/entidad/donaciones-asignadas");
    }

    private long contar(String estado) {
        return datos.necesidades.stream().filter(n -> n.estado.equals(estado)).count();
    }
}
