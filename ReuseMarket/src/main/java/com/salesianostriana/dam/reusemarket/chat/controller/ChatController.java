package com.salesianostriana.dam.reusemarket.chat.controller;

import com.salesianostriana.dam.reusemarket.chat.dto.ChatResponseDto;
import com.salesianostriana.dam.reusemarket.chat.service.ChatService;
import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/chats")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @GetMapping
    public ResponseEntity<List<ChatResponseDto>> misChats(
            @AuthenticationPrincipal Usuario usuarioAutenticado) {
        return ResponseEntity.ok(chatService.obtenerBandejaDeEntrada(usuarioAutenticado));
    }

    @PostMapping("/producto/{idProducto}")
    public ResponseEntity<ChatResponseDto> iniciarChat(
            @PathVariable Long idProducto,
            @AuthenticationPrincipal Usuario usuarioAutenticado) throws BadRequestException {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(chatService.crearOObtenerChat(idProducto, usuarioAutenticado));
    }
}