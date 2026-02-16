package com.salesianostriana.dam.reusemarket.categoria.dto;

import com.salesianostriana.dam.reusemarket.categoria.model.Categoria;
import com.salesianostriana.dam.reusemarket.categoria.validaciones.NombreYaExitente;
import jakarta.validation.constraints.Size;

public record CategoriaRequestDto(
        @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
        @NombreYaExitente
        String nombre,
        @Size(min = 1, max = 500, message = "La descripción debe tener entre 1 y 500 caracteres")
        String descripcion
) {

    public static Categoria toEntity(CategoriaRequestDto categoria){
       return Categoria.builder()
                .nombre(categoria.nombre)
                .descripcion(categoria.descripcion)
                .build();
    }
}
