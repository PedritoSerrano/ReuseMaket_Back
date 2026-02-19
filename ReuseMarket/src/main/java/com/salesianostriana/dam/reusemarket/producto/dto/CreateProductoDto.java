package com.salesianostriana.dam.reusemarket.producto.dto;

import com.salesianostriana.dam.reusemarket.producto.model.enums.Condicion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record CreateProductoDto(

        @NotBlank(message = "El título del anuncio no puede estar vacío")
        String titulo,

        @NotBlank(message = "Debes incluir una descripción para tu producto")
        String descripcion,

        @NotNull(message = "El precio es obligatorio")
        @Positive(message = "El precio debe ser mayor que 0")
        Double precio,

        @NotNull(message = "Debes indicar la condición (NUEVO, USADO...)")
        Condicion condicion,

        @NotNull(message = "El producto debe pertenecer a una categoría")
        Long categoriaId,

        @Size(max = 3, message = "No puedes subir más de 3 fotos por producto")
        Set<String> fotos

)
{}
