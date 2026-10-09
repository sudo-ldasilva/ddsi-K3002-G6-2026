package com.ddsi.incentivos.services;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import com.ddsi.incentivos.dto.DonanteDTO;
import com.ddsi.incentivos.repository.CategoriaRepository;
import com.ddsi.incentivos.repository.DonanteRepository;
import com.ddsi.incentivos.repository.InsigniaRepository;
import com.ddsi.incentivos.repository.MisionRepository;
import com.ddsi.incentivos.repository.RankingRepository;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ddsi.incentivos.domain.Incentivos.Ranking;
import com.ddsi.incentivos.domain.Incentivos.MisionCompletitud;
import com.ddsi.incentivos.errors.DonanteNotFoundException;
import com.ddsi.incentivos.domain.Donante.Contacto;
import com.ddsi.incentivos.domain.Donante.Donante;
import com.ddsi.incentivos.domain.Incentivos.Categoria;
import com.ddsi.incentivos.domain.Incentivos.Insignia;
import com.ddsi.incentivos.domain.Incentivos.Mision;
import com.ddsi.incentivos.dto.DonacionesPorMailDTO;

@Service
public class GestorIncentivos {
    @Autowired
    private DonanteRepository donanteRepository;

    @Autowired
    private RankingRepository rankingRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private MisionRepository misionRepository;

    @Autowired
    private InsigniaRepository insigniaRepository;

    @Autowired
    DonacionesService donacionesService;

    public GestorIncentivos(DonanteRepository donanteRepository, CategoriaRepository categoriaRepository, MisionRepository misionRepository) {
        this.donanteRepository = donanteRepository;
        this.categoriaRepository = categoriaRepository;
        this.misionRepository = misionRepository;
    }

    //@PostConstruct
    //@Transactional
    // PARA TESTS
    /*
    public void inicializar() {
        ArrayList<Mision> misiones = new ArrayList<>();
        misiones.add(new MisionCompletitud("Tremendo", 1, "unidades"));
        misiones.add(new MisionCompletitud("Buenisimo", 2, "unidades"));
        misiones.add(new MisionCompletitud("WOW", 5, "unidades"));
        misiones.add(new MisionCompletitud("QUE EU FAÇO AGORA?", 10, "unidades"));
        misiones.add(new MisionCompletitud("DEMASIADAS DONACIONES AAAAAAAAAAAAAAAAAAAAAAHHH", 22, "unidades"));
        misiones.add(new MisionCompletitud("QUE HAGO CON TANTAS DONACIONES AYUDAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA", 55, "unidades"));
        misiones.add(new MisionCompletitud("Tacaño", 5, "cat1"));

        Categoria cat = new Categoria("Cat", misiones, null);
        this.categoriaRepository.save(cat);

        Insignia in = new Insignia(LocalDate.now(), null);
        this.insigniaRepository.save(in);

        Donante d = new Donante(
            "mail@empresa.com",
            cat,
            0,
            Arrays.asList(in),
            true
        );
        this.donanteRepository.save(d);
    }

     */

    public void agregarMision(Mision mision) {
        misionRepository.save(mision);
    }

    public ArrayList<Mision> getMisiones() {
        return new ArrayList<Mision>(misionRepository.findAll());
    }

    public void actualizarProgreso() {
        ArrayList<DonacionesPorMailDTO> donacionesActuales = donacionesService.getDonacionesPorMail();
        this.actualizarProgreso(donacionesActuales);
    }

    public void actualizarProgreso(ArrayList<DonacionesPorMailDTO> donacionesPorMails) {
        System.out.println("-- ACTUALIZANDO PROGRESO DE DONANTES CON EL SERVICIO DE DONACIONES --");
        for (DonacionesPorMailDTO donacionesDeMail : donacionesPorMails) {
            String mailDonante = donacionesDeMail.getMailDonante();

            Donante donante = null;
            Iterator<Donante> it = donanteRepository.findAll().iterator();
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

            donante.setDonaciones(donacionesDeMail.getDonaciones());

            progresarEnCategoria(donante);
            donanteRepository.save(donante);
        }
        System.out.println("-- ACTUALIZACIÓN FINALIZADA --");
    }

    public ArrayList<Categoria> getCategorias() {
        return new ArrayList<Categoria>(categoriaRepository.findAll());
    }

    private void progresarEnCategoria(Donante donante) {
        progresarEnMision(donante);

        if (!donante.cambiarCategoria()) return;
        NotificacionDispatcherService notif = new NotificacionDispatcherService();
        notif.notificar(new ArrayList<Contacto>(List.of(new Contacto(donante.getMail(), "mail"))), "Has sido promovido a la categoría " + donante.getCategoriaActual().getNombre());
        progresarEnCategoria(donante);
    }

    private void progresarEnMision(Donante donante) {
        Insignia insignia = donante.getMisionActual() != null ? donante.getMisionActual().misionCumplida(donante) : null;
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
        progresarEnMision(donante);
    }

    public ArrayList<DonanteDTO> rankingMensual() {
        LocalDate hoy = LocalDate.now();
        int mesActual = hoy.getMonthValue();
        int añoActual = hoy.getYear();

        Ranking ranking = rankingRepository.findByAnioAndMes(mesActual, añoActual);
        if (ranking == null) {
            // TODO Mejorar esto con la magia de SQL
            ArrayList<Donante> donantesRanking =
                donanteRepository
                .findAll()
                .stream()
                .map(d -> new AbstractMap.SimpleEntry<>(d, this.contarInsigniasDelMes(d, mesActual, añoActual)))
                .filter(entry -> entry.getValue() > 0)
                .sorted(Comparator.comparingLong((Map.Entry<Donante, Long> e) -> e.getValue()).reversed())
                .map(Map.Entry::getKey)
                .collect(Collectors.toCollection(ArrayList::new));

            ranking = new Ranking(añoActual, mesActual, donantesRanking);
            rankingRepository.save(ranking);
        }

        return ranking.getDonantes().stream()
                .map(d -> new DonanteDTO(d))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public long contarInsigniasDelMes(Donante donante, int mes, int anio) {
        return donante.getInsignias().stream()
                .filter(i -> i.getFechaCompletada().getMonthValue() == mes
                        && i.getFechaCompletada().getYear() == anio)
                .count();
    }

    public ArrayList<Donante> getDonantes() {
        return new ArrayList<Donante>(donanteRepository.findAll());
    }

    public Donante getDonante(String mail) {
        Donante donante = donanteRepository.findById(mail).orElse(null);
        if (donante == null) throw new DonanteNotFoundException();
        return donante;
    }

    public void agregarDonante(Donante donante) {
        donanteRepository.save(donante);
    }

    public List<Insignia> getInsigniasDonante(String mail) {
        return this.getDonante(mail).getInsignias();
    }

    public Mision getMision(String mail) {
        return this.getDonante(mail).getMisionActual();
    }

    public Integer getMetrica(String mail) {
        Donante donante = getDonante(mail);
        return donante.getMisionActual().getProgresoActual(donante);
    }
}
