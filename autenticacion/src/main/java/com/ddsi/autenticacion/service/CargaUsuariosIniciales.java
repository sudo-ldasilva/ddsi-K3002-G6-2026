package com.ddsi.autenticacion.service;

import com.ddsi.autenticacion.config.PropiedadesAutorizacion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Precarga los usuarios "hardcodeados" en autorizacion.usuarios-iniciales (ej.: el primer admin). */
@Component
public class CargaUsuariosIniciales implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(CargaUsuariosIniciales.class);

    private final GestorUsuarios gestorUsuarios;
    private final PropiedadesAutorizacion props;

    public CargaUsuariosIniciales(GestorUsuarios gestorUsuarios, PropiedadesAutorizacion props) {
        this.gestorUsuarios = gestorUsuarios;
        this.props = props;
    }

    @Override
    public void run(ApplicationArguments args) {
        boolean hayAlguno = false;
        for (PropiedadesAutorizacion.UsuarioInicial inicial : props.usuariosIniciales()) {
            if (inicial.email() == null || inicial.email().isBlank()) continue;
            hayAlguno = true;
            if (gestorUsuarios.crearSiNoExiste(inicial.email(), inicial.nombre(), inicial.roles())) {
                log.info("Usuario inicial creado: {} {}", inicial.email(), inicial.roles());
            }
        }
        if (!hayAlguno) {
            log.warn("No hay usuarios iniciales configurados (ADMIN_EMAIL vacío): nadie podrá ingresar hasta cargar uno.");
        }
    }
}
