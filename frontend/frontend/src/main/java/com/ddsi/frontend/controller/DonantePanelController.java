package com.ddsi.frontend.controller;

import com.ddsi.frontend.panel.Modelos.DonacionDonante;
import com.ddsi.frontend.panel.Modelos.EntidadDirectorio;
import com.ddsi.frontend.panel.Modelos.Mision;
import com.ddsi.frontend.panel.Modelos.PerfilDonante;
import com.ddsi.frontend.panel.Modelos.Traslado;
import com.ddsi.frontend.service.DepositosService;
import com.ddsi.frontend.service.DonantePanelService;
import com.ddsi.frontend.service.DonantePanelService.Incentivos;
import com.ddsi.frontend.service.UsuarioActual;
import com.ddsi.frontend.service.UsuarioActual.Usuario;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.ddsi.frontend.controller.Respaldo.conAviso;

/**
 * Panel de la persona donante.
 * - Mis donaciones y Seguimiento: servicio de donaciones (+ recorridos de logística).
 * - Incentivos: servicio de incentivos.
 * - Entidades beneficiarias: servicio de donaciones.
 * - Mi perfil: servicio de donaciones (+ insignias del servicio de incentivos).
 * Todo son datos reales: si un servicio no responde se avisa y la pantalla queda vacía (sin datos de ejemplo).
 */
@Controller
public class DonantePanelController {

    private static final String DONACIONES = "el servicio de donaciones";

    private final DepositosService depositosService;
    private final DonantePanelService servicio;
    private final UsuarioActual usuarioActual;

    public DonantePanelController(DepositosService depositosService,
                                  DonantePanelService servicio, UsuarioActual usuarioActual) {
        this.depositosService = depositosService;
        this.servicio = servicio;
        this.usuarioActual = usuarioActual;
    }

    /** La página principal del donante es "Mis donaciones". */
    @GetMapping({"/donante", "/donante/"})
    public String inicio() {
        return "redirect:/donante/mis-donaciones";
    }

    /** "Dónde donar": mapa y listado de depósitos (las donaciones se entregan en persona). */
    @GetMapping("/donante/depositos")
    public String depositos(Model model) {
        usuario(model);
        depositosService.cargarRealesEn(model);
        return "donante/depositos";
    }

    @GetMapping("/donante/mis-donaciones")
    public String misDonaciones(Model model) {
        List<DonacionDonante> donaciones = conAviso(model, DONACIONES,
                () -> servicio.misDonaciones(donanteId(model)), List::of);
        Map<String, Set<String>> categorias = new LinkedHashMap<>();
        for (DonacionDonante d : donaciones) {
            categorias.computeIfAbsent(d.categoria, c -> new LinkedHashSet<>()).add(d.subcategoria);
        }
        model.addAttribute("donaciones", donaciones);
        model.addAttribute("categorias", categorias);
        return "donante/mis-donaciones";
    }

    @GetMapping("/donante/seguimiento")
    public String seguimiento(Model model) {
        List<Traslado> traslados = conAviso(model, DONACIONES,
                () -> servicio.seguimiento(donanteId(model)), List::of);
        model.addAttribute("traslados", traslados);
        model.addAttribute("trasladosMapa", paraMapa(traslados, false));
        return "donante/seguimiento";
    }

    @GetMapping("/donante/incentivos")
    public String incentivos(Model model) {
        Incentivos inc = conAviso(model, "el servicio de incentivos",
                () -> servicio.incentivos(donanteId(model)), this::incentivosVacios);
        model.addAttribute("misiones", inc.misiones());
        model.addAttribute("categoriasIncentivos", inc.categorias());
        model.addAttribute("categoriaActual", inc.categoriaActual());
        model.addAttribute("misionActual", inc.misionActual());
        model.addAttribute("completadasEnCategoria", inc.completadasEnCategoria());
        model.addAttribute("insigniasObtenidas", inc.insigniasObtenidas());
        model.addAttribute("mostrarInsignias", inc.mostrarInsignias());
        model.addAttribute("misionesEnCategoria", Math.max(1, inc.misiones().stream().filter(m -> m.categoria.equals(inc.categoriaActual())).count()));
        return "donante/incentivos";
    }

    /** PATCH /donantes/{uuid}/mostrarInsignias del servicio de incentivos. */
    @PostMapping("/donante/incentivos/mostrar-insignias")
    public String mostrarInsignias(@RequestParam(defaultValue = "false") boolean mostrar, Model model,
                                   RedirectAttributes redirect) {
        try {
            servicio.mostrarInsignias(donanteId(model), mostrar);
            redirect.addFlashAttribute("mensaje", mostrar ? "Tus insignias se muestran en tu perfil." : "Tus insignias quedaron ocultas.");
        } catch (RestClientException | IllegalStateException e) {
            redirect.addFlashAttribute("mensaje", "No pudimos guardar tu preferencia. Probá de nuevo en unos minutos.");
            redirect.addFlashAttribute("mensajeError", true);
        }
        return "redirect:/donante/incentivos";
    }

    /** "Mi perfil": datos del donante (servicio de donaciones) e insignias obtenidas, si eligió mostrarlas. */
    @GetMapping("/donante/perfil")
    public String perfil(Model model) {
        PerfilDonante perfil = conAviso(model, DONACIONES, () -> servicio.perfil(donanteId(model)), () -> null);
        Incentivos inc = conAviso(model, "el servicio de incentivos",
                () -> servicio.incentivos(donanteId(model)), this::incentivosVacios);
        model.addAttribute("perfil", perfil);
        model.addAttribute("categoriaActual", inc.categoriaActual());
        model.addAttribute("mostrarInsignias", inc.mostrarInsignias());
        model.addAttribute("insignias", inc.misiones().stream().filter(Mision::isCompletada).toList());
        return "donante/perfil";
    }

    @GetMapping("/donante/entidades-beneficiarias")
    public String entidades(Model model) {
        usuario(model);
        List<EntidadDirectorio> entidades = conAviso(model, DONACIONES, servicio::entidades, List::of);
        model.addAttribute("entidades", entidades);
        return "donante/entidades-beneficiarias";
    }

    // ---------- Auxiliares ----------

    /** UUID del donante logueado. También deja su nombre para la barra superior. */
    private UUID donanteId(Model model) {
        Usuario u = usuarioActual.donante().orElseThrow(() -> new IllegalStateException("No hay un donante para mostrar"));
        model.addAttribute("usuarioPanel", u);
        if (u.referenciaId() == null) throw new IllegalStateException("El usuario no está vinculado a un donante");
        return u.referenciaId();
    }

    private void usuario(Model model) {
        usuarioActual.donante().ifPresent(u -> model.addAttribute("usuarioPanel", u));
    }

    /** Vista vacía cuando incentivos no responde (no se inventan misiones ni insignias). */
    private Incentivos incentivosVacios() {
        return new Incentivos(List.of(), List.of("Sin categoría"), "Sin categoría", null, 0, 0, false);
    }

    /** Datos mínimos de cada traslado para el mapa (Thymeleaf los serializa a JavaScript). */
    static List<Map<String, Object>> paraMapa(List<Traslado> traslados, boolean detalleConActualizacion) {
        return traslados.stream().filter(t -> t.latitud != null && t.longitud != null).map(t -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", t.id);
            m.put("latitud", t.latitud);
            m.put("longitud", t.longitud);
            m.put("camion", t.camion);
            m.put("detalle", detalleConActualizacion && t.minutosDesdeActualizacion != null
                    ? "Última actualización hace " + t.minutosDesdeActualizacion + " min"
                    : t.bien);
            return m;
        }).toList();
    }
}
