package com.ddsi.frontend.controller;

import com.ddsi.frontend.model.Acceso;
import com.ddsi.frontend.model.DonacionEntregada;
import com.ddsi.frontend.model.ResultadoDonaciones;
import com.ddsi.frontend.service.DonacionesPublicasService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/** Páginas públicas que comparten la barra superior y el footer. */
@Controller
public class PaginasPublicasController {

    private static final List<Acceso> ACCESOS = List.of(
            new Acceso("fotos", "Acceso público", "Ver fotos de donaciones entregadas",
                    "Consultá las entregas registradas sin iniciar sesión.", "Ver entregas", "/donaciones-entregadas"),
            new Acceso("mapa", "Acceso público", "Ubicar entregas en el mapa",
                    "Explorá las entregas por zona y consultá el detalle de cada marcador.", "Abrir mapa", "/mapa-de-donaciones"),
            new Acceso("cuenta", "Donantes y beneficiarias", "Registro e inicio de sesión",
                    "Publicá una donación, cargá una necesidad o seguí un traslado.", "Ingresar a la plataforma", "/iniciar-sesion"),
            new Acceso("legal", "Documentación", "Información legal y de privacidad",
                    "Leé cómo usamos los datos y cuáles son las condiciones del servicio.", "Consultar documentos", "/informacion-legal")
    );

    private final DonacionesPublicasService donacionesService;

    public PaginasPublicasController(DonacionesPublicasService donacionesService) {
        this.donacionesService = donacionesService;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        ResultadoDonaciones resultado = donacionesService.donacionesEntregadas();
        List<DonacionEntregada> donaciones = resultado.donaciones();
        model.addAttribute("destacadas", donaciones.subList(0, Math.min(4, donaciones.size())));
        model.addAttribute("totalEntregadas", donaciones.size());
        model.addAttribute("datosDeDemostracion", resultado.datosDeDemostracion());
        model.addAttribute("accesos", ACCESOS);
        return "index";
    }

    @GetMapping("/donaciones-entregadas")
    public String donacionesEntregadas(Model model) {
        ResultadoDonaciones resultado = donacionesService.donacionesEntregadas();
        model.addAttribute("donaciones", resultado.donaciones());
        model.addAttribute("datosDeDemostracion", resultado.datosDeDemostracion());
        return "donaciones-entregadas";
    }

    @GetMapping("/mapa-de-donaciones")
    public String mapaDeDonaciones(Model model) {
        ResultadoDonaciones resultado = donacionesService.donacionesEntregadas();
        model.addAttribute("donaciones", resultado.donaciones());
        model.addAttribute("donacionesMapa", resultado.donaciones().stream().map(DonacionEntregada::paraMapa).toList());
        model.addAttribute("datosDeDemostracion", resultado.datosDeDemostracion());
        return "mapa-de-donaciones";
    }

    @GetMapping("/informacion-legal")
    public String informacionLegal() {
        return "informacion-legal";
    }
}
