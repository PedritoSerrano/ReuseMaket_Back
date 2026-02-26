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

// Imports de OpenAPI/Swagger (estilo CategoriaController)
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Chat", description = "Controller de los chats")
@RestController
@RequestMapping("/api/v1/chats")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @GetMapping
    @Operation(summary = "Devuelve la bandeja de entrada (chats) del usuario autenticado")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de chats del usuario",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = ChatResponseDto.class)),
                            examples = @ExampleObject(
                                    value = """
                                            [
                                              {
                                                "id": 5,
                                                "productoId": 12,
                                                "ultimoMensaje": "Perfecto, quedamos así",
                                                "fechaUltimoMensaje": "2023-10-01T12:40:00",
                                                "otrosParticipantes": [ { "id": 3, "nombre": "usuario2" } ]
                                              }
                                            ]
                                            """
                            )
                    )
            ),
            @ApiResponse(responseCode = "404", description = "No se han encontrado chats para el usuario")
    })
    public ResponseEntity<List<ChatResponseDto>> misChats(
            @AuthenticationPrincipal Usuario usuarioAutenticado) {
        return ResponseEntity.ok(chatService.obtenerBandejaDeEntrada(usuarioAutenticado));
    }

    @PostMapping("/producto/{idProducto}")
    @Operation(summary = "Inicia un chat para un producto (o devuelve el existente)")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Chat creado o existente devuelto correctamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ChatResponseDto.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                              "id": 5,
                                              "productoId": 12,
                                              "ultimoMensaje": null,
                                              "fechaUltimoMensaje": null,
                                              "otrosParticipantes": [ { "id": 3, "nombre": "usuario2" } ]
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(responseCode = "400", description = "La petición es inválida (por ejemplo, producto no existe o usuario no autorizado)")
    })
    public ResponseEntity<ChatResponseDto> iniciarChat(
            @PathVariable Long idProducto,
            @AuthenticationPrincipal Usuario usuarioAutenticado) throws BadRequestException {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(chatService.crearOObtenerChat(idProducto, usuarioAutenticado));
    }
}