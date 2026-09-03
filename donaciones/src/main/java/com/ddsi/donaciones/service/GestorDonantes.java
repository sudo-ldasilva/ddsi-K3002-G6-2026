package com.ddsi.donaciones.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;

import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.domain.Donacion.Donacion;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.errors.DonanteNotFoundException;

public class GestorDonantes {
    private static GestorDonantes gestorDonantes = null;
    private ArrayList<Donante> donantesRegistrados = null;

    private GestorDonantes() {
        donantesRegistrados = new ArrayList<>();
    }

    public ArrayList<Donante> getDonantes() {
        return this.donantesRegistrados;
    }

    public void agregarDonante(Donante d) {
        donantesRegistrados.add(d);
    }

    public void dropDonantes() { donantesRegistrados = new ArrayList<>(); }

    public Donante getDonante(String mail) throws DonanteNotFoundException {
        for (int i = 0; i < donantesRegistrados.size(); i++) {
            if (donantesRegistrados.get(i).getMail().equals(mail)) {
                return donantesRegistrados.get(i);
            }
        }
        throw new DonanteNotFoundException();
    }

    public void setDonantes(ArrayList<Donante> ds) {
        donantesRegistrados = ds;
    }

    public Donante eliminarDonante(String mail) throws DonanteNotFoundException {
        for (int i = 0; i < donantesRegistrados.size(); i++) {
            if (donantesRegistrados.get(i).getMail().equals(mail)) {
                return donantesRegistrados.remove(i);
            }
        }
        throw new DonanteNotFoundException();
    }

    public static GestorDonantes getInstance() {
        if (gestorDonantes == null) {
            gestorDonantes = new GestorDonantes();
        }

        return gestorDonantes;
    }

    public void registrarDonante(Donante donante) {
        this.registrarDonanteSinNotificar(donante);
        NotificacionDispatcherService notificacionDispatcherService = new NotificacionDispatcherService();
        ArrayList<Contacto> contactosDonante = new ArrayList<>(donante.getMediosDeContacto());
        contactosDonante.addFirst(new Contacto(donante.getMail(), "mail"));
        notificacionDispatcherService.notificar(contactosDonante, "Bienvenida: Gracias por unirte a la iniciativa");

    }

    public void registrarDonanteSinNotificar(Donante donante) {
        this.donantesRegistrados.add(donante);
    }

    public void notificarDonantesInactivos() {
        donantesRegistrados.stream().filter(d -> {
            return GestorDonaciones.getInstance()
                .getDonacionesByDonante(d)
                .stream()
                .max(Comparator.comparing(Donacion::getFecha))
                .map(donacion -> {
                    return ChronoUnit.DAYS.between(donacion.getFecha(), LocalDate.now()) >= 20;                })
                .orElse(false); // si no tiene donaciones
        })
        .forEach( d -> {
            NotificacionDispatcherService notif = new NotificacionDispatcherService();
            notif.notificar(d.getMediosDeContacto(), "No has donado hace tiempo! Considera realiza una donación :)");
        });
    }
}
