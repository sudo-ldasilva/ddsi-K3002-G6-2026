package com.ddsi.frontend.controller;

import com.ddsi.frontend.panel.Modelos.DonacionDonante;
import com.ddsi.frontend.panel.Modelos.EntidadDirectorio;
import com.ddsi.frontend.panel.Modelos.Mision;
import com.ddsi.frontend.panel.Modelos.PuntoRecorrido;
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

/**
 * Panel de la persona donante.
 * - Mis donaciones y Seguimiento: servicio de donaciones (+ recorridos de logística).
 * - Incentivos: servicio de incentivos.
 * - Entidades beneficiarias: servicio de donaciones.
 * - Perfil: servicio de donaciones.
 */
@Controller
public class DonantePanelController {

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
        depositosService.cargarEn(model);
        return "donante/depositos";
    }

    @GetMapping("/donante/mis-donaciones")
    public String misDonaciones(Model model) {
        try {
            List<DonacionDonante> donaciones = servicio.misDonaciones(donanteId(model));
            Map<String, Set<String>> categorias = new LinkedHashMap<>();
            for (DonacionDonante d : donaciones) {
                categorias.computeIfAbsent(d.categoria, c -> new LinkedHashSet<>()).add(d.subcategoria);
            }
            model.addAttribute("donaciones", donaciones);
            model.addAttribute("categorias", categorias);
        } catch (RestClientException | IllegalStateException e) {
            model.addAttribute("donaciones", List.of());
            model.addAttribute("categorias", Map.of());
            model.addAttribute("avisoDemostracion", "No pudimos cargar tus donaciones en este momento.");
        }
        return "donante/mis-donaciones";
    }

    @GetMapping("/donante/seguimiento")
    public String seguimiento(Model model) {
        try {
            List<Traslado> traslados = servicio.seguimiento(donanteId(model));
            model.addAttribute("traslados", traslados);
            model.addAttribute("trasladosMapa", paraMapa(traslados, false));
        } catch (RestClientException | IllegalStateException e) {
            model.addAttribute("traslados", List.of());
            model.addAttribute("trasladosMapa", List.of());
            model.addAttribute("avisoDemostracion", "No pudimos cargar el seguimiento en este momento.");
        }
        return "donante/seguimiento";
    }

    @GetMapping("/donante/incentivos")
    public String incentivos(Model model) {
        try {
            Incentivos inc = servicio.incentivos(donanteId(model));
            cargarIncentivos(model, inc);
        } catch (RestClientException | IllegalStateException e) {
            cargarIncentivos(model, null);
            model.addAttribute("avisoDemostracion", "No pudimos cargar tus incentivos en este momento.");
        }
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
            redirect.addFlashAttribute("mensajeError", true);
            redirect.addFlashAttribute("mensaje", "No pudimos guardar tu preferencia en este momento.");
        }
        return "redirect:/donante/incentivos";
    }

    /** "Mi perfil": datos personales e insignias obtenidas, si eligió mostrarlas. */
    @GetMapping("/donante/perfil")
    public String perfil(Model model) {
        Usuario u = usuario(model).orElse(null);
        UUID donante = null;
        try {
            donante = donanteId(model);
        } catch (IllegalStateException e) {
            model.addAttribute("avisoDemostracion", "No hay un donante vinculado para mostrar el perfil.");
        }

        if (donante != null) {
            try {
                model.addAttribute("perfil", servicio.perfil(donante, u == null ? null : u.email()));
            } catch (RestClientException | IllegalStateException e) {
                model.addAttribute("perfil", perfilBasico(u));
                model.addAttribute("avisoDemostracion", "No pudimos cargar tus datos personales en este momento.");
            }
            try {
                Incentivos inc = servicio.incentivos(donante);
                model.addAttribute("categoriaActual", inc.categoriaActual());
                model.addAttribute("mostrarInsignias", inc.mostrarInsignias());
                model.addAttribute("insignias", inc.misiones().stream().filter(Mision::isCompletada).toList());
            } catch (RestClientException | IllegalStateException e) {
                model.addAttribute("categoriaActual", "Sin categoría");
                model.addAttribute("mostrarInsignias", false);
                model.addAttribute("insignias", List.of());
            }
        } else {
            model.addAttribute("perfil", perfilBasico(u));
            model.addAttribute("categoriaActual", "Sin categoría");
            model.addAttribute("mostrarInsignias", false);
            model.addAttribute("insignias", List.of());
        }
        return "donante/perfil";
    }

    @GetMapping("/donante/entidades-beneficiarias")
    public String entidades(Model model) {
        usuario(model);
        try {
            model.addAttribute("entidades", servicio.entidades());
        } catch (RestClientException | IllegalStateException e) {
            model.addAttribute("entidades", List.of());
            model.addAttribute("avisoDemostracion", "No pudimos cargar las entidades beneficiarias en este momento.");
        }
        return "donante/entidades-beneficiarias";
    }

    // ---------- Auxiliares ----------

    /** UUID del donante logueado. También deja su nombre para la barra superior. */
    private UUID donanteId(Model model) {
        Usuario u = usuarioActual.donante().orElseThrow(() -> new IllegalStateException("No hay un donante para mostrar"));
        model.addAttribute("usuarioPanel", u);
        if (u.referenciaUuid() == null) throw new IllegalStateException("El usuario no está vinculado a un donante");
        return u.referenciaUuid();
    }

    private java.util.Optional<Usuario> usuario(Model model) {
        java.util.Optional<Usuario> u = usuarioActual.donante();
        u.ifPresent(usuario -> model.addAttribute("usuarioPanel", usuario));
        return u;
    }

    private static void cargarIncentivos(Model model, Incentivos inc) {
        List<Mision> misiones = inc == null ? List.of() : inc.misiones();
        String categoriaActual = inc == null ? "Sin categoría" : inc.categoriaActual();
        model.addAttribute("misiones", misiones);
        model.addAttribute("categoriasIncentivos", inc == null ? List.of() : inc.categorias());
        model.addAttribute("categoriaActual", categoriaActual);
        model.addAttribute("misionActual", inc == null ? null : inc.misionActual());
        model.addAttribute("completadasEnCategoria", inc == null ? 0 : inc.completadasEnCategoria());
        model.addAttribute("insigniasObtenidas", inc == null ? 0 : inc.insigniasObtenidas());
        model.addAttribute("mostrarInsignias", inc != null && inc.mostrarInsignias());
        model.addAttribute("misionesEnCategoria", Math.max(1, misiones.stream().filter(m -> m.categoria.equals(categoriaActual)).count()));
    }

    private static com.ddsi.frontend.panel.Modelos.PerfilDonante perfilBasico(Usuario u) {
        String nombre = u == null || u.nombre() == null || u.nombre().isBlank() ? "Donante" : u.nombre();
        String email = u == null ? "No informado" : (u.email() == null || u.email().isBlank() ? "No informado" : u.email());
        String iniciales = nombre.equals("Donante") ? "?" : u.getIniciales();
        return new com.ddsi.frontend.panel.Modelos.PerfilDonante(nombre, iniciales, "No informado", email, "No informado", "No informado", "—");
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
            // Recorrido hasta el destino de esta donación y posición actual del camión (si logística los informó)
            m.put("recorrido", t.recorrido.stream().filter(PuntoRecorrido::tieneCoordenadas)
                    .map(DonantePanelController::puntoParaMapa).toList());
            m.put("camionEn", t.posicionCamion != null && t.posicionCamion.tieneCoordenadas()
                    ? puntoParaMapa(t.posicionCamion) : null);
            return m;
        }).toList();
    }

    private static Map<String, Object> puntoParaMapa(PuntoRecorrido p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("orden", p.orden());
        m.put("nombre", p.nombre());
        m.put("direccion", p.direccion());
        m.put("latitud", p.latitud());
        m.put("longitud", p.longitud());
        m.put("visitada", p.visitada());
        return m;
    }
}
