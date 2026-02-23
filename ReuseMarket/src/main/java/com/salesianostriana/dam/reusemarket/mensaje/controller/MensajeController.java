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

@RestController
@RequestMapping("/api/v1/mensajes")
@RequiredArgsConstructor
public class MensajeController {

    private final MensajeService mensajeService;

    @GetMapping("/chat/{idChat}")
    public ResponseEntity<List<MensajeResponseDto>> obtenerMensajesDeChat(
            @PathVariable Long idChat) {
        return ResponseEntity.ok(mensajeService.obtenerMensajesPorChat(idChat));
    }

    @PostMapping("/chat/{idChat}")
    public ResponseEntity<MensajeResponseDto> responderEnChat(
            @PathVariable Long idChat,
            @Valid @RequestBody MensajeRequestDto dto,
            @AuthenticationPrincipal Usuario emisor) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mensajeService.enviarMensajeAChat(idChat, dto, emisor));
    }
}