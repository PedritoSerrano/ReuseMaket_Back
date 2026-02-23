package com.salesianostriana.dam.reusemarket.mensaje.dto;

import jakarta.validation.constraints.NotBlank;

public record MensajeRequestDto(
        @NotBlank(message = "El mensaje no puede estar vacío")
        String contenido
) {}