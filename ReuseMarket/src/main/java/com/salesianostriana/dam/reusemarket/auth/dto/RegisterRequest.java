package com.salesianostriana.dam.reusemarket.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "El nombre de usuario es obligatorio")
        String username,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
        String password,

        @NotBlank(message = "El email es obligatorio")
        @NotBlank(message = "Debes confirmar la contraseña")
        String verifyPassword,

        @Email(message = "El formato del email no es válido")
        String email,

        String nombre,
        String apellidos,
        String avatar
) {
}
