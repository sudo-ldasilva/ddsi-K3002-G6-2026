package com.ddsi.logistica.domain.Rutas;

import java.util.ArrayList;

import com.ddsi.logistica.domain.Entregas.Direccion;

public class ArmadoDeMapa {

    public static String generarLinkMapa(ArrayList<Direccion> direcciones) {
        StringBuilder url = new StringBuilder("https://www.google.com/maps/dir/");
        for (int i = 0; i < direcciones.size(); i++) {
            url.append(direcciones.get(i).getDireccion().replace(" ", "+"));
            if (i < direcciones.size() - 1) url.append("/");
        }

        return url.toString();
    }

}
