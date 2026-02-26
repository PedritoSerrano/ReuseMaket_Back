package com.salesianostriana.dam.reusemarket.valoracion.controller;

import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;
import com.salesianostriana.dam.reusemarket.valoracion.dto.CreateValoracionDto;
import com.salesianostriana.dam.reusemarket.valoracion.dto.ValoracionResponseDto;
import com.salesianostriana.dam.reusemarket.valoracion.service.ValoracionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/valoraciones")
@RequiredArgsConstructor
public class ValoracionController {

    private final ValoracionService valoracionService;

    @PostMapping
    public ResponseEntity<ValoracionResponseDto> crearValoracion(
            @Valid @RequestBody CreateValoracionDto dto,
            @AuthenticationPrincipal Usuario usuarioLogueado) throws BadRequestException {

        ValoracionResponseDto valoracion = valoracionService.crearValoracion(dto, usuarioLogueado);

        return ResponseEntity.status(HttpStatus.CREATED).body(valoracion);
    }

    @GetMapping("/usuario")
    public ResponseEntity<List<ValoracionResponseDto>> obtenerPorUsuario(@AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(valoracionService.obtenerValoracionesPorUsuario(usuario));
    }

}
