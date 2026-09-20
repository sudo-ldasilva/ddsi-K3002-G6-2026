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

    public ArrayList<DonanteDTO> getDonantes() {
        return this.donanteRepository.getDonantes().stream().map(d -> mapper.toDTO(d)).collect(Collectors.toCollection(ArrayList::new));
    }

    public void agregarDonante(Donante d) {
        if(donanteRepository.getDonanteByMail(d.getMail()) != null) {
            throw new DonanteYaExistenteException();
        } else {
            donanteRepository.guardarDonante(d);
        }
    }

    public void dropDonantes() {
        donanteRepository.drop();
    }

    public DonanteDTO getDonante(String mail) {
        Donante donante =  donanteRepository.getDonanteByMail(mail);
        if(donante == null) throw new DonanteNotFoundException();
        return mapper.toDTO(donante);
    }

    public DonanteDTO eliminarDonante(String mail) {
        return mapper.toDTO(donanteRepository.eliminarDonante(mail));
    }

    public void registrarDonante(DonanteDTO donante) {
        this.registrarDonanteSinNotificar(mapper.toEntity(donante));
        NotificacionDispatcherService notificacionDispatcherService = new NotificacionDispatcherService();
        ArrayList<Contacto> contactosDonante = new ArrayList<>(donante.getMediosDeContacto());
        contactosDonante.addFirst(new Contacto(donante.getMail(), "mail"));
        notificacionDispatcherService.notificar(contactosDonante, "Bienvenida: Gracias por unirte a la iniciativa");

    }

    public void registrarDonanteSinNotificar(Donante donante) {
        donanteRepository.guardarDonante(donante);
    }

    public void notificarDonantesInactivos() {
        donanteRepository.getDonantes().stream().filter(d -> {
            return gestorDonaciones.getDonacionesByDonante(d)
                .stream().map(mapper::toEntity)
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

    public DonanteDTO actualizarDonante(String mail, DonanteDTO dto) {
        if(dto.getTipo().equals("Humana")){
            return this.actualizarPersonaHumana(mail, (PersonaHumanaDTO) dto);
        }
        return this.actualizarPersonaJuridica(mail, (PersonaJuridicaDTO) dto);
    }

    public PersonaHumanaDTO actualizarPersonaHumana(String mail ,PersonaHumanaDTO dto) {
        Donante donante = donanteRepository.getDonanteByMail(mail);
        if(donante == null) throw new DonanteNotFoundException();
        if(!(donante instanceof PersonaHumana)) throw new DonanteNoEsPersonaHumanaException();
        PersonaHumana humana = (PersonaHumana) donante;
        humana.setNombreYApellido(dto.getNombreYApellido());
        humana.setEdad(dto.getEdad());
        humana.setGenero(dto.getGenero());
        humana.setDireccion(dto.getDireccion());
        humana.setMedioPredeterminado(dto.getMedioPredeterminado());
        donanteRepository.guardarDonante(humana);
        return mapper.toDTO(humana);
    }

    public PersonaJuridicaDTO actualizarPersonaJuridica(String mail, PersonaJuridicaDTO dto) {
        Donante donante = donanteRepository.getDonanteByMail(mail);
        if(donante == null) throw new DonanteNotFoundException();
        if(!(donante instanceof PersonaJuridica))  throw new DonanteNoEsPersonaJuridicaException();
        PersonaJuridica juridica = (PersonaJuridica) donante;
        juridica.setMediosDeContacto(dto.getMediosDeContacto());
        juridica.setDocumento(dto.getDocumento());
        juridica.setRazonSocial(dto.getRazonSocial());
        juridica.setTipo(dto.getTipoPersonaJuridica());
        juridica.setRubro(dto.getRubro());
        juridica.setRepresentantes(dto.getRepresentantes());
        donanteRepository.guardarDonante(juridica);
        return mapper.toDTO(juridica);
    }
}
