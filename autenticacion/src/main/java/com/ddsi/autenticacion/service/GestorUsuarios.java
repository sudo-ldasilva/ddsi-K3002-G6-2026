package com.ddsi.autenticacion.service;

import com.ddsi.autenticacion.config.PropiedadesAutorizacion;
import com.ddsi.autenticacion.domain.DatosIdentidadKeycloak;
import com.ddsi.autenticacion.domain.MotivoRechazo;
import com.ddsi.autenticacion.domain.Rol;
import com.ddsi.autenticacion.domain.Usuario;
import com.ddsi.autenticacion.dto.UsuarioRequestDTO;
import com.ddsi.autenticacion.errors.IngresoRechazadoException;
import com.ddsi.autenticacion.errors.UsuarioDeshabilitadoException;
import com.ddsi.autenticacion.errors.UsuarioNotFoundException;
import com.ddsi.autenticacion.errors.UsuarioYaExistenteException;
import com.ddsi.autenticacion.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
public class GestorUsuarios {

    private final UsuarioRepository repositorio;
    private final String proveedorRequerido;

    public GestorUsuarios(UsuarioRepository repositorio, PropiedadesAutorizacion props) {
        this.repositorio = repositorio;
        this.proveedorRequerido = props.keycloak().proveedorRequerido();
    }

    /**
     * Compara lo que devolvió Keycloak con el registro propio:
     * email verificado + proveedor Google + email registrado + usuario activo + mismo "sub" de Keycloak.
     */
    @Transactional
    public Usuario registrarIngreso(DatosIdentidadKeycloak datos) {
        datos.validar(proveedorRequerido);

        Usuario usuario = repositorio.findByEmail(Usuario.normalizarEmail(datos.email()))
                .orElseThrow(() -> new IngresoRechazadoException(MotivoRechazo.USUARIO_NO_REGISTRADO));

        Optional<Usuario> vinculadoAOtro = repositorio.findByKeycloakId(datos.keycloakId())
                .filter(otro -> !otro.getId().equals(usuario.getId()));
        if (vinculadoAOtro.isPresent()) {
            throw new IngresoRechazadoException(MotivoRechazo.IDENTIDAD_NO_COINCIDE);
        }

        usuario.registrarIngreso(datos);
        return repositorio.save(usuario);
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return repositorio.findAll();
    }

    @Transactional(readOnly = true)
    public Usuario buscar(UUID id) {
        return repositorio.findById(id).orElseThrow(UsuarioNotFoundException::new);
    }

    @Transactional(readOnly = true)
    public Usuario buscarActivo(UUID id) {
        Usuario usuario = buscar(id);
        if (!usuario.isActivo()) throw new UsuarioDeshabilitadoException();
        return usuario;
    }

    @Transactional
    public Usuario crear(UsuarioRequestDTO dto) {
        String email = Usuario.normalizarEmail(dto.email());
        if (repositorio.existsByEmail(email)) throw new UsuarioYaExistenteException(email);
        return repositorio.save(new Usuario(email, dto.nombre(), dto.roles(), dto.referenciaId()));
    }

    /** Para la precarga: crea el usuario sólo si no existe. Devuelve true si lo creó. */
    @Transactional
    public boolean crearSiNoExiste(String email, String nombre, Set<Rol> roles) {
        String normalizado = Usuario.normalizarEmail(email);
        if (repositorio.existsByEmail(normalizado)) return false;
        repositorio.save(new Usuario(normalizado, nombre, roles, null));
        return true;
    }

    @Transactional
    public Usuario actualizar(UUID id, UsuarioRequestDTO dto) {
        Usuario usuario = buscar(id);
        String email = Usuario.normalizarEmail(dto.email());
        repositorio.findByEmail(email)
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> { throw new UsuarioYaExistenteException(email); });
        usuario.actualizar(email, dto.nombre(), dto.roles(), dto.referenciaId());
        return repositorio.save(usuario);
    }

    @Transactional
    public void habilitar(UUID id) {
        Usuario usuario = buscar(id);
        usuario.habilitar();
        repositorio.save(usuario);
    }

    @Transactional
    public void deshabilitar(UUID id) {
        Usuario usuario = buscar(id);
        usuario.deshabilitar();
        repositorio.save(usuario);
    }

    @Transactional
    public void desvincularKeycloak(UUID id) {
        Usuario usuario = buscar(id);
        usuario.desvincularKeycloak();
        repositorio.save(usuario);
    }
}
