package com.ddsi.frontend.controller;

import com.ddsi.frontend.panel.DatosPanel;
import com.ddsi.frontend.panel.Modelos.DonacionDonante;
import com.ddsi.frontend.panel.Modelos.EntidadDirectorio;
import com.ddsi.frontend.panel.Modelos.Mision;
import com.ddsi.frontend.panel.Modelos.Notificacion;
import com.ddsi.frontend.panel.Modelos.Traslado;
import com.ddsi.frontend.service.DepositosService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Panel de la persona donante. Por ahora usa los datos de ejemplo de {@link DatosPanel}. */
@Controller
public class DonantePanelController {

    private final DatosPanel datos;
    private final DepositosService depositosService;

    public DonantePanelController(DatosPanel datos, DepositosService depositosService) {
        this.datos = datos;
        this.depositosService = depositosService;
    }

    /** La página principal del donante es "Mis donaciones". */
    @GetMapping({"/donante", "/donante/"})
    public String inicio() {
        return "redirect:/donante/mis-donaciones";
    }

    /** "Dónde donar": mapa y listado de depósitos (las donaciones se entregan en persona). */
    @GetMapping("/donante/depositos")
    public String depositos(Model model) {
        depositosService.cargarEn(model);
        return "donante/depositos";
    }

    @GetMapping("/donante/mis-donaciones")
    public String misDonaciones(Model model) {
        Map<String, Set<String>> categorias = new LinkedHashMap<>();
        for (DonacionDonante d : datos.donacionesDonante) {
            categorias.computeIfAbsent(d.categoria, c -> new LinkedHashSet<>()).add(d.subcategoria);
        }
        model.addAttribute("donaciones", datos.donacionesDonante);
        model.addAttribute("categorias", categorias);
        return "donante/mis-donaciones";
    }

    @GetMapping("/donante/seguimiento")
    public String seguimiento(Model model) {
        model.addAttribute("traslados", datos.trasladosDonante);
        model.addAttribute("trasladosMapa", paraMapa(datos.trasladosDonante, false));
        return "donante/seguimiento";
    }

    @GetMapping("/donante/incentivos")
    public String incentivos(Model model) {
        List<Mision> misiones = datos.misiones;
        model.addAttribute("misiones", misiones);
        model.addAttribute("categoriasIncentivos", DatosPanel.CATEGORIAS_INCENTIVOS);
        model.addAttribute("categoriaActual", DatosPanel.CATEGORIA_ACTUAL);
        model.addAttribute("misionActual", misiones.stream().filter(m -> "En curso".equals(m.estado)).findFirst().orElse(null));
        model.addAttribute("completadasEnCategoria", misiones.stream()
                .filter(m -> m.categoria.equals(DatosPanel.CATEGORIA_ACTUAL) && m.isCompletada()).count());
        model.addAttribute("insigniasObtenidas", misiones.stream().filter(Mision::isCompletada).count());
        return "donante/incentivos";
    }

    @GetMapping("/donante/entidades-beneficiarias")
    public String entidades(Model model) {
        List<EntidadDirectorio> entidades = datos.entidades;
        model.addAttribute("entidades", entidades);
        model.addAttribute("tipos", entidades.stream().map(e -> e.tipo).distinct().toList());
        model.addAttribute("zonas", entidades.stream().map(e -> e.zona).distinct().toList());
        return "donante/entidades-beneficiarias";
    }

    @GetMapping("/donante/notificaciones")
    public String notificaciones(Model model) {
        model.addAttribute("notificaciones", datos.notificacionesDonante);
        return "donante/notificaciones";
    }

    /** Guarda el estado leído/no leído de las notificaciones (lo llama panel.js). */
    @PostMapping("/panel/notificaciones")
    public ResponseEntity<Void> marcarNotificacion(@RequestParam String rol,
                                                   @RequestParam(required = false) Integer id,
                                                   @RequestParam boolean leida) {
        List<Notificacion> lista = "ENTIDAD".equals(rol) ? datos.notificacionesEntidad : datos.notificacionesDonante;
        lista.stream().filter(n -> id == null || n.id == id).forEach(n -> n.leida = leida);
        return ResponseEntity.noContent().build();
    }

    /** Datos mínimos de cada traslado para el mapa (Thymeleaf los serializa a JavaScript). */
    static List<Map<String, Object>> paraMapa(List<Traslado> traslados, boolean detalleConActualizacion) {
        return traslados.stream().map(t -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", t.id);
            m.put("latitud", t.latitud);
            m.put("longitud", t.longitud);
            m.put("camion", t.camion);
            m.put("detalle", detalleConActualizacion
                    ? "Última actualización hace " + t.minutosDesdeActualizacion + " min"
                    : t.bien);
            return m;
        }).toList();
    }
}
