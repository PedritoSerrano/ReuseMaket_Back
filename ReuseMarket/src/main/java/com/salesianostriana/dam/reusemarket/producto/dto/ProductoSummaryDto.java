package com.salesianostriana.dam.reusemarket.producto.dto;

import com.salesianostriana.dam.reusemarket.producto.model.Producto;

import java.util.List;
import java.util.Set;

public record ProductoSummaryDto(
        Long id,
        String titulo,
        double precio,
        String condicion,
        String nombreUsuario,
        Set<String> fotos
) {

    public static ProductoSummaryDto of(Producto producto) {
        return new ProductoSummaryDto(
                producto.getId(),
                producto.getTitulo(),
                producto.getPrecio(),
                producto.getCondicion().name(),
                producto.getUsuario() != null
                        ? producto.getUsuario().getNombre()
                        : "No tiene usuario",
                producto.getFotos()
        );
    }

}
