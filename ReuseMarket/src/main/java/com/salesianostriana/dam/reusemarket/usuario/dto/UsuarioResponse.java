package com.salesianostriana.dam.reusemarket.usuario.dto;

import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;

import java.time.LocalDate;

public record UsuarioResponse(
        String username,
        String nombre,
        String email,
        String fotoPerfil,
        double reputacionMedia,
        String descripcion,
        LocalDate fechaRegistro
) {

    public static UsuarioResponse of(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getUsername(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getFotoPerfil(),
                usuario.getReputacionMedia(),
                usuario.getDescripcion(),
                usuario.getFechaRegistro()
        );
    }

}
