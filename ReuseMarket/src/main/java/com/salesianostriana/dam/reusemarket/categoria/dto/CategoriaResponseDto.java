package com.salesianostriana.dam.reusemarket.categoria.dto;

import com.salesianostriana.dam.reusemarket.categoria.model.Categoria;

public record CategoriaResponseDto(
        String nombre,
        String descripcion
) {
    public static CategoriaResponseDto of(Categoria categoria){
        return new CategoriaResponseDto(
                categoria.getNombre(),
                categoria.getDescripcion()
        );
    }
}
