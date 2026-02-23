package com.salesianostriana.dam.reusemarket.mensaje.dto;

import com.salesianostriana.dam.reusemarket.mensaje.model.Mensaje;
import java.time.LocalDateTime;
import java.util.UUID;

public record MensajeResponseDto(
        Long id,
        String contenido,
        LocalDateTime fechaEnvio,
        UUID idEmisor
) {
    public static MensajeResponseDto of(Mensaje m) {
        return new MensajeResponseDto(m.getId(), m.getContenido(), m.getFechaEnvio(), m.getEmisor().getId());
    }
}