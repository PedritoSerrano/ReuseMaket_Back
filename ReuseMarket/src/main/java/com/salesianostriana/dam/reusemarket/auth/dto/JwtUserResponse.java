package com.salesianostriana.dam.reusemarket.auth.dto;

import lombok.Builder;

@Builder
public record JwtUserResponse(
        String username,
        String email,
        String token
) {
}
