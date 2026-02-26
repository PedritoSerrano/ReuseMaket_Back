package com.salesianostriana.dam.reusemarket.producto.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.salesianostriana.dam.reusemarket.producto.model.Producto;
import com.salesianostriana.dam.reusemarket.producto.model.enums.Condicion;
import com.salesianostriana.dam.reusemarket.producto.model.enums.EstadoAnuncio;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

public record ProductoResponseDto(
        Long id,
        String titulo,
        Double precio,
        Condicion condicion,
        EstadoAnuncio estadoAnuncio,
        Set<String> fotos,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm")
        LocalDateTime fechaPublicacion,
        Long categoriaId,
        String nombreCategoria,
        UUID vendedorId,
        String nombreVendedor
) {
    public static ProductoResponseDto of (Producto p){
                return new ProductoResponseDto(
                        p.getId(),
                        p.getTitulo(), p.getPrecio(),
                        p.getCondicion(),
                        p.getEstadoAnuncio(),
                        p.getFotos(),
                        p.getFechaPublicacion(),
                        p.getCategoria() != null ? p.getCategoria().getId() : null,
                        p.getCategoria() != null ? p.getCategoria().getNombre() : "Sin categoria",
                        p.getUsuario().getId(),
                        p.getUsuario().getNombre()
                );

    }

}
