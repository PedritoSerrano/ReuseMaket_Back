package com.salesianostriana.dam.reusemarket.valoracion.controller;

import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;
import com.salesianostriana.dam.reusemarket.valoracion.dto.CreateValoracionDto;
import com.salesianostriana.dam.reusemarket.valoracion.dto.ValoracionResponseDto;
import com.salesianostriana.dam.reusemarket.valoracion.service.ValoracionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

<<<<<<< HEAD
@Tag(name = "Valoraciones", description = "Controller de las valoraciones de usuarios")
=======
@Tag(name = "Valoracion", description = "Controller de las valoraciones de productos")
>>>>>>> a2eac1c4139df0bbfcc73263fc687d52c798026c
@RestController
@RequestMapping("/api/v1/valoraciones")
@RequiredArgsConstructor
public class ValoracionController {

    private final ValoracionService valoracionService;

    @PostMapping
    @Operation(summary = "Crea una nueva valoración sobre un producto")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Valoración creada correctamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ValoracionResponseDto.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "id": 1,
                                                "puntuacion": 4,
                                                "comentario": "Muy buen producto, llegó en perfecto estado",
                                                "fecha": "2026-02-26T10:30:00",
                                                "autorId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
                                                "autorUsername": "pedro",
                                                "autorFotoUrl": "pedro.jpg",
                                                "productoId": 10,
                                                "productoTitulo": "Bicicleta de montaña"
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Datos de la valoración incorrectos o el usuario ya valoró este producto"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    })
    public ResponseEntity<ValoracionResponseDto> crearValoracion(
            @Valid @RequestBody CreateValoracionDto dto,
            @AuthenticationPrincipal Usuario usuarioLogueado) throws BadRequestException {

        ValoracionResponseDto valoracion = valoracionService.crearValoracion(dto, usuarioLogueado);

        return ResponseEntity.status(HttpStatus.CREATED).body(valoracion);
    }

    @GetMapping("/usuario")
    @Operation(summary = "Devuelve todas las valoraciones recibidas por el usuario autenticado")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de valoraciones del usuario",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = ValoracionResponseDto.class)),
                            examples = @ExampleObject(
                                    value = """
                                            [
                                                {
                                                    "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
                                                    "puntuacion": 5,
                                                    "comentario": "Vendedor excelente, muy rápido y honesto.",
                                                    "autor": "Juan García",
                                                    "valorado": "María López"
                                                },
                                                {
                                                    "id": "7ab12c34-1234-4321-a1b2-3c4d5e6f7a8b",
                                                    "puntuacion": 4,
                                                    "comentario": "Buen trato, producto en buen estado.",
                                                    "autor": "Carlos Ruiz",
                                                    "valorado": "María López"
                                                }
                                            ]
                                            """
                            )
                    )
            ),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    public ResponseEntity<List<ValoracionResponseDto>> obtenerPorUsuario(@AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(valoracionService.obtenerValoracionesPorUsuario(usuario));
    }

}
