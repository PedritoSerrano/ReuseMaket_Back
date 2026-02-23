package com.salesianostriana.dam.reusemarket.mensaje.dto;

import com.salesianostriana.dam.reusemarket.mensaje.model.Mensaje;
import com.salesianostriana.dam.reusemarket.producto.model.Producto;

import java.time.LocalDateTime;
import java.util.List;

public record MensajeResponseDto(
        Long id,
        String contenido,
        LocalDateTime fechaEnvio
) {

    public static MensajeResponseDto of(Mensaje m){
        return new MensajeResponseDto(
                m.getId(),
                m.getContenido(),
                m.getFechaEnvio()
        );
    }

    public static List<MensajeResponseDto> of(List<Mensaje> mensajes){
        return mensajes.stream()
                .map(MensajeResponseDto::of)
                .toList();
    }
}
