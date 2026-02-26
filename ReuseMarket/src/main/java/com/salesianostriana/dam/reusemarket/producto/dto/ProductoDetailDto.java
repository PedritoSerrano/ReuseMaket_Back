package com.salesianostriana.dam.reusemarket.producto.dto;

import com.salesianostriana.dam.reusemarket.producto.model.Producto;
import com.salesianostriana.dam.reusemarket.producto.model.enums.Condicion;
import com.salesianostriana.dam.reusemarket.producto.model.enums.EstadoAnuncio;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

public record ProductoDetailDto(
        Long id,
        String titulo,
        double precio,
        Set<String> fotos,
        LocalDateTime fechaPublicacion,
        Condicion condicion,
        EstadoAnuncio estadoAnuncio,
        String username,
        String categoriaNombre
) {

    public static ProductoDetailDto of(Producto producto) {
        return new ProductoDetailDto(
                producto.getId(),
                producto.getTitulo(),
                producto.getPrecio(),
                producto.getFotos(),
                producto.getFechaPublicacion(),
                producto.getCondicion(),
                producto.getEstadoAnuncio(),
                producto.getUsuario() != null ?
                        producto.getUsuario().getNombre() : "Sin nombre",
                producto.getCategoria() != null ?
                        producto.getCategoria().getNombre()
                        : "No tiene categoría"
        );
    }
}
