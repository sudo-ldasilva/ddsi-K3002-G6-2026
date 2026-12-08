package com.ddsi.autenticacion.controller;

import com.ddsi.autenticacion.dto.CambioRolDTO;
import com.ddsi.autenticacion.dto.ReferenciaUsuarioDTO;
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
        return gestorUsuarios.listar();
    }

    @GetMapping("/{id}")
    public UsuarioResponseDTO obtener(@PathVariable UUID id) {
        return gestorUsuarios.buscar(id);
    }

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> crear(@Valid @RequestBody UsuarioRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(gestorUsuarios.crear(dto));
    }

    @PutMapping("/{id}/rol")
    public UsuarioResponseDTO cambiarRol(@PathVariable UUID id, @Valid @RequestBody CambioRolDTO dto) {
        return gestorUsuarios.cambiarRol(id, dto.rol());
    }

    @PutMapping("/{id}/referencia")
    public UsuarioResponseDTO actualizarReferencia(@PathVariable UUID id, @Valid @RequestBody ReferenciaUsuarioDTO dto) {
        return gestorUsuarios.actualizarReferencia(id, dto.referenciaId());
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
}
