package com.ddsi.autenticacion.domain;

import com.ddsi.autenticacion.errors.IngresoRechazadoException;
import com.ddsi.autenticacion.errors.UnprocessableEntityException;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Registro propio de usuarios habilitados. No hay autoregistro: los da de alta el admin
 * (o se precargan por configuración). Keycloak sólo prueba la identidad; quién entra
 * y con qué roles lo decide esta entidad.
 */
@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true, nullable = false, length = 100)
    private String email;

    @Column(length = 100)
    private String nombre;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "usuario_rol", joinColumns = @JoinColumn(name = "usuario_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "rol", length = 30)
    private Set<Rol> roles = EnumSet.noneOf(Rol.class);

    /** UUID del donante / entidad beneficiaria en el servicio de donaciones (opcional). */
    @Column
    private UUID referenciaId;

    /** "sub" de Keycloak. Se vincula en el primer ingreso y luego debe coincidir. */
    @Column(unique = true, length = 100)
    private String keycloakId;

    @Column(nullable = false)
    private boolean activo;

    @Column(nullable = false)
    private LocalDateTime creadoEn;

    @Column
    private LocalDateTime ultimoIngreso;

    protected Usuario() { }

    public Usuario(String email, String nombre, Set<Rol> roles, UUID referenciaId) {
        this.email = normalizarEmail(email);
        this.nombre = nombre;
        this.setRoles(roles);
        this.referenciaId = referenciaId;
        this.activo = true;
        this.creadoEn = LocalDateTime.now();
    }

    public static String normalizarEmail(String email) {
        if (email == null || email.isBlank()) throw new UnprocessableEntityException("El email es obligatorio");
        return email.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Compara lo que informó Keycloak contra este registro y, si corresponde, registra el ingreso.
     * El email ya coincide (se buscó por email); acá se valida el estado y el vínculo con Keycloak.
     */
    public void registrarIngreso(DatosIdentidadKeycloak datos) {
        if (!activo) {
            throw new IngresoRechazadoException(MotivoRechazo.USUARIO_DESHABILITADO);
        }
        if (keycloakId == null) {
            keycloakId = datos.keycloakId();
        } else if (!keycloakId.equals(datos.keycloakId())) {
            throw new IngresoRechazadoException(MotivoRechazo.IDENTIDAD_NO_COINCIDE);
        }
        if ((nombre == null || nombre.isBlank()) && datos.nombre() != null) {
            nombre = datos.nombre();
        }
        ultimoIngreso = LocalDateTime.now();
    }

    public void actualizar(String email, String nombre, Set<Rol> roles, UUID referenciaId) {
        String nuevoEmail = normalizarEmail(email);
        if (!nuevoEmail.equals(this.email)) {
            // Cambió el email: la cuenta de Keycloak vinculada ya no corresponde
            this.keycloakId = null;
        }
        this.email = nuevoEmail;
        this.nombre = nombre;
        this.setRoles(roles);
        this.referenciaId = referenciaId;
    }

    public void habilitar() {
        this.activo = true;
    }

    public void deshabilitar() {
        this.activo = false;
    }

    /** Permite que vuelva a vincularse con otra cuenta de Keycloak en el próximo ingreso. */
    public void desvincularKeycloak() {
        this.keycloakId = null;
    }

    private void setRoles(Set<Rol> roles) {
        if (roles == null || roles.isEmpty()) throw new UnprocessableEntityException("El usuario necesita al menos un rol");
        this.roles = EnumSet.copyOf(roles);
    }

    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getNombre() {
        return nombre;
    }

    public Set<Rol> getRoles() {
        return Set.copyOf(roles);
    }

    public UUID getReferenciaId() {
        return referenciaId;
    }

    public String getKeycloakId() {
        return keycloakId;
    }

    public boolean isActivo() {
        return activo;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public LocalDateTime getUltimoIngreso() {
        return ultimoIngreso;
    }
}
