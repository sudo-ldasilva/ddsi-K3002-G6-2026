package com.ddsi.autenticacion.controller;

import com.ddsi.autenticacion.dto.UsuarioRequestDTO;
import com.ddsi.autenticacion.dto.UsuarioResponseDTO;
import com.ddsi.autenticacion.service.GestorUsuarios;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/** Alta y gestión de usuarios habilitados. Requiere un token con rol ADMIN. */
@RestController
@RequestMapping("/api/admin/usuarios")
public class UsuarioAdminController {

    private final GestorUsuarios gestorUsuarios;

    public UsuarioAdminController(GestorUsuarios gestorUsuarios) {
        this.gestorUsuarios = gestorUsuarios;
    }

    @GetMapping
    public List<UsuarioResponseDTO> listar() {
        return gestorUsuarios.listar().stream().map(UsuarioResponseDTO::desde).toList();
    }

    @GetMapping("/{id}")
    public UsuarioResponseDTO obtener(@PathVariable UUID id) {
        return UsuarioResponseDTO.desde(gestorUsuarios.buscar(id));
    }

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> crear(@Valid @RequestBody UsuarioRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioResponseDTO.desde(gestorUsuarios.crear(dto)));
    }

    @PutMapping("/{id}")
    public UsuarioResponseDTO actualizar(@PathVariable UUID id, @Valid @RequestBody UsuarioRequestDTO dto) {
        return UsuarioResponseDTO.desde(gestorUsuarios.actualizar(id, dto));
    }

    /** Baja lógica: el usuario deja de poder ingresar y de renovar tokens. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deshabilitar(@PathVariable UUID id) {
        gestorUsuarios.deshabilitar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/habilitar")
    public ResponseEntity<Void> habilitar(@PathVariable UUID id) {
        gestorUsuarios.habilitar(id);
        return ResponseEntity.noContent().build();
    }

    /** Si el usuario recreó su cuenta en Keycloak, permite vincular la nueva en el próximo ingreso. */
    @DeleteMapping("/{id}/vinculo-keycloak")
    public ResponseEntity<Void> desvincularKeycloak(@PathVariable UUID id) {
        gestorUsuarios.desvincularKeycloak(id);
        return ResponseEntity.noContent().build();
    }
}
