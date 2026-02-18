package com.salesianostriana.dam.reusemarket.producto.dto;

import com.salesianostriana.dam.reusemarket.producto.model.Producto;
import com.salesianostriana.dam.reusemarket.producto.model.enums.Condicion;
import com.salesianostriana.dam.reusemarket.producto.model.enums.EstadoAnuncio;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

public record ProductoDetailDto(
        String titulo,
        double precio,
        Set<String> fotos,
        LocalDateTime fechaPublicacion,
        Condicion condicion,
        EstadoAnuncio estadoAnuncio,
        UsuarioSimple usuario,
        CategoriaSimple categoria
) {

    public record UsuarioSimple(
            String nombre,
            LocalDate fechaRegistro
    ){}

    public record CategoriaSimple(
            String nombre
    ){}

    public static ProductoDetailDto of(Producto producto){
        return new ProductoDetailDto(
                producto.getTitulo(),
                producto.getPrecio(),
                producto.getFotos(),
                producto.getFechaPublicacion(),
                producto.getCondicion(),
                producto.getEstadoAnuncio(),
                producto.getUsuario() != null ? new UsuarioSimple(
                        producto.getUsuario().getNombre(),
                        producto.getUsuario().getFechaRegistro()) : null,
                producto.getCategoria() != null ? new CategoriaSimple(
                        producto.getCategoria().getNombre()
                ) : null
        );
    }
}
