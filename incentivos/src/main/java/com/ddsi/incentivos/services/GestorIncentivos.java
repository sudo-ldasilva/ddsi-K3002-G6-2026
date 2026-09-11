package com.ddsi.incentivos.services;

import java.time.LocalDate;
import java.util.*;

import com.ddsi.incentivos.domain.Incentivos.Ranking;
import com.ddsi.incentivos.domain.Incentivos.MisionCompletitud;
import com.ddsi.incentivos.errors.DonanteNotFoundException;
import com.ddsi.incentivos.domain.Donante.Contacto;
import com.ddsi.incentivos.domain.Donante.Donante;
import com.ddsi.incentivos.domain.Incentivos.Categoria;
import com.ddsi.incentivos.domain.Incentivos.Insignia;
import com.ddsi.incentivos.domain.Incentivos.Mision;
import com.ddsi.incentivos.dto.DonacionIndependienteDTO;
import com.ddsi.incentivos.dto.DonacionesPorMailDTO;

public class GestorIncentivos {
    private static GestorIncentivos gestorIncentivos = null;
    private ArrayList<Donante> donantes;
    private ArrayList<Categoria> categorias;
    private Ranking ranking;
    private ArrayList<Mision> misiones;

    private GestorIncentivos() {
        this.donantes = new ArrayList<>();
        this.categorias = new ArrayList<>();

        // PARA TESTS
        donantes.add(new Donante(
            "mail@empresa.com",
            new Categoria("Cat", new ArrayList<Mision>(Arrays.asList(new MisionCompletitud("Tacaño", 5, "cat1"))), null),
            0,
            new ArrayList<Insignia>(Arrays.asList(new Insignia(LocalDate.now(), null))),
            true
        ));
        ArrayList<Mision> misiones = new ArrayList<>();
        misiones.add(new MisionCompletitud("Tremendo", 1, "unidades"));
        misiones.add(new MisionCompletitud("Buenisimo", 2, "unidades"));
        misiones.add(new MisionCompletitud("WOW", 5, "unidades"));
        misiones.add(new MisionCompletitud("QUE EU FAÇO AGORA?", 10, "unidades"));
        misiones.add(new MisionCompletitud("DEMASIADAS DONACIONES AAAAAAAAAAAAAAAAAAAAAAHHH", 22, "unidades"));
        misiones.add(new MisionCompletitud("QUE HAGO CON TANTAS DONACIONES AYUDAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA", 55, "unidades"));
        donantes.add(new Donante("email2@email.com", new Categoria("Catt", misiones, null), 5, new ArrayList<Insignia>(), true));
    }

    public static GestorIncentivos getInstance() {
        if (gestorIncentivos == null) {
            gestorIncentivos = new GestorIncentivos();
        }
        return gestorIncentivos;
    }

    public void agregarMision(Mision mision) {
        misiones.add(mision);
    }

    public ArrayList<Mision> getMisiones() {
        return this.misiones;
    }

    public void actualizarProgreso() {
        DonacionesService donacionesService = new DonacionesService();
        ArrayList<DonacionesPorMailDTO> donacionesActuales = donacionesService.getDonacionesPorMail();
        this.actualizarProgreso(donacionesActuales);
    }

    public void actualizarProgreso(ArrayList<DonacionesPorMailDTO> donacionesActuales) {
        for (DonacionesPorMailDTO donacionPorMail : donacionesActuales) {
            String mailDonante = donacionPorMail.getMailDonante();

            Donante donante = null;
            Iterator<Donante> it = donantes.iterator();
            while (it.hasNext()) {
                Donante actual = it.next();
                if (actual.getMail().equalsIgnoreCase(mailDonante)) {
                    donante = actual;
                    it.remove();
                    break;
                }
            }

            if (donante == null) {
                donante = new Donante(mailDonante, null, 0, new ArrayList<Insignia>(), false);
            }

            progresarEnCategoria(donante, donacionPorMail.getDonaciones());
            donantes.add(donante);
        }
    }

    public ArrayList<Categoria> getCategorias() {
        return categorias;
    }

    private void progresarEnCategoria(Donante donante, ArrayList<DonacionIndependienteDTO> donaciones) {
        progresarEnMision(donante, donaciones);

        try {
            donante.cambiarCategoria(donaciones);
            progresarEnCategoria(donante, donaciones);
            NotificacionDispatcherService notif = new NotificacionDispatcherService();
            notif.notificar(new ArrayList<Contacto>(List.of(new Contacto(donante.getMail(), "mail"))), "Has sido promovido a la categoría " + donante.getCategoriaActual().getNombre());
        } catch (Exception error) {
        }
    }

    private void progresarEnMision(Donante donante, ArrayList<DonacionIndependienteDTO> donaciones) {
        Insignia insignia = donante.getMisionActual() != null ? donante.getMisionActual().misionCumplida(donante, donaciones) : null;
        if (insignia == null) return;

        donante.agregarInsignia(insignia);
        donante.siguienteMision();
        NotificacionDispatcherService notif = new NotificacionDispatcherService();
        notif.notificar(new ArrayList<Contacto>(List.of(new Contacto(donante.getMail(), "mail"))), "Has conseguido la insignia " + insignia.getMision().getNombre());
        N8nService n8n = new N8nService();
        n8n.notificar(
            donante.getMail(),
            donante.getCategoriaActual().getNombre(),
            "Ha conseguido la insignia " + insignia.getMision().getNombre()
        );
        progresarEnMision(donante, donaciones);
    }

    public ArrayList<Donante> rankingMensual() {
        LocalDate hoy = LocalDate.now();
        int mesActual = hoy.getMonthValue();
        int añoActual = hoy.getYear();

        if (ranking == null || (mesActual != ranking.getMes() && añoActual != ranking.getAño())) {
            ranking = new Ranking(añoActual, mesActual);
        }

        return ranking.getDonantes();
    }

    public long contarInsigniasDelMes(Donante donante, int mes, int anio) {
        return donante.getInsignias().stream()
                .filter(i -> i.getFechaCompletada().getMonthValue() == mes
                        && i.getFechaCompletada().getYear() == anio)
                .count();
    }

    public ArrayList<Donante> getDonantes() {
        return donantes;
    }

    public Donante getDonante(String mail) throws DonanteNotFoundException {
        Optional<Donante> donanteQuizas = donantes.stream().filter(d -> d.getMail().equals(mail)).findFirst();
        if (donanteQuizas.isEmpty()) throw new DonanteNotFoundException();
        return donanteQuizas.get();
    }

    public void agregarDonante(Donante donante) {
        donantes.add(donante);
    }
}
