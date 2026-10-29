package com.ddsi.logistica.service;

import com.ddsi.logistica.domain.Rutas.ArmadoDeMapaGoogleMaps;
import com.ddsi.logistica.domain.Rutas.Ruta;
import com.ddsi.logistica.dto.DonacionIndependienteDTO;
import com.ddsi.logistica.dto.RutaDTO;
import com.ddsi.logistica.mapper.Mapper;
import com.ddsi.logistica.repository.*;
import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.domain.Entregas.DonacionIndependiente;
import com.ddsi.logistica.domain.Entregas.Entrega;
import com.ddsi.logistica.domain.Entregas.Estado;
import com.ddsi.logistica.domain.Notificacion.Notificacion;
import com.ddsi.logistica.domain.Notificacion.TipoNotificacion;
import com.ddsi.logistica.errors.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

@Service
public class GestorRuta {

    private CamionRepository camionRepository;
    private DonacionIndependienteRepository donacionIndependienteRepository;
    private EntregaRepository entregaRepository;
    private NotificacionesRepository notificacionesRepository;
    private RutaRepository rutaRepository;
    private Mapper mapper;

    public GestorRuta(CamionRepository camionRepository, DireccionRepository direccionRepository, DonacionIndependienteRepository donacionIndependienteRepository, EntregaRepository entregaRepository, NotificacionesRepository notificacionesRepository, RutaRepository rutaRepository, Mapper mapper) {
        this.camionRepository = camionRepository;
        // this.direccionRepository = direccionRepository;
        this.donacionIndependienteRepository = donacionIndependienteRepository;
        this.entregaRepository = entregaRepository;
        this.notificacionesRepository = notificacionesRepository;
        this.rutaRepository = rutaRepository;
        this.mapper = mapper;
    }

    public Entrega buscarEntrega(UUID uuid) {
        return entregaRepository.findById(uuid).orElseThrow(EntregaNotFoundException::new);
    }

    public ArrayList<Camion> getCamiones() {
        return new ArrayList<>(camionRepository.findAll());
    }

    public void agregarCamion(Camion camion) {
        camionRepository.save(camion);
    }

    public Camion buscarCamion(String patente)  {
        return camionRepository.findById(patente).orElseThrow(CamionNotFoundException::new);
    }

    public Camion eliminarCamion(String patente) {
        Camion camion = this.buscarCamion(patente);
        camion.setDadoDeBaja(true);
        camionRepository.save(camion);
        return camion;
    }

    public String getMapa(UUID uuid) {
        return this.buscarRuta(uuid).crearMapa(new ArmadoDeMapaGoogleMaps());
    }

    public ArrayList<RutaDTO> crearRutas(List<DonacionIndependienteDTO> donacionesdto) {
        ArrayList<DonacionIndependiente> donaciones = donacionesdto.stream().map(d -> mapper.toEntity(d)).collect(Collectors.toCollection(ArrayList::new));

        ArrayList<Camion> camionesDisponibles = camionRepository.findAll().stream()
                                                                          .filter(c -> c.getDisponible() && !c.getDadoDeBaja())
                                                                          .collect(Collectors.toCollection(ArrayList::new));


        GeolocalizadorService geolocalizador = new GeolocalizadorService();
        geolocalizador.geolocalizarDirecciones(
            donaciones.stream()
                  .map(DonacionIndependiente::getDireccionEntidad)
                  .collect(Collectors.toCollection(ArrayList::new))
        );
        geolocalizador.geolocalizarDirecciones(
            donaciones.stream()
                  .map(DonacionIndependiente::getDireccionDeposito)
                  .collect(Collectors.toCollection(ArrayList::new))
        );

        donacionIndependienteRepository.saveAll(donaciones);

        ArrayList<Entrega> entregas = this.armarEntregas(donaciones);
        entregaRepository.saveAll(entregas);

        CalculoDeRutaAleatoria algoritmo = new CalculoDeRutaAleatoria();
        ArrayList<Ruta> rutasNuevas = algoritmo.crearRuta(obtenerEntregasPendientes(), camionesDisponibles);

        rutaRepository.saveAll(rutasNuevas);
        return rutasNuevas.stream().map(r -> mapper.toDTO(r)).collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<Entrega> obtenerEntregasPendientes() {
        return entregaRepository.findAllByEstado(Estado.PENDIENTE);
    }

    public Ruta buscarRuta(UUID uuid) throws RutaNotFoundException {
        return rutaRepository.findById(uuid).orElseThrow(RutaNotFoundException::new);
    }

    private ArrayList<Entrega> armarEntregas(ArrayList<DonacionIndependiente> donaciones) {
        HashMap<Direccion, ArrayList<DonacionIndependiente>> grupos = new HashMap<>();
        ArrayList<Entrega> entregas = new ArrayList<>();

        //Arma en el hashMap los pares de las direcciones de entrega y las donaciones a entregar en dicha direccion
        for (DonacionIndependiente donacion : donaciones) {
            if (!grupos.containsKey(donacion.getDireccionEntidad())) {
                grupos.put(donacion.getDireccionEntidad(), new ArrayList<>());
            }
            grupos.get(donacion.getDireccionEntidad()).add(donacion);
        }

        for (Map.Entry<Direccion, ArrayList<DonacionIndependiente>> entry : grupos.entrySet()) {
            //Si todas las donaciones entran en algún camión, arma la entrega
            if (this.entraEnAlgunCamion(entry.getValue())) {
                entregas.add(new Entrega(
                    entry.getValue(),
                    entry.getValue().getFirst().getRazonSocial(),
                    entry.getValue().getFirst().getDireccionEntidad(),
                    entry.getValue().getFirst().getDireccionDeposito(),
                    (float) entry.getValue().stream().mapToDouble(DonacionIndependiente::getPeso).sum(),
                    (float) entry.getValue().stream().mapToDouble(DonacionIndependiente::getVolumen).sum()
                ));
            } else {
                //Si no hay ningún camión donde entre, separa las donaciones para poder armar entregas que entren en camiones
                ArrayList<ArrayList<DonacionIndependiente>> listasDonaciones = this.separarEntrega(entry.getValue());
                // Por cada lista de donaciones que separo, construye la entrega
                for (ArrayList<DonacionIndependiente> lista : listasDonaciones) {
                    entregas.add(new Entrega(
                        lista,
                        lista.getFirst().getRazonSocial(),
                        lista.getFirst().getDireccionEntidad(),
                        entry.getValue().getFirst().getDireccionDeposito(),
                        (float) lista.stream().mapToDouble(DonacionIndependiente::getPeso).sum(),
                        (float) lista.stream().mapToDouble(DonacionIndependiente::getVolumen).sum()
                    ));
                }
            }
        }

        return entregas;
    }

    private ArrayList<ArrayList<DonacionIndependiente>> separarEntrega(ArrayList<DonacionIndependiente> donaciones) {
        ArrayList<ArrayList<DonacionIndependiente>> listasDonaciones = new ArrayList<>(); //Lista con las listas de donaciones que forman parte de cada entrega
        listasDonaciones.add(donaciones);

        while (listasDonaciones.stream().anyMatch(ld -> !this.entraEnAlgunCamion(ld))) { //Mientras haya listas de donaciones que no entren en un camion, las divide en dos (solo las que no pueden entrar en un camion)
            if (listasDonaciones.size() == donaciones.size()) { // En caso que ninguna donación entre en ningún camión
                throw new NoHayCamionesQuePuedanLlevarLasDonaciones(); // "No hay camiones que puedan llevar las donaciones"
            }

            ArrayList<ArrayList<DonacionIndependiente>> entran = listasDonaciones.stream()
                                                                                 .filter(this::entraEnAlgunCamion)
                                                                                 .collect(Collectors.toCollection(ArrayList::new));

            ArrayList<ArrayList<DonacionIndependiente>> noEntran = listasDonaciones.stream()
                                                                                   .filter(ld -> !this.entraEnAlgunCamion(ld))
                                                                                   .collect(Collectors.toCollection(ArrayList::new));

            listasDonaciones.clear(); // Vacio la lista para armar la nueva (donde posiblemente entren todas las listas en algun camion)
            listasDonaciones.addAll(entran); // Agrego las donaciones que entraban originalmente
            for (ArrayList<DonacionIndependiente> lista : noEntran) {
                // if (lista.size() == 1) {
                //     throw new Exception("Hay una donación que no puede ser transportada por ningún camión");
                // }
                ArrayList<DonacionIndependiente> l1 = new ArrayList<>(lista.subList(0, lista.size()/2));
                ArrayList<DonacionIndependiente> l2 = new ArrayList<>(lista.subList(lista.size()/2, lista.size()));
                if (l1.size() != 0) listasDonaciones.add(l1);
                if (l2.size() != 0) listasDonaciones.add(l2);
            }
        }
        return listasDonaciones;
    }

    private boolean entraEnAlgunCamion(ArrayList<DonacionIndependiente> donaciones){
        double pesoTotal = donaciones.stream().mapToDouble(DonacionIndependiente::getPeso).sum();
        double volumenTotal = donaciones.stream().mapToDouble(DonacionIndependiente::getVolumen).sum();

        for (Camion camion : camionRepository.findAll().stream().filter(c -> !c.getDadoDeBaja()).toList()) {
            if (camion.soportaEntrega(pesoTotal, volumenTotal)) {
                return true;
            }
        }

        return false;
    }

    public void registrarInicioDeRuta(Ruta ruta) {
        ruta.getParadas().stream().flatMap(p -> p.getEntregas().stream()).forEach(e -> e.setEstadoEntrega(Estado.EN_TRASLADO));
        Notificacion notificacion = new Notificacion(
            TipoNotificacion.INICIO_RUTA,

            ruta.getParadas()
                .stream()
                .flatMap(p -> p.getEntregas().stream())
                .flatMap(e -> e.getDonaciones().stream())
                .map(DonacionIndependiente::getUUID)
                .collect(Collectors.toCollection(ArrayList::new)),

            ruta.getParadas()
                .stream()
                .map(p -> (p.getEntregas().isEmpty()) ? null : p.getEntregas().getFirst().getRazonSocial())
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(ArrayList::new)),

            ruta.crearMapa(new ArmadoDeMapaGoogleMaps()),

            ruta.getCamion().getPatente(),

            LocalDateTime.now(),

            null
        );

        notificacionesRepository.save(notificacion);
    }

    public void registrarEntregaExitosa(Entrega entrega) {
        entrega.setEstadoEntrega(Estado.ENTREGADA);
        Notificacion notificacion = new Notificacion(
            TipoNotificacion.ENTREGA_EXITOSA,

            entrega.getDonaciones().stream().map(DonacionIndependiente::getUUID).collect(Collectors.toCollection(ArrayList::new)),

            new ArrayList<>(List.of(entrega.getRazonSocial())),

            entrega.getParada().getRuta().crearMapa(new ArmadoDeMapaGoogleMaps()),

            entrega.getParada().getRuta().getCamion().getPatente(),

            LocalDateTime.now(),

            null
        );

        notificacionesRepository.save(notificacion);
    }

    public void registrarEntregaFallida(Entrega entrega, String justificacion) {
        entrega.setEstadoEntrega(Estado.NO_RECIBIDA);
        Notificacion notificacion = new Notificacion(
            TipoNotificacion.ENTREGA_FALLIDA,

            entrega.getDonaciones().stream().map(DonacionIndependiente::getUUID).collect(Collectors.toCollection(ArrayList::new)),

            new ArrayList<>(List.of(entrega.getRazonSocial())),

            entrega.getParada().getRuta().crearMapa(new ArmadoDeMapaGoogleMaps()),

            entrega.getParada().getRuta().getCamion().getPatente(),

            LocalDateTime.now(),

            justificacion
        );

        notificacionesRepository.save(notificacion);
    }

    public ArrayList<Notificacion> leerNotificaciones() {
        ArrayList<Notificacion> notificaciones = new ArrayList<>(notificacionesRepository.findAll());
        notificacionesRepository.deleteAll();
        return notificaciones;
    }
}
