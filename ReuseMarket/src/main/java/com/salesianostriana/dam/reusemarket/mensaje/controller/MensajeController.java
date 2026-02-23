package com.salesianostriana.dam.reusemarket.mensaje.controller;

import com.salesianostriana.dam.reusemarket.mensaje.dto.MensajeRequestDto;
import com.salesianostriana.dam.reusemarket.mensaje.dto.MensajeResponseDto;
import com.salesianostriana.dam.reusemarket.mensaje.service.MensajeService;
import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/mensajes")
@RequiredArgsConstructor
public class MensajeController {

    private final MensajeService mensajeService;

    @PostMapping("/crear")
    public ResponseEntity<MensajeResponseDto> crearMensaje(
            @Valid @RequestBody MensajeRequestDto mensajeRequestDto,
            @AuthenticationPrincipal Usuario usuarioAutenticado) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(MensajeResponseDto.of(mensajeService.crearMensaje(mensajeRequestDto, usuarioAutenticado)));
    }

    @GetMapping("/producto/{idProducto}/conversacion/{idOtroUsuario}")
    public ResponseEntity<List<MensajeResponseDto>> listarMensajes(
            @PathVariable Long idProducto,
            @PathVariable UUID idOtroUsuario,
            @AuthenticationPrincipal Usuario usuarioAutenticado) {

        return ResponseEntity.ok(
                MensajeResponseDto.of(
                        mensajeService.obtenerConversacion(idProducto, usuarioAutenticado, idOtroUsuario)
                )
        );
    }
}