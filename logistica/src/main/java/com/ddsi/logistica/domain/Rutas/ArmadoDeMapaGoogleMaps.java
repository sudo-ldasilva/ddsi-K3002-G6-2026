package com.ddsi.logistica.domain.Rutas;

import java.util.ArrayList;

public class ArmadoDeMapaGoogleMaps implements ArmadoDeMapaStrategy {

    public String generarLinkMapa(ArrayList<String> direcciones) {
        StringBuilder url = new StringBuilder("https://www.google.com/maps/dir/");
        for (int i = 0; i < direcciones.size(); i++) {
            url.append(direcciones.get(i).replace(" ", "+"));
            if (i < direcciones.size() - 1) url.append("/");
        }

        return url.toString();
    }

}
