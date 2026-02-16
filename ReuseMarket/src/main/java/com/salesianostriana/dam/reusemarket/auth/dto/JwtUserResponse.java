package com.salesianostriana.dam.reusemarket.auth.dto;

public record JwtUserResponse(
        String username,
        String email,
        String avatar,
        String token
) {
}
