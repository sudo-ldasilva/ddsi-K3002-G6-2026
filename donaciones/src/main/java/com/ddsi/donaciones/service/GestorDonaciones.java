package com.ddsi.donaciones.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.Donacion.Donacion;
import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.Donacion.BienDonado;
import com.ddsi.donaciones.domain.Donacion.Subcategoria;
import com.ddsi.donaciones.domain.Donacion.BienPerecedero;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidad;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.NecesidadIndividual;
import com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion;
import com.ddsi.donaciones.domain.Donacion.EstadoDonacion;
import com.ddsi.donaciones.domain.Donacion.ComprobanteRecepcion;
import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.errors.DonacionIndependienteNotFoundException;
import com.ddsi.donaciones.errors.DonacionNotFoundException;
import com.ddsi.donaciones.errors.NecesidadNotFoundException;
import com.ddsi.donaciones.errors.NecesidadYaCubiertaException;

public class GestorDonaciones {
    private static GestorDonaciones gestorDonaciones = null;
    private ArrayList<Donacion> donaciones;
    private ArrayList<DonacionIndependiente> posiblesDonaciones;

    private GestorDonaciones() {
        this.donaciones = new ArrayList<>();
        this.posiblesDonaciones = new ArrayList<>();
    }

    public static GestorDonaciones getInstance() {
        if (gestorDonaciones == null) {
            gestorDonaciones = new GestorDonaciones();
        }
        return gestorDonaciones;
    }

    public void donar(Donacion donacion) {
        donaciones.add(donacion);
    }

    public ArrayList<Donacion> getDonaciones() {
        return donaciones;
    }

    public ArrayList<DonacionIndependiente> getDonacionesIndependientes() {
        return posiblesDonaciones;
    }

    public ArrayList<Donacion> getDonacionesByDonante(Donante donante) {
        return donaciones.stream().filter(d -> d.getDonante().equals(donante)).collect(Collectors.toCollection(ArrayList::new));
    }

    public DonacionIndependiente getDonacionIndependienteByUUID(UUID uuid) throws DonacionIndependienteNotFoundException {
        for (int i = 0; i < posiblesDonaciones.size(); i++) {
            DonacionIndependiente donacion = posiblesDonaciones.get(i);
            if (donacion.getUUID().equals(uuid)) {
                return donacion;
            }
        }
        throw new DonacionIndependienteNotFoundException();
    }

    public Donacion getDonacionByUUID(UUID uuid) throws DonacionNotFoundException {
        for (int i = 0; i < donaciones.size(); i++) {
            Donacion donacion = donaciones.get(i);
            if (donacion.getUUID().equals(uuid)) {
                return donacion;
            }
        }
        throw new DonacionNotFoundException();
    }

    public Donacion eliminarDonacionByUUID(UUID uuid) throws DonacionNotFoundException {
        for (int i = 0; i < donaciones.size(); i++) {
            if (donaciones.get(i).getUUID().equals(uuid)) {
                Donacion donacion = donaciones.remove(i);
                return donacion;
            }
        }
        throw new DonacionNotFoundException();
    }

    public ArrayList<DonacionIndependiente> segmentarDonaciones() {
        ArrayList<DonacionIndependiente> donacionesCreadas = new ArrayList<>();
        donaciones.stream().filter(d->!d.yaFueSegmentada()).forEach(d -> {
                ArrayList<DonacionIndependiente> dis = this.generarDonacionesIndependientes(d);
                donacionesCreadas.addAll(dis);
        });
        posiblesDonaciones.addAll(donacionesCreadas);
        return donacionesCreadas;
    }

    public ArrayList<DonacionIndependiente> generarDonacionesIndependientes(Donacion donacion) {
        ArrayList<DonacionIndependiente> donacionesInd = new ArrayList<>();

        for (BienDonado bien : donacion.getBienes()) {//para vencidos
            if (bien.getBien() instanceof BienPerecedero bienPerecedero) {
                if (bienPerecedero.estaVencido()) {
                    continue;
                }
            }
            Subcategoria sc = bien.getBien().getSubcategoria();

            DonacionIndependiente donacionInd =
                donacionesInd
                .stream()
                .filter(
                        d -> d.getSubcategoria().equals(sc)
                        && (
                            !sc.getCategoria().esPerecedero()
                            || !d.getSubcategoria().getCategoria().esPerecedero()
                            || ((BienPerecedero) d.getBienes().get(0).getBien()).getFechaVencimiento().equals(((BienPerecedero) bien.getBien()).getFechaVencimiento())
                        )
                )
                .findFirst()
                .orElse(null); // Devuelve el objeto si lo encuentra, o null si no

            if (donacionInd == null) {
                donacionInd = new DonacionIndependiente(sc, null, donacion);
                donacionesInd.add(donacionInd);
            }

            donacionInd.agregarBien(bien);
        }

        donacion.marcarSegmentada();

        return donacionesInd;
    }

    public void asignarDonacionIndependiente(UUID donacionUUID, UUID campaniaUUID) throws DonacionIndependienteNotFoundException, NecesidadNotFoundException, NecesidadYaCubiertaException {
        DonacionIndependiente donacionIndependiente = this.getDonacionIndependienteByUUID(donacionUUID);

        CampaniaNecesidad campania = GestorEntidadesBeneficiarias.getInstance().obtenerCampaniaDeNecesidad(campaniaUUID);
        NecesidadIndividual necesidadAsignada = campania.getNecesidades().stream().filter(n -> n.getSubcategoria().equals(donacionIndependiente.getSubcategoria())).findFirst().orElse(null);
        if (necesidadAsignada == null) throw new NecesidadNotFoundException();
        if (necesidadAsignada.estaCubierta()) throw new NecesidadYaCubiertaException();

        //Asignacion
        necesidadAsignada.recibir(donacionIndependiente);
        donacionIndependiente.setNecesidad(necesidadAsignada);
        campania.getEntidadBeneficiaria().sumarDonacionCuatrimestral();

        //Cambio de Estado
        donacionIndependiente.cambiarEstado(new EstadoDonacion(EstadoDeDonacion.ASIGNACION_REALIZADA, LocalDate.now()));

        //Envio de notificaciones
        // NotificacionDispatcherService notificacionDispatcherService = new NotificacionDispatcherService();
        // ArrayList<Contacto> contactosDonante = new ArrayList<>(donacionIndependiente.getDonacion().getDonante().getMediosDeContacto());
        // notificacionDispatcherService.notificar(contactosDonante,
        //         String.format("Asignacion de Donacion: Se asigno el bien %s a la entidad %s", donacionIndependiente.getSubcategoria(), campania.getEntidadBeneficiaria().getRazonSocial()));
        // ArrayList<Contacto> contactoEntidad = new ArrayList<>();
        // contactoEntidad.add(new Contacto(campania.getEntidadBeneficiaria().getTelefono(), "whatsapp"));
        // contactoEntidad.add(new Contacto(campania.getEntidadBeneficiaria().getTelefono(), "sms"));
        // notificacionDispatcherService.notificar(contactoEntidad, String.format("Asignacion de Donacion: Se te asigno el bien %s", donacionIndependiente.getSubcategoria()));
    }

    public void cambiarEstadoDonacionesVencidas() {
        posiblesDonaciones
            .stream()
            .filter(d ->
                d.getEstadoActual().getEstado() == EstadoDeDonacion.EN_DEPOSITO
                && d.getSubcategoria().getCategoria().esPerecedero()
                && ((BienPerecedero) d.getBienes().get(0).getBien()).estaVencido()
            )
            .forEach(d -> d.cambiarEstado(new EstadoDonacion(EstadoDeDonacion.VENCIDA, LocalDate.now())));
    }

    public void recibirAsignacionDeRuta(ArrayList<UUID> donacionesIndependienteUUID) throws DonacionIndependienteNotFoundException {
        for (UUID uuid : donacionesIndependienteUUID) {
            DonacionIndependiente donacionInd = getDonacionIndependienteByUUID(uuid);

            donacionInd.cambiarEstado(new EstadoDonacion(EstadoDeDonacion.ASIGNACION_REALIZADA, LocalDate.now()));
            NotificacionDispatcherService notif = new NotificacionDispatcherService();
            notif.notificar(donacionInd.getDonacion().getDonante().getMediosDeContacto(), "Su donación fue asignada!");
            ArrayList<Contacto> contactosEntidad = new ArrayList<>();
            contactosEntidad.add(new Contacto(donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(), "whatsapp"));
            contactosEntidad.add(new Contacto(donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(), "sms"));
            notif.notificar(contactosEntidad, "Su donación fue asignada!");
        };
    }

    public void recibirInicioDeRuta(ArrayList<UUID> donacionesIndependienteUUID, String enlaceMapa) throws DonacionIndependienteNotFoundException {
        for (UUID uuid : donacionesIndependienteUUID) {
            DonacionIndependiente donacionInd = getDonacionIndependienteByUUID(uuid);

            donacionInd.cambiarEstado(new EstadoDonacion(EstadoDeDonacion.EN_TRASLADO, LocalDate.now()));
            NotificacionDispatcherService notif = new NotificacionDispatcherService();
            notif.notificar(donacionInd.getDonacion().getDonante().getMediosDeContacto(), "Su donación está en camino! Mapa: " + enlaceMapa);
            ArrayList<Contacto> contactosEntidad = new ArrayList<>();
            contactosEntidad.add(new Contacto(donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(), "whatsapp"));
            contactosEntidad.add(new Contacto(donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(), "sms"));
            notif.notificar(contactosEntidad, "Su donación está en camino! Mapa: " + enlaceMapa);
        };
    }

    public void recibirEntregaExitosa(UUID donacionIndependiente, ComprobanteRecepcion comprobante) throws DonacionIndependienteNotFoundException {
        DonacionIndependiente donacionInd = getDonacionIndependienteByUUID(donacionIndependiente);

        donacionInd.cambiarEstado(new EstadoDonacion(EstadoDeDonacion.ENTREGADA, LocalDate.now()));
        NotificacionDispatcherService notif = new NotificacionDispatcherService();
        notif.notificar(donacionInd.getDonacion().getDonante().getMediosDeContacto(), "Su donación fue entregada! Comprobante: " + comprobante.toString());
        ArrayList<Contacto> contactosEntidad = new ArrayList<>();
        contactosEntidad.add(new Contacto(donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(), "whatsapp"));
        contactosEntidad.add(new Contacto(donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(), "sms"));
        notif.notificar(contactosEntidad, "Su donación fue entregada! Comprobante: " + comprobante.toString());

    }

    public void recibirEntregaFallida(UUID donacionIndependiente, String justificacion, boolean puedeReasignarse) throws DonacionIndependienteNotFoundException {
        DonacionIndependiente donacionInd = getDonacionIndependienteByUUID(donacionIndependiente);

        donacionInd.cambiarEstado(new EstadoDonacion(EstadoDeDonacion.ENTREGA_FALLIDA, LocalDate.now()));
        NotificacionDispatcherService notif = new NotificacionDispatcherService();
        notif.notificar(donacionInd.getDonacion().getDonante().getMediosDeContacto(), "Su donación no se pudo entregar :( Justificación: " + justificacion);
        ArrayList<Contacto> contactosEntidad = new ArrayList<>();
        contactosEntidad.add(new Contacto(donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(), "whatsapp"));
        contactosEntidad.add(new Contacto(donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(), "sms"));
        notif.notificar(contactosEntidad, "Su donación no se pudo entregar :( Justificación: " + justificacion);
        // TODO Notificar al usuario Administrador también

        if (puedeReasignarse) {
            donacionInd.cambiarEstado(new EstadoDonacion(EstadoDeDonacion.EN_DEPOSITO, LocalDate.now()));
        }
    }

    public void dropDonaciones() {
        donaciones = new ArrayList<Donacion>();
        posiblesDonaciones = new ArrayList<DonacionIndependiente>();
    }
}
