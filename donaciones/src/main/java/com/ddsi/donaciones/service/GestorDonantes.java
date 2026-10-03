package com.ddsi.donaciones.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.domain.Donacion.Donacion;
import com.ddsi.donaciones.domain.Donante.PersonaHumana;
import com.ddsi.donaciones.domain.Donante.PersonaJuridica;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.dto.DonacionIndependienteDTO;
import com.ddsi.donaciones.dto.DonanteDTO;
import com.ddsi.donaciones.dto.PersonaHumanaDTO;
import com.ddsi.donaciones.dto.PersonaJuridicaDTO;
import com.ddsi.donaciones.errors.DonanteNoEsPersonaHumanaException;
import com.ddsi.donaciones.errors.DonanteNoEsPersonaJuridicaException;
import com.ddsi.donaciones.errors.DonanteNotFoundException;
import com.ddsi.donaciones.errors.DonanteYaExistenteException;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.repository.DonanteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
public class GestorDonantes {
    private final DonanteRepository donanteRepository;
    private final Mapper mapper;
    private final GestorDonaciones gestorDonaciones;

    @Autowired
    public GestorDonantes(Mapper mapper, @Lazy GestorDonaciones gestorDonaciones, DonanteRepository donanteRepository) {
        this.mapper = mapper;
        this.gestorDonaciones = gestorDonaciones;
        this.donanteRepository = donanteRepository;
    }

    //GET
    public ArrayList<DonanteDTO> getDonantes() {
        return this.obtenerDonantes().stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<Donante> obtenerDonantes() {
        return new ArrayList<Donante>(donanteRepository.findAll());
    }

    //GET
    public DonanteDTO getDonante(String mail) {
        return mapper.toDTO(this.obtenerDonante(mail));
    }

    public Donante obtenerDonante(String mail) {
        return donanteRepository.findByMail(mail).orElseThrow( () -> new DonanteNotFoundException());
    }

    //DELETE
    public DonanteDTO eliminarDonante(String mail) {
        DonanteDTO d = mapper.toDTO(donanteRepository.findByMail(mail).orElse(null));
        donanteRepository.deleteByMail(mail);
        return d;
    }

    //POST
    public void registrarDonante(DonanteDTO donante) {
        this.registrarDonanteSinNotificar(donante);
        NotificacionDispatcherService notificacionDispatcherService = new NotificacionDispatcherService();
        ArrayList<Contacto> contactosDonante = new ArrayList<>(donante.getMediosDeContacto());
        contactosDonante.addFirst(new Contacto(donante.getMail(), "mail"));
        notificacionDispatcherService.notificar(contactosDonante, "Bienvenida: Gracias por unirte a la iniciativa");

    }

    public void registrarDonanteSinNotificar(DonanteDTO dto) {
        if(donanteRepository.existsByMail(dto.getMail())) throw new  DonanteYaExistenteException();
        donanteRepository.save(mapper.toEntity(dto));
    }

    //PUT
    public DonanteDTO actualizarDonante(String mail, DonanteDTO dto) {
        if(dto.getTipo().equals("Humana")){
            return this.actualizarPersonaHumana(mail, (PersonaHumanaDTO) dto);
        }
        return this.actualizarPersonaJuridica(mail, (PersonaJuridicaDTO) dto);
    }

    public PersonaHumanaDTO actualizarPersonaHumana(String mail ,PersonaHumanaDTO dto) {
        Donante donante = donanteRepository.findByMail(mail).orElseThrow(() -> new DonanteNotFoundException());
        if(!(donante instanceof PersonaHumana)) throw new DonanteNoEsPersonaHumanaException();
        PersonaHumana humana = (PersonaHumana) donante;
        humana.setNombreYApellido(dto.getNombreYApellido());
        humana.setEdad(dto.getEdad());
        humana.setGenero(dto.getGenero());
        humana.setDireccion(dto.getDireccion());
        humana.setMedioPredeterminado(dto.getMedioPredeterminado());
        return mapper.toDTO(humana);
    }

    public PersonaJuridicaDTO actualizarPersonaJuridica(String mail, PersonaJuridicaDTO dto) {
        Donante donante = donanteRepository.findByMail(mail).orElseThrow(() -> new DonanteNotFoundException());
        if(!(donante instanceof PersonaJuridica))  throw new DonanteNoEsPersonaJuridicaException();
        PersonaJuridica juridica = (PersonaJuridica) donante;
        juridica.setMediosDeContacto(dto.getMediosDeContacto());
        juridica.setDocumento(dto.getDocumento());
        juridica.setRazonSocial(dto.getRazonSocial());
        juridica.setTipo(dto.getTipoPersonaJuridica());
        juridica.setRubro(dto.getRubro());
        juridica.setRepresentantes(dto.getRepresentantes());
        return mapper.toDTO(juridica);
    }

    public void notificarDonantesInactivos() {
        // TODO SQL hacé tu magia acá
        donanteRepository.findAll().stream().filter(d -> {
                    return gestorDonaciones.getDonacionesByDonante(d)
                            .stream()
                            .max(Comparator.comparing(Donacion::getFecha))
                            .map(donacion -> {
                                return ChronoUnit.DAYS.between(donacion.getFecha(), LocalDate.now()) >= 20;})
                            .orElse(false); // si no tiene donaciones
                })
                .forEach( d -> {
                    NotificacionDispatcherService notif = new NotificacionDispatcherService();
                    notif.notificar(d.getMediosDeContacto(), "No has donado hace tiempo! Considera realiza una donación :)");
                });
    }

    public ArrayList<DonacionIndependienteDTO> getDonacionesIndependientesPorMail(String mail) {
        return gestorDonaciones.getDonacionesIndependientes().stream().filter(d -> d.getMailDonante().equalsIgnoreCase(mail)).collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<Contacto> getContactosPorDonante(String mail) {
        return this.obtenerDonante(mail).getMediosDeContacto();
    }

    public ArrayList<Contacto> agregarContactoADonante(String mail, Contacto contacto) {
        Donante donante = this.obtenerDonante(mail);
        donante.agregarContacto(contacto);
        return donante.getMediosDeContacto();
    }

    public void dropDonantes() {
        donanteRepository.deleteAll();
    }
}
