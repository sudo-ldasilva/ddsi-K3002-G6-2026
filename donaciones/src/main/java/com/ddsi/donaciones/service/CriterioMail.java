package com.ddsi.donaciones.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Locacion.TipoContacto;

public class CriterioMail implements CriterioDuplicado {

    @Override
    public boolean sonPosibleDuplicado(Donante existente, Donante candidato) {
        List<String> mailsExistente = extraerMails(existente.getMediosDeContacto());
        List<String> mailsCandidato = extraerMails(candidato.getMediosDeContacto());

        return mailsExistente.stream()
                .anyMatch(mail -> mailsCandidato.stream()
                        .anyMatch(m -> m.equalsIgnoreCase(mail)));
    }

    private List<String> extraerMails(List<Contacto> contactos) {
        return contactos.stream()
                .filter(c -> c.getTipoContacto() == TipoContacto.MAIL)
                .map(c -> c.getDireccion().trim().toLowerCase())
                .collect(Collectors.toCollection(ArrayList::new));
    }
}
