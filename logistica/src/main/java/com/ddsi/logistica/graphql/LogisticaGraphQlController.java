package com.ddsi.logistica.graphql;

import java.util.List;
import java.util.UUID;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import com.ddsi.logistica.config.AccesoAdmin;
import com.ddsi.logistica.domain.Notificacion.Notificacion;
import com.ddsi.logistica.dto.CamionDTO;
import com.ddsi.logistica.dto.DonacionIndependienteDTO;
import com.ddsi.logistica.dto.EntregaDTO;
import com.ddsi.logistica.dto.RutaDTO;
import com.ddsi.logistica.errors.JustificacionDeEntregaFallidaVaciaException;
import com.ddsi.logistica.graphql.input.CamionFiltro;
import com.ddsi.logistica.graphql.input.CamionInput;
import com.ddsi.logistica.graphql.input.CamionUpdateInput;
import com.ddsi.logistica.graphql.input.DonacionIndependienteInput;
import com.ddsi.logistica.graphql.input.EntregaFiltro;
import com.ddsi.logistica.graphql.input.RutaFiltro;
import com.ddsi.logistica.service.GestorCamion;
import com.ddsi.logistica.service.GestorEntrega;
import com.ddsi.logistica.service.GestorRuta;

/**
 * Queries y mutations de GraphQL. Es una capa fina: delega todo en los mismos
 * gestores que usan los controllers REST, así la lógica de negocio no se duplica.
 */
@Controller
public class LogisticaGraphQlController {

    private final GestorCamion gestorCamion;
    private final GestorEntrega gestorEntrega;
    private final GestorRuta gestorRuta;
    private final AccesoAdmin acceso;

    public LogisticaGraphQlController(GestorCamion gestorCamion, GestorEntrega gestorEntrega, GestorRuta gestorRuta,
                                      AccesoAdmin acceso) {
        this.gestorCamion = gestorCamion;
        this.gestorEntrega = gestorEntrega;
        this.gestorRuta = gestorRuta;
        this.acceso = acceso;
    }

    // ---------- Queries ----------

    @QueryMapping
    public List<CamionDTO> camiones(@Argument CamionFiltro filtro) {
        if (filtro == null) filtro = new CamionFiltro(null, null, null, null, null);
        return gestorCamion.buscarCamiones(
                filtro.disponible(),
                filtro.capacidadCargaMinima(),
                filtro.capacidadVolumenMinima(),
                filtro.alturaMaxima(),
                filtro.incluirInactivosONo());
    }

    @QueryMapping
    public CamionDTO camion(@Argument String patente) {
        return gestorCamion.buscarCamion(patente);
    }

    @QueryMapping
    public EntregaDTO entrega(@Argument UUID uuid) {
        return gestorEntrega.buscarEntrega(uuid);
    }

    @QueryMapping
    public List<EntregaDTO> entregas(@Argument EntregaFiltro filtro) {
        if (filtro == null) filtro = new EntregaFiltro(null, null, null);
        return gestorEntrega.buscarEntregas(filtro.estado(), filtro.uuidEntidad(), filtro.patente());
    }

    @QueryMapping
    public List<RutaDTO> rutas(@Argument RutaFiltro filtro) {
        if (filtro == null) filtro = new RutaFiltro(null, null, null, null);
        return gestorRuta.buscarRutas(filtro.desde(), filtro.hasta(), filtro.patente());
    }

    @QueryMapping
    public List<RutaDTO> rutasDeHoy() {
        return gestorRuta.getRutasDeHoy();
    }

    @QueryMapping
    public String mapaDeRuta(@Argument UUID uuid) {
        return gestorRuta.getMapa(uuid);
    }

    // ---------- Mutations: camiones (solo ADMIN, igual que en REST) ----------

    @MutationMapping
    public CamionDTO crearCamion(@Argument CamionInput input) {
        acceso.exigirAdmin();
        CamionDTO dto = new CamionDTO();
        dto.setPatente(input.patente());
        dto.setCapacidadVolumen((float) input.capacidadVolumen());
        dto.setCapacidadCarga((float) input.capacidadCarga());
        dto.setAltura((float) input.altura());
        dto.setDisponible(input.disponible());
        return gestorCamion.agregarCamion(dto);
    }

    @MutationMapping
    public CamionDTO actualizarCamion(@Argument String patente, @Argument CamionUpdateInput input) {
        acceso.exigirAdmin();
        CamionDTO dto = new CamionDTO();
        dto.setPatente(patente);
        dto.setCapacidadVolumen((float) input.capacidadVolumen());
        dto.setCapacidadCarga((float) input.capacidadCarga());
        dto.setAltura((float) input.altura());
        dto.setDisponible(input.disponible());
        return gestorCamion.actualizarCamion(patente, dto);
    }

    @MutationMapping
    public CamionDTO asignarChofer(@Argument String patente, @Argument String email) {
        acceso.exigirAdmin();
        return gestorCamion.asignarChofer(patente, email);
    }

    @MutationMapping
    public CamionDTO eliminarCamion(@Argument String patente) {
        acceso.exigirAdmin();
        return gestorCamion.eliminarCamion(patente);
    }

    // ---------- Mutations: rutas ----------

    @MutationMapping
    public List<RutaDTO> generarRutas(@Argument List<DonacionIndependienteInput> donaciones) {
        List<DonacionIndependienteDTO> dtos = donaciones.stream()
                .map(DonacionIndependienteInput::toDTO)
                .toList();
        return gestorRuta.crearRutas(dtos);
    }

    @MutationMapping
    public RutaDTO iniciarRuta(@Argument UUID uuid) {
        return gestorRuta.registrarInicioDeRuta(uuid);
    }

    // ---------- Mutations: entregas ----------

    @MutationMapping
    public EntregaDTO registrarEntregaExitosa(@Argument UUID uuid, @Argument List<String> fotos) {
        return gestorEntrega.registrarEntregaExitosa(uuid, fotos == null ? List.of() : fotos);
    }

    @MutationMapping
    public EntregaDTO registrarEntregaFallida(@Argument UUID uuid, @Argument String justificacion) {
        if (justificacion == null || justificacion.isBlank()) throw new JustificacionDeEntregaFallidaVaciaException();
        return gestorEntrega.registrarEntregaFallida(uuid, justificacion);
    }

    // ---------- Mutations: notificaciones ----------

    @MutationMapping
    public List<Notificacion> leerNotificaciones() {
        return gestorRuta.leerNotificaciones();
    }
}
