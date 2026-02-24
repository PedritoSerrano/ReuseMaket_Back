package com.salesianostriana.dam.reusemarket.usuario.controller;

import com.salesianostriana.dam.reusemarket.usuario.dto.UsuarioAdminDto;
import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;
import com.salesianostriana.dam.reusemarket.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/usuarios")
@RequiredArgsConstructor
public class AdminController {

    private final UsuarioRepository usuarioRepository;

    @GetMapping
    public ResponseEntity<List<UsuarioAdminDto>> listarUsuarios() {
        List<UsuarioAdminDto> usuariosDto = usuarioRepository.findAll().stream()
                .map(UsuarioAdminDto::of)
                .collect(Collectors.toList());

        return ResponseEntity.ok(usuariosDto);
    }

    @PatchMapping("/{id}/bloquear")
    public ResponseEntity<?> toggleBloqueoUsuario(@PathVariable UUID id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        usuario.setActivo(!usuario.isActivo());
        usuarioRepository.save(usuario);

        return ResponseEntity.ok().build();
    }
}