package com.ddsi.frontend.controller;

import com.ddsi.frontend.model.DonacionDestacada;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("entregasDelMes", 37);
        model.addAttribute("destacadas", List.of(
                new DonacionDestacada("Alimentos secos", "12 kg de fideos", "Comedor Los Pibes de Lugano",
                        "Villa Lugano, CABA", "28 de mayo de 2025", "Foto de la donación de alimentos"),
                new DonacionDestacada("Frutas y verduras", "8 cajones surtidos", "Centro Comunitario El Ceibo",
                        "La Boca, CABA", "23 de mayo de 2025", "Foto de la entrega de frutas y verduras"),
                new DonacionDestacada("Abrigo", "23 camperas", "Parroquia San Cayetano",
                        "Barracas, CABA", "16 de mayo de 2025", "Foto de la donación de camperas"),
                new DonacionDestacada("Útiles escolares", "46 cuadernos", "Escuela N.º 17",
                        "Villa Fiorito, Lomas de Zamora", "9 de mayo de 2025", "Foto de la entrega de cuadernos")
        ));
        return "index";
    }
}
