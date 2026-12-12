package com.ddsi.logistica.graphql;

import java.util.List;
import java.util.UUID;

import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import com.ddsi.logistica.config.AccesoAdmin;
import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.domain.Entregas.DonacionIndependiente;
import com.ddsi.logistica.domain.Notificacion.Notificacion;
import com.ddsi.logistica.dto.CamionDTO;
import com.ddsi.logistica.dto.EntregaDTO;
import com.ddsi.logistica.dto.ParadaDTO;
import com.ddsi.logistica.dto.RutaDTO;
import com.ddsi.logistica.service.GestorDireccion;
import com.ddsi.logistica.service.GestorEntrega;

/**
 * Resolvers de campos que no se pueden leer "solos" del objeto:
 * <ul>
 *   <li>los getters {@code getUuid()} de los DTOs/dominio no coinciden con el nombre {@code uuid}
 *       que espera GraphQL (graphql-java busca {@code getUuid()}), así que se mapean a mano;</li>
 *   <li>las direcciones y entregas de {@code Parada}/{@code Entrega} viajan como UUID en los DTOs
 *       y acá se resuelven a su objeto completo, sólo si el cliente las pide;</li>
 *   <li>las fechas se exponen como String ISO-8601;</li>
 *   <li>el mail del chofer de un camión solo se devuelve a un administrador.</li>
 * </ul>
 */
@Controller
public class LogisticaSchemaMappings {

    private final GestorDireccion gestorDireccion;
    private final GestorEntrega gestorEntrega;
    private final AccesoAdmin acceso;

    public LogisticaSchemaMappings(GestorDireccion gestorDireccion, GestorEntrega gestorEntrega, AccesoAdmin acceso) {
        this.gestorDireccion = gestorDireccion;
        this.gestorEntrega = gestorEntrega;
        this.acceso = acceso;
    }

    // ---------- uuid ----------

    @SchemaMapping(typeName = "Ruta", field = "uuid")
    public UUID uuid(RutaDTO ruta) {
        return ruta.getUuid();
    }

    @SchemaMapping(typeName = "Parada", field = "uuid")
    public UUID uuid(ParadaDTO parada) {
        return parada.getUuid();
    }

    @SchemaMapping(typeName = "Entrega", field = "uuid")
    public UUID uuid(EntregaDTO entrega) {
        return entrega.getUuid();
    }

    @SchemaMapping(typeName = "DonacionIndependiente", field = "uuid")
    public UUID uuid(DonacionIndependiente donacion) {
        return donacion.getUuid();
    }

    @SchemaMapping(typeName = "Notificacion", field = "uuid")
    public UUID uuid(Notificacion notificacion) {
        return notificacion.getUuid();
    }

    // ---------- camión ----------

    /** Camion llega como CamionDTO (consultas de camiones) o como Camion de dominio (dentro de una Ruta). */
    @SchemaMapping(typeName = "Camion", field = "email")
    public String email(Object camion) {
        String email = camion instanceof CamionDTO dto ? dto.getEmail()
                : camion instanceof Camion c ? c.getEmail() : null;
        return acceso.emailChoferVisible(email);
    }

    // ---------- fechas ----------

    @SchemaMapping(typeName = "Ruta", field = "fecha")
    public String fecha(RutaDTO ruta) {
        return ruta.getFecha() == null ? null : ruta.getFecha().toString();
    }

    @SchemaMapping(typeName = "Parada", field = "fechaVisita")
    public String fechaVisita(ParadaDTO parada) {
        return parada.getFechaVisita() == null ? null : parada.getFechaVisita().toString();
    }

    @SchemaMapping(typeName = "Entrega", field = "fechaLimiteConfirmacion")
    public String fechaLimiteConfirmacion(EntregaDTO entrega) {
        return entrega.getFechaLimiteConfirmacion() == null ? null : entrega.getFechaLimiteConfirmacion().toString();
    }

    @SchemaMapping(typeName = "Notificacion", field = "fechaHora")
    public String fechaHora(Notificacion notificacion) {
        return notificacion.getFechaHora() == null ? null : notificacion.getFechaHora().toString();
    }

    // ---------- relaciones (UUID -> objeto) ----------

    @SchemaMapping(typeName = "Parada", field = "direccion")
    public Direccion direccion(ParadaDTO parada) {
        return gestorDireccion.buscarDireccion(parada.getDireccion());
    }

    @SchemaMapping(typeName = "Parada", field = "entregas")
    public List<EntregaDTO> entregas(ParadaDTO parada) {
        return parada.getEntregas().stream().map(gestorEntrega::buscarEntrega).toList();
    }

    @SchemaMapping(typeName = "Entrega", field = "direccionEntidad")
    public Direccion direccionEntidad(EntregaDTO entrega) {
        return gestorDireccion.buscarDireccion(entrega.getDireccionEntidad());
    }

    @SchemaMapping(typeName = "Entrega", field = "direccionDeposito")
    public Direccion direccionDeposito(EntregaDTO entrega) {
        return gestorDireccion.buscarDireccion(entrega.getDireccionDeposito());
    }
}
