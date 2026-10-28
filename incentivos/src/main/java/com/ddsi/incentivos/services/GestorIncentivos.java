package com.ddsi.incentivos.services;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import com.ddsi.incentivos.domain.Donante.DonacionIndependiente;
import com.ddsi.incentivos.dto.ContactoRequestDTO;
import com.ddsi.incentivos.dto.DonacionIndependienteDTO;
import com.ddsi.incentivos.dto.DonanteRequestDTO;
import com.ddsi.incentivos.dto.DonanteResponseDTO;
import com.ddsi.incentivos.errors.CategoriaNotFoundException;
import com.ddsi.incentivos.errors.ContactoNotFoundException;
import com.ddsi.incentivos.errors.DonacionIndependienteYaEntregadaException;
import com.ddsi.incentivos.errors.DonacionNotFoundException;
import com.ddsi.incentivos.repository.*;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import com.ddsi.incentivos.domain.Incentivos.Ranking;
import com.ddsi.incentivos.errors.DonanteNotFoundException;
import com.ddsi.incentivos.domain.Donante.Contacto;
import com.ddsi.incentivos.domain.Donante.Donante;
import com.ddsi.incentivos.domain.Incentivos.Categoria;
import com.ddsi.incentivos.domain.Incentivos.Insignia;
import com.ddsi.incentivos.domain.Incentivos.Mision;
import com.ddsi.incentivos.domain.Incentivos.MisionCompletitud;
import com.ddsi.incentivos.dto.DonacionesPorUUIDDTO;

@Service
public class GestorIncentivos {
    private final DonanteRepository donanteRepository;
    private final RankingRepository rankingRepository;
    private final CategoriaRepository categoriaRepository;
    private final MisionRepository misionRepository;
    private final DonacionRepository donacionRepository;
    private final ContactoRepository contactoRepository;
    private final InsigniaRepository insigniaRepository;

    public GestorIncentivos(DonanteRepository donanteRepository, CategoriaRepository categoriaRepository, MisionRepository misionRepository, RankingRepository rankingRepository, DonacionRepository donacionRepository, ContactoRepository contactoRepository, InsigniaRepository insigniaRepository) {
        this.donanteRepository = donanteRepository;
        this.categoriaRepository = categoriaRepository;
        this.misionRepository = misionRepository;
        this.rankingRepository = rankingRepository;
        this.donacionRepository = donacionRepository;
        this.contactoRepository = contactoRepository;
        this.insigniaRepository = insigniaRepository;
    }

    @PostConstruct
    @Transactional
    // PARA TESTS
    // /*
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
            UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa3"),
            cat,
            0,
            Arrays.asList(in),
            true
        );
        this.donanteRepository.save(d);
    }
     // */

    public void agregarMision(Mision mision) {
        misionRepository.save(mision);
    }

    public ArrayList<Mision> getMisiones() {
        return new ArrayList<Mision>(misionRepository.findAll());
    }

    public void actualizarProgreso(DonacionesPorUUIDDTO donacionesDeUUID) {
        System.out.println("-- ACTUALIZANDO PROGRESO DE DONANTE CON EL SERVICIO DE DONACIONES --");

        UUID donanteUUID = donacionesDeUUID.getDonante();

        // TODO: Hay que crear un end-point de donantes para poder cargarlos antes de
        // actualizar el progreso. Además ahora los donantes se identifican por UUID, no
        // por mail.
        Donante donante = donanteRepository.findById(donanteUUID)
                                           .orElseThrow(DonanteNotFoundException::new);

        // Si una donacion ya estaba guardada no se vuelve a evaluar, para no sumarla dos veces
        Set<UUID> yaRecibidas = donante.getDonaciones().stream()
                .map(DonacionIndependiente::getUuid)
                .collect(Collectors.toSet());
        List<DonacionIndependiente> nuevas = donacionesDeUUID.getDonaciones()
                                                             .stream()
                                                             .filter(d -> !yaRecibidas.contains(d.getUuid()))
                                                             .map(dto -> this.toEntity(dto))
                                                             .toList();

        donante.agregarDonaciones(nuevas);
        nuevas.forEach(donacion -> progresarEnCategoria(donante, donacion));
        donanteRepository.save(donante);

        System.out.println("-- ACTUALIZACIÓN FINALIZADA --");
    }

    public DonacionIndependiente toEntity(DonacionIndependienteDTO dto) {
        return new DonacionIndependiente(
            dto.getUuid(),
            dto.getCategoria(),
            donanteRepository.findById(dto.getDonante()).orElseThrow(DonanteNotFoundException::new),
            dto.getCantidadBienes(),
            false,
            dto.getFecha()
        );
    }

    public ArrayList<Categoria> getCategorias() {
        return new ArrayList<Categoria>(categoriaRepository.findAll());
    }

    // Al completar una mision la siguiente arranca en 0 y se vuelve a evaluar con la misma donacion
    private void progresarEnCategoria(Donante donante, DonacionIndependiente donacion) {
        progresarEnMision(donante, donacion);

        if (!donante.cambiarCategoria()) return;
        NotificacionDispatcherService notif = new NotificacionDispatcherService();
        notif.notificar(new ArrayList<Contacto>(donante.getContactos()), "Has sido promovido a la categoría " + donante.getCategoriaActual().getNombre());
        progresarEnCategoria(donante, donacion);
    }

    private void progresarEnMision(Donante donante, DonacionIndependiente donacion) {
        if (!donante.tieneMisionActual()) return;

        Mision mision = donante.getMisionActual();
        donante.setProgresoActual(mision.calcularProgreso(donante, donacion));

        Insignia insignia = mision.misionCumplida(donante);
        if (insignia == null) return;

        donante.agregarInsignia(insignia);
        donante.siguienteMision();
        NotificacionDispatcherService notif = new NotificacionDispatcherService();
        notif.notificar(new ArrayList<Contacto>(donante.getContactos()), "Has conseguido la insignia " + insignia.getMision().getNombre());
        N8nService n8n = new N8nService();
        n8n.notificar(
            donante.getContactos().getFirst().getDireccion(),
            donante.getCategoriaActual().getNombre(),
            "Ha conseguido la insignia " + insignia.getMision().getNombre()
        );

        // TODO: Reemplazar la recursividad por un while para que no se nos llene el stack
        progresarEnMision(donante, donacion);
    }

    public ArrayList<DonanteResponseDTO> rankingMensual() {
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
                .map(d -> new DonanteResponseDTO(d))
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

    public Donante getDonante(UUID mail) {
        return donanteRepository.findById(mail).orElseThrow(DonanteNotFoundException::new);
    }

    public DonanteResponseDTO crearDonante(DonanteRequestDTO dto) {
        Donante donante = new Donante(
            dto.getUuid(),
            categoriaRepository.findById(1l).orElseThrow(CategoriaNotFoundException::new),
            0,
            new ArrayList<>(),
            dto.getMostrarInsignias()
        );
        return new DonanteResponseDTO(donanteRepository.save(donante));
    }

    public List<Insignia> getInsigniasDonante(UUID mail) {
        return this.getDonante(mail).getInsignias();
    }

    public Mision getMision(UUID mail) {
        return this.getDonante(mail).getMisionActual();
    }

    public void marcarEntregada(UUID uuid) {
        DonacionIndependiente di = this.donacionRepository.findById(uuid).orElseThrow(DonacionNotFoundException::new);
        if (di.getEntregada()) throw new DonacionIndependienteYaEntregadaException();
        di.setEntregada(true);
        donacionRepository.save(di);

        progresarEnCategoria(di.getDonante(), di);
        donanteRepository.save(di.getDonante());
    }

    public Contacto agregarContacto(UUID uuid, ContactoRequestDTO dto) {
        Donante donante = donanteRepository.findById(uuid).orElseThrow(DonanteNotFoundException::new);
        Contacto contacto = new Contacto(dto.getDireccion(), dto.getTipoContacto());
        donante.agregarcontacto(contacto);
        contactoRepository.save(contacto);
        donanteRepository.save(donante);
        return contacto;
    }

    public Contacto eliminarContacto(Long id) {
        Contacto contacto = contactoRepository.findById(id).orElseThrow(ContactoNotFoundException::new);
        contactoRepository.deleteById(id);
        return contacto;
    }
}
