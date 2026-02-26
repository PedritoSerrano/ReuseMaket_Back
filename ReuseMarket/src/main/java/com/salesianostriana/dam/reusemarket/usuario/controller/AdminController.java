package com.salesianostriana.dam.reusemarket.usuario.controller;

import com.salesianostriana.dam.reusemarket.usuario.dto.UsuarioAdminDto;
import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;
import com.salesianostriana.dam.reusemarket.usuario.repository.UsuarioRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Tag(name = "Admin - Usuarios", description = "Controller de administración de usuarios")
@RestController
@RequestMapping("/admin/usuarios")
@RequiredArgsConstructor
public class AdminController {

    private final UsuarioRepository usuarioRepository;

    @GetMapping
    @Operation(summary = "Devuelve todos los usuarios del sistema")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de usuarios obtenida correctamente",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = UsuarioAdminDto.class)),
                            examples = @ExampleObject(
                                    value = """
                                            [
                                                {
                                                    "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
                                                    "nombre": "Juan García",
                                                    "email": "juan@example.com",
                                                    "activo": true,
                                                    "rol": "USER"
                                                },
                                                {
                                                    "id": "7ab12c34-1234-4321-a1b2-3c4d5e6f7a8b",
                                                    "nombre": "María López",
                                                    "email": "maria@example.com",
                                                    "activo": false,
                                                    "rol": "USER"
                                                }
                                            ]
                                            """
                            )
                    )
            ),
            @ApiResponse(responseCode = "403", description = "Acceso denegado. Se requiere rol de administrador", content = @Content)
    })
    public ResponseEntity<List<UsuarioAdminDto>> listarUsuarios() {
        List<UsuarioAdminDto> usuariosDto = usuarioRepository.findAll().stream()
                .map(UsuarioAdminDto::of)
                .collect(Collectors.toList());

        return ResponseEntity.ok(usuariosDto);
    }

    @PatchMapping("/{id}/bloquear")
    @Operation(summary = "Bloquea o desbloquea un usuario por su ID")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Estado del usuario actualizado correctamente",
                    content = @Content
            ),
            @ApiResponse(responseCode = "404", description = "No se ha encontrado el usuario con ese ID", content = @Content),
            @ApiResponse(responseCode = "403", description = "Acceso denegado. Se requiere rol de administrador", content = @Content)
    })
    public ResponseEntity<?> toggleBloqueoUsuario(
            @Parameter(description = "UUID del usuario a bloquear/desbloquear", required = true)
            @PathVariable UUID id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        usuario.setActivo(!usuario.isActivo());
        usuarioRepository.save(usuario);

        return ResponseEntity.ok().build();
    }
}