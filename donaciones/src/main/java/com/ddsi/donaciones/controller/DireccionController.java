package com.ddsi.donaciones.controller;

import com.ddsi.donaciones.domain.Locacion.Ciudad;
import com.ddsi.donaciones.domain.Locacion.Pais;
import com.ddsi.donaciones.domain.Locacion.Provincia;
import com.ddsi.donaciones.service.GestorDirecciones;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class DireccionController {

    private final GestorDirecciones gestorDirecciones;

    @Autowired
    public DireccionController(GestorDirecciones gestorDirecciones) {
        this.gestorDirecciones = gestorDirecciones;
    }

    @GetMapping("/paises")
    public List<Pais> recibirPaises(){
        return gestorDirecciones.getPaises();
    }

    @GetMapping("/paises/{id}/provincias")
    public List<Provincia> recibirProvincias(@PathVariable int id){
        return gestorDirecciones.getProvinciasDePais(id);
    }

    @GetMapping("/provincias/{id}/ciudades")
    public List<Ciudad> recibirCiudades(@PathVariable Long id){
        return gestorDirecciones.getCiudadesDeProvincia(id);
    }
}
