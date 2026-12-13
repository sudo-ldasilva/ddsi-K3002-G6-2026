package com.ddsi.incentivos.services;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

import com.ddsi.incentivos.domain.Donante.DonacionIndependiente;
import com.ddsi.incentivos.domain.Incentivos.*;
import com.ddsi.incentivos.dto.ContactoRequestDTO;
import com.ddsi.incentivos.dto.DonacionIndependienteDTO;
import com.ddsi.incentivos.dto.DonanteRequestDTO;
import com.ddsi.incentivos.dto.DonanteRequestPutDTO;
import com.ddsi.incentivos.dto.DonanteResponseDTO;
import com.ddsi.incentivos.dto.RankingResponseDTO;
import com.ddsi.incentivos.errors.CategoriaNotFoundException;
import com.ddsi.incentivos.errors.ContactoNotFoundException;
import com.ddsi.incentivos.errors.DonacionIndependienteYaEntregadaException;
import com.ddsi.incentivos.errors.DonacionNotFoundException;
import com.ddsi.incentivos.errors.MesDeRankingInvalidoException;
import com.ddsi.incentivos.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ddsi.incentivos.errors.DonanteNotFoundException;
import com.ddsi.incentivos.domain.Donante.Contacto;
import com.ddsi.incentivos.domain.Donante.Donante;
import com.ddsi.incentivos.dto.DonacionesPorUUIDDTO;

@Service
public class GestorIncentivos {
    private final DonanteRepository donanteRepository;
    private final RankingRepository rankingRepository;
    private final CategoriaRepository categoriaRepository;
    private final MisionRepository misionRepository;
    private final DonacionRepository donacionRepository;
    private final ContactoRepository contactoRepository;
    private final NotificacionDispatcherService notificacionDispatcherService;
    private final N8nService n8nService;

    public GestorIncentivos(DonanteRepository donanteRepository, CategoriaRepository categoriaRepository, MisionRepository misionRepository, RankingRepository rankingRepository, DonacionRepository donacionRepository, ContactoRepository contactoRepository, NotificacionDispatcherService notificacionDispatcherService, N8nService n8nService) {
        this.donanteRepository = donanteRepository;
        this.categoriaRepository = categoriaRepository;
        this.misionRepository = misionRepository;
        this.rankingRepository = rankingRepository;
        this.donacionRepository = donacionRepository;
        this.contactoRepository = contactoRepository;
        this.notificacionDispatcherService = notificacionDispatcherService;
        this.n8nService = n8nService;
    }

    /*
    @PostConstruct
    @Transactional
    // PARA TESTS
    public void inicializar() {
        ArrayList<Mision> misiones = new ArrayList<>();
        misiones.add(new MisionCompletitud("Tremendo", 1, "unidades"));
        misiones.add(new MisionCompletitud("Buenisimo", 2, "unidades"));
        misiones.add(new MisionCompletitud("WOW", 5, "unidades"));
        misiones.add(new MisionCompletitud("QUE EU FAÇO AGORA?", 10, "unidades"));
        misiones.add(new MisionCompletitud("DEMASIADAS DONACIONES AAAAAAAAAAAAAAAAAAAAAAHHH", 22, "unidades"));
        misiones.add(new MisionCompletitud("QUE HAGO CON TANTAS DONACIONES AYUDAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA", 55, "unidades"));
        misiones.add(new MisionCompletitud("Tacaño", 5, "cat1"));


        Categoria cat = new Categoria("Cat", misiones.stream().map(misionRepository::save).toList(), null);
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
     */

    public void agregarMision(Mision mision) {
        misionRepository.save(mision);
    }

    public List<Mision> getMisiones() {
        return misionRepository.findAll();
    }

    public void actualizarProgreso(DonacionesPorUUIDDTO donacionesDeUUID) {
        System.out.println("-- ACTUALIZANDO PROGRESO DE DONANTE CON EL SERVICIO DE DONACIONES --");

        UUID donanteUUID = donacionesDeUUID.getDonante();

        System.out.println("UUID: " + donanteUUID);
        Donante donante = donanteRepository.findById(donanteUUID)
                .orElseThrow(DonanteNotFoundException::new);

        // Si una donacion ya estaba guardada no se vuelve a evaluar, para no sumarla dos veces
        // Set<UUID> yaRecibidas = donante.getDonaciones().stream()
        //         .map(DonacionIndependiente::getUuid)
        //         .collect(Collectors.toSet());
        // List<DonacionIndependiente> nuevas = donacionesDeUUID.getDonaciones()
        //                                                      .stream()
        //                                                      .filter(d -> !yaRecibidas.contains(d.getUuid()))
        //                                                      .map(this::toEntity)
        //                                                      .toList();
        List<DonacionIndependiente> donaciones = donacionesDeUUID.getDonaciones().stream().map(this::toEntity).toList();

        donante.agregarDonaciones(donaciones);
        donaciones.forEach(donacion -> progresarEnCategoria(donante, donacion));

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

    public List<DonanteResponseDTO> getDonantes() {
        return donanteRepository.findByActivo(true).stream()
                .map(DonanteResponseDTO::new)
                .toList();
    }

    public List<Categoria> getCategorias() {
        return categoriaRepository.findAll();
    }

    // Al completar una mision la siguiente arranca en 0 y se vuelve a evaluar con la misma donacion
    private void progresarEnCategoria(Donante donante, DonacionIndependiente donacion) {
        progresarEnMision(donante, donacion);
        if (!donante.cambiarCategoria()) return;

        try {
            notificacionDispatcherService.notificar(donante.getContactos(),
                    "Has sido promovido a la categoría " + donante.getCategoriaActual().getNombre(),
                    donante.getUuid());
        } catch (Exception e) {
            System.out.println("[ERROR] No se pudo conectar con Notificaciones");
            e.printStackTrace();
        }

        progresarEnCategoria(donante, donacion);
    }

    private void progresarEnMision(Donante donante, DonacionIndependiente donacion) {
        if (!donante.tieneMisionActual()) return;

        Mision mision = donante.getMisionActual();
        if(mision instanceof MisionRacha racha)
            racha.setDonacionRepository(donacionRepository);
        donante.setProgresoActual(mision.calcularProgreso(donante, donacion));

        Insignia insignia = mision.misionCumplida(donante);
        if (insignia == null) return;

        donante.agregarInsignia(insignia);
        donante.siguienteMision();

        try {
            notificacionDispatcherService.notificar(donante.getContactos(),
                    "Has conseguido la insignia " + insignia.getMision().getNombre(),
                    donante.getUuid());
        } catch (Exception e) {
            System.out.println("[ERROR] No se pudo conectar con Notificaciones");
            e.printStackTrace();
        }

        try {
            n8nService.notificar(
                    donante.getNombre(),
                    donante.getCategoriaActual().getNombre(),
                    "Ha conseguido la insignia " + insignia.getMision().getNombre()
            );
        } catch (Exception e) {
            System.out.println("[ERROR] No se pudo conectar con N8N");
            e.printStackTrace();
        }

        // TODO: Reemplazar la recursividad por un while para que no se nos llene el stack
        progresarEnMision(donante, donacion);
    }

    /** Ranking del último mes cerrado: el mes en curso todavía no terminó y la gente sigue donando. */
    public RankingResponseDTO rankingMensual() {
        return rankingDelMes(YearMonth.now().minusMonths(1));
    }

    /**
     * Ranking de un mes puntual. Sin anio ni mes devuelve el del último mes cerrado.
     * Solo acepta meses anteriores al actual: el mes en curso (y los futuros) todavía no cerraron.
     */
    public RankingResponseDTO rankingMensual(Integer anio, Integer mes) {
        if (anio == null && mes == null) return rankingMensual();
        if (anio == null || mes == null) throw new MesDeRankingInvalidoException("Hay que indicar anio y mes juntos");
        if (mes < 1 || mes > 12) throw new MesDeRankingInvalidoException("El mes debe estar entre 1 y 12");

        YearMonth pedido;
        try {
            pedido = YearMonth.of(anio, mes);
        } catch (DateTimeException e) {
            throw new MesDeRankingInvalidoException("Año inválido: " + anio);
        }
        if (!pedido.isBefore(YearMonth.now()))
            throw new MesDeRankingInvalidoException("Solo hay ranking de meses anteriores a " + YearMonth.now());
        return rankingDelMes(pedido);
    }

    /** Se calcula la primera vez que se pide y se guarda; como ese mes ya cerró, no vuelve a cambiar. */
    private RankingResponseDTO rankingDelMes(YearMonth mes) {
        LocalDate inicioMes = mes.atDay(1);
        LocalDate inicioMesSiguiente = mes.plusMonths(1).atDay(1);

        Ranking ranking = rankingRepository.findByAnioAndMes(mes.getYear(), mes.getMonthValue()).orElse(null);
        if (ranking == null) {
            List<Donante> donantesRanking = donanteRepository.obtenerRankingDonantesMes(inicioMes, inicioMesSiguiente);
            ranking = new Ranking(mes.getYear(), mes.getMonthValue(), donantesRanking);
            rankingRepository.save(ranking);
        }

        List<Donante> donantes = ranking.getDonantes();
        List<RankingResponseDTO.Posicion> posiciones = new ArrayList<>();
        for (int i = 0; i < donantes.size(); i++) {
            Donante donante = donantes.get(i);
            posiciones.add(new RankingResponseDTO.Posicion(i + 1, donante.getUuid(), donante.getNombre(),
                    insigniasEntre(donante, inicioMes, inicioMesSiguiente)));
        }
        return new RankingResponseDTO(mes.getYear(), mes.getMonthValue(), posiciones);
    }

    /** Insignias completadas en [desde, hasta): mismo criterio que obtenerRankingDonantesMes. */
    private long insigniasEntre(Donante donante, LocalDate desde, LocalDate hasta) {
        if (donante.getInsignias() == null) return 0;
        return donante.getInsignias().stream()
                .map(Insignia::getFechaCompletada)
                .filter(fecha -> fecha != null && !fecha.isBefore(desde) && fecha.isBefore(hasta))
                .count();
    }

    public Donante getDonante(UUID uuid) {
        return donanteRepository.findById(uuid).orElseThrow(DonanteNotFoundException::new);
    }

    public DonanteResponseDTO getDonanteDTO(UUID uuid) {
        return new DonanteResponseDTO(donanteRepository.findById(uuid).orElseThrow(DonanteNotFoundException::new));
    }

    public DonanteResponseDTO actualizarDonanteMostrarInsignias(UUID uuid, Boolean b) {
        Donante donante = donanteRepository.findById(uuid).orElseThrow(DonanteNotFoundException::new);
        donante.setMostrarInsignias(b);
        return new DonanteResponseDTO(donanteRepository.save(donante));
    }

    public DonanteResponseDTO actualizarDonante(UUID uuid, DonanteRequestPutDTO dto) {
        Donante donante = donanteRepository.findById(uuid).orElseThrow(DonanteNotFoundException::new);

        if (dto.getNombre() != null) donante.setNombre(dto.getNombre());

        return new DonanteResponseDTO(donanteRepository.save(donante));
    }

    public DonanteResponseDTO crearDonante(DonanteRequestDTO dto) {
        Donante donante = new Donante(
                dto.getUuid(),
                dto.getNombre(),
                categoriaRepository.findById(1L).orElseThrow(CategoriaNotFoundException::new),
                0,
                new ArrayList<>()
        );
        return new DonanteResponseDTO(donanteRepository.save(donante));
    }

    @Transactional
    public DonanteResponseDTO eliminarDonante(UUID uuid) {
        Donante donante = getDonante(uuid);
        donante.setNombre("Donante anónimo");
        if (donante.getContactos() != null) donante.getContactos().clear();
        donante.setActivo(false);
        donanteRepository.save(donante);
        return new DonanteResponseDTO(donante);
    }

    public DonanteResponseDTO cambiarMostrarInsignia(UUID uuid, boolean mostrarInsignia) {
        Donante donante = getDonante(uuid);
        donante.setMostrarInsignias(mostrarInsignia);
        donanteRepository.save(donante);
        return new DonanteResponseDTO(donante);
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
        Contacto contacto = new Contacto(dto.getId(), dto.getDireccion(), dto.getTipoContacto());
        donante.agregarContacto(contacto);
        donanteRepository.save(donante);
        return contacto;
    }

    public Contacto eliminarContacto(Long id) {
        Contacto contacto = contactoRepository.findById(id).orElseThrow(ContactoNotFoundException::new);
        contactoRepository.deleteById(id);
        return contacto;
    }
}