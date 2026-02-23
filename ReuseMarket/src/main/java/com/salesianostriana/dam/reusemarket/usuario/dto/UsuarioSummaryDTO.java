package com.salesianostriana.dam.reusemarket.usuario.dto;

import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;

public record UsuarioSummaryDTO(
        String nombre,
        String fotoPerfil,
        double reputacionMedia,
        String descripcion
) {

    public static UsuarioSummaryDTO of(Usuario usuario) {
        return new UsuarioSummaryDTO(
                usuario.getNombre(),
                usuario.getFotoPerfil(),
                usuario.getReputacionMedia(),
                usuario.getDescripcion()
        );
    }

}
