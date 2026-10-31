package com.ddsi.logistica.service;

import com.ddsi.logistica.domain.Entregas.Entrega;
import com.ddsi.logistica.repository.*;
import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.domain.Entregas.DonacionIndependiente;
import com.ddsi.logistica.domain.Entregas.Estado;
import com.ddsi.logistica.domain.Notificacion.Notificacion;
import com.ddsi.logistica.domain.Notificacion.TipoNotificacion;
import com.ddsi.logistica.dto.EntregaDTO;
import com.ddsi.logistica.errors.*;
import com.ddsi.logistica.mapper.Mapper;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
public class GestorEntrega {

    private GestorRuta gestorRuta;
    private NotificacionesRepository notificacionesRepository;
    private GestorCamion gestorCamion;
    private EntregaRepository entregaRepository;
    private Mapper mapper;

    public GestorEntrega(@Lazy GestorRuta gestorRuta, GestorCamion gestorCamion, EntregaRepository entregaRepository, NotificacionesRepository notificacionesRepository, Mapper mapper) {
        this.gestorCamion = gestorCamion;
        this.gestorRuta = gestorRuta;
        this.notificacionesRepository = notificacionesRepository;
        this.entregaRepository = entregaRepository;
        this.mapper = mapper;
    }

    public void actualizarEntrega(Entrega entrega) {
        entregaRepository.save(entrega);
    }

    public EntregaDTO buscarEntrega(UUID uuid) {
        return mapper.toDTO(entregaRepository.findById(uuid).orElseThrow(EntregaNotFoundException::new));
    }

    public ArrayList<Entrega> armarEntregas(ArrayList<DonacionIndependiente> donaciones) {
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

        entregaRepository.saveAll(entregas);
        return entregas;
    }

    public ArrayList<Entrega> obtenerEntregasPendientes() {
        return entregaRepository.findAllByEstado(Estado.PENDIENTE);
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
        return gestorCamion.entraEnAlgunCamion(pesoTotal, volumenTotal);
    }

    public EntregaDTO agregarConfirmacionEntrega(UUID uuid, String foto) {
        Entrega entrega = entregaRepository.findById(uuid).orElseThrow(EntregaNotFoundException::new);
        entrega.setFotoConfirmacion(foto);
        return mapper.toDTO(entregaRepository.save(entrega));
    }

    public EntregaDTO cambiarEstado(UUID uuid, Estado estado) {
        Entrega entrega = entregaRepository.findById(uuid).orElseThrow(EntregaNotFoundException::new);
        entrega.setEstadoEntrega(estado);
        return mapper.toDTO(entregaRepository.save(entrega));
    }

    public EntregaDTO registrarEntregaExitosa(UUID uuid) {
        EntregaDTO entrega = this.cambiarEstado(uuid, Estado.ENTREGADA);
        Notificacion notificacion = new Notificacion(
            TipoNotificacion.ENTREGA_EXITOSA,

            entrega.getDonaciones().stream().map(DonacionIndependiente::getUUID).collect(Collectors.toCollection(ArrayList::new)),

            new ArrayList<>(List.of(entrega.getRazonSocial())),

            gestorRuta.getMapa(entrega.getParada().getRuta()),

            gestorRuta.buscarRuta(entrega.getParada().getRuta()).getCamion().getPatente(),

            LocalDateTime.now(),

            null
        );
        notificacionesRepository.save(notificacion);
        return entrega;
    }

    public EntregaDTO registrarEntregaFallida(UUID uuid, String justificacion) {
        EntregaDTO entrega = this.cambiarEstado(uuid, Estado.NO_RECIBIDA);
        Notificacion notificacion = new Notificacion(
            TipoNotificacion.ENTREGA_FALLIDA,

            entrega.getDonaciones().stream().map(DonacionIndependiente::getUUID).collect(Collectors.toCollection(ArrayList::new)),

            new ArrayList<>(List.of(entrega.getRazonSocial())),

            gestorRuta.getMapa(entrega.getParada().getRuta()),

            gestorRuta.buscarRuta(entrega.getParada().getRuta()).getCamion().getPatente(),

            LocalDateTime.now(),

            justificacion
        );

        notificacionesRepository.save(notificacion);
        return entrega;
    }
}
