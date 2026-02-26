package com.salesianostriana.dam.reusemarket.security.auth.dto;

import com.salesianostriana.dam.reusemarket.usuario.model.UsuarioRole;
import lombok.Builder;

import java.util.Set;

@Builder
public record JwtUserResponse(
        String username,
        String email,
        String token,
        Set<UsuarioRole> roles
) {
}
