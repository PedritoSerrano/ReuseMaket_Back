package com.salesianostriana.dam.reusemarket.valoracion.dto;

import com.salesianostriana.dam.reusemarket.valoracion.model.Valoracion;

import java.time.LocalDateTime;
import java.util.UUID;

public record ValoracionResponseDto(
        // Valoración
        Long id,
        int puntuacion,
        String comentario,
        LocalDateTime fecha,

        // Evaluador (autor de la valoración)
        UUID autorId,
        String autorUsername,
        String autorFotoUrl,

        // Producto
        Long productoId,
        String productoTitulo
) {
    public static ValoracionResponseDto of(Valoracion valoracion) {
        return new ValoracionResponseDto(
                valoracion.getId(),
                valoracion.getPuntuacion(),
                valoracion.getComentario(),
                valoracion.getFechaValoracion(),
                valoracion.getEvaluador().getId(),
                valoracion.getEvaluador().getUsername(),
                valoracion.getEvaluador().getFotoPerfil(),
                valoracion.getProducto().getId(),
                valoracion.getProducto().getTitulo()
        );
    }
}
