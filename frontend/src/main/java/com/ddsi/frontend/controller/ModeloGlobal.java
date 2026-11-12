package com.ddsi.frontend.controller;

import com.ddsi.frontend.model.EstadoDonacionVista;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Atributos disponibles en todas las plantillas. */
@ControllerAdvice
public class ModeloGlobal {

    private static final Map<String, EstadoDonacionVista> ESTADOS = Arrays.stream(EstadoDonacionVista.values())
            .collect(Collectors.toUnmodifiableMap(Enum::name, Function.identity()));

    /** Estados en el orden del recorrido de una donación (para selects de filtro). */
    @ModelAttribute("listaEstados")
    public EstadoDonacionVista[] listaEstados() {
        return EstadoDonacionVista.values();
    }

    /** Ruta de la página actual (para resaltar la sección activa del menú). */
    @ModelAttribute("rutaActual")
    public String rutaActual(jakarta.servlet.http.HttpServletRequest request) {
        String contexto = request.getContextPath();
        String ruta = request.getRequestURI();
        return ruta.startsWith(contexto) ? ruta.substring(contexto.length()) : ruta;
    }

    private final com.ddsi.frontend.service.UsuarioActual usuarioActual;

    public ModeloGlobal(com.ddsi.frontend.service.UsuarioActual usuarioActual) {
        this.usuarioActual = usuarioActual;
    }

    /** Usuario logueado para la barra superior de los paneles (los controladores pueden reemplazarlo). */
    @ModelAttribute("usuarioPanel")
    public com.ddsi.frontend.service.UsuarioActual.Usuario usuarioPanel() {
        return usuarioActual.logueado().orElse(null);
    }

    /** True si el inicio de sesión real (servicio de autenticación) está habilitado. */
    @ModelAttribute("loginHabilitado")
    public boolean loginHabilitado(@org.springframework.beans.factory.annotation.Value("${frontend.login.habilitado:false}") boolean habilitado) {
        return habilitado;
    }

    /** Página principal del usuario logueado (null si no hay sesión): la barra pública muestra "Mi panel". */
    @ModelAttribute("panelUsuario")
    public String panelUsuario() {
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()
                || !(auth.getPrincipal() instanceof org.springframework.security.oauth2.core.oidc.user.OidcUser)) return null;
        var roles = auth.getAuthorities().stream().map(a -> a.getAuthority()).toList();
        if (roles.contains("ROLE_ADMIN")) return "/admin/deposito";
        if (roles.contains("ROLE_REPRESENTANTE")) return "/entidad/mis-necesidades";
        if (roles.contains("ROLE_DONANTE")) return "/donante/mis-donaciones";
        if (roles.contains("ROLE_CHOFER")) return "/chofer/mis-rutas";
        return null;
    }

    /** Uso en plantillas: ${estados['ENTREGADA']}. */
    @ModelAttribute("estados")
    public Map<String, EstadoDonacionVista> estados() {
        return ESTADOS;
    }
}
