package com.salesianostriana.dam.reusemarket.usuario.dto;

import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;

public record UsuarioSummaryDTO(
        String fotoPerfil,
        String nombre,
        double reputacionMedia,
        String descripcion
) {

    public static UsuarioSummaryDTO of(Usuario usuario) {
        return new UsuarioSummaryDTO(
                usuario.getFotoPerfil(),
                usuario.getNombre(),
                usuario.getReputacionMedia(),
                usuario.getDescripcion()
        );
    }

}
