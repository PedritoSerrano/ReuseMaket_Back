package com.salesianostriana.dam.reusemarket.categoria.dto;

import com.salesianostriana.dam.reusemarket.categoria.model.Categoria;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateCategoria(
        @Size(min = 3, max = 100, message = "La descripción debe tener entre 3 y 100 caracteres")
        String nombre,
        @Size(min = 1, max = 500, message = "La descripción debe tener entre 1 y 500 caracteres")
        String descripcion
) {

    public Categoria toEntity(CreateCategoria categoria){
       return Categoria.builder()
                .nombre(categoria.nombre)
                .descripcion(categoria.descripcion)
                .build();
    }
}
