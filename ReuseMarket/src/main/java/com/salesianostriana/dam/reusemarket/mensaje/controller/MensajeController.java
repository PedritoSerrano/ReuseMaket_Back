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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Mensaje", description = "Controller de los mensajes")
@RestController
@RequestMapping("/api/v1/mensajes")
@RequiredArgsConstructor
public class MensajeController {

    private final MensajeService mensajeService;

    @GetMapping("/chat/{idChat}")
    @Operation(summary = "Devuelve todos los mensajes de un chat")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de mensajes del chat",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = MensajeResponseDto.class)),
                            examples = @ExampleObject(
                                    value = """
                                            [
                                                {
                                                    "id": 1,
                                                    "contenido": "Hola, ¿sigues interesado?",
                                                    "fecha": "2023-10-01T12:34:56",
                                                    "emisor": { "id": 2, "nombre": "usuario1" }
                                                }
                                            ]
                                            """
                            )
                    )
            ),
            @ApiResponse(responseCode = "404", description = "No se encontraron mensajes para ese chat")
    })
    public ResponseEntity<List<MensajeResponseDto>> obtenerMensajesDeChat(
            @PathVariable Long idChat) {
        return ResponseEntity.ok(mensajeService.obtenerMensajesPorChat(idChat));
    }

    @PostMapping("/chat/{idChat}")
    @Operation(summary = "Envía un mensaje a un chat")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Mensaje enviado correctamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = MensajeResponseDto.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "id": 10,
                                                "contenido": "Gracias, me interesa",
                                                "fecha": "2023-10-01T12:35:00",
                                                "emisor": { "id": 3, "nombre": "usuario2" }
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Datos del mensaje incorrectos")
    })
    public ResponseEntity<MensajeResponseDto> responderEnChat(
            @PathVariable Long idChat,
            @Valid @RequestBody MensajeRequestDto dto,
            @AuthenticationPrincipal Usuario emisor) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mensajeService.enviarMensajeAChat(idChat, dto, emisor));
    }
}