package com.salesianostriana.dam.reusemarket.usuario.dto;

import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;
import java.util.UUID;

public record UsuarioAdminDto(
        UUID id,
        String username,
        String email,
        boolean activo
) {
    public static UsuarioAdminDto of(Usuario usuario) {
        return new UsuarioAdminDto(
                usuario.getId(),
                usuario.getUsername(),
                usuario.getEmail(),
                usuario.isActivo()
        );
    }
}