package com.salesianostriana.dam.reusemarket.producto.dto;

import com.salesianostriana.dam.reusemarket.producto.model.Producto;
import com.salesianostriana.dam.reusemarket.producto.model.enums.Condicion;
import com.salesianostriana.dam.reusemarket.producto.model.enums.EstadoAnuncio;

public record ProductoFiltroDto(
        Condicion condicion,
        EstadoAnuncio estadoAnuncio,
        Double precioMin,
        Double precioMax,
        Long idCategoria
) {
}
