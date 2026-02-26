package com.salesianostriana.dam.reusemarket.security.auth.controller;

import com.salesianostriana.dam.reusemarket.security.auth.dto.JwtUserResponse;
import com.salesianostriana.dam.reusemarket.security.auth.dto.LoginRequest;
import com.salesianostriana.dam.reusemarket.security.auth.dto.RegisterRequest;
import com.salesianostriana.dam.reusemarket.security.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "Autenticación", description = "Controller para el registro e inicio de sesión de usuarios")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Registra un nuevo usuario en el sistema")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Usuario registrado correctamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = JwtUserResponse.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
                                                "nombre": "Juan García",
                                                "email": "juan@example.com",
                                                "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Datos del registro incorrectos o incompletos", content = @Content),
            @ApiResponse(responseCode = "409", description = "El email o nombre de usuario ya está en uso", content = @Content)
    })
    public ResponseEntity<JwtUserResponse> register(
            @Parameter(description = "Datos del nuevo usuario en formato JSON", required = true)
            @RequestPart("nuevoUsuario") @Valid RegisterRequest request,
            @Parameter(description = "Imagen de perfil del usuario (opcional)")
            @RequestPart(value = "file", required = false) MultipartFile file) {
        JwtUserResponse response = authService.register(request, file);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    @Operation(summary = "Inicia sesión con las credenciales del usuario")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Inicio de sesión correcto",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = JwtUserResponse.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
                                                "nombre": "Juan García",
                                                "email": "juan@example.com",
                                                "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Datos de inicio de sesión incorrectos", content = @Content),
            @ApiResponse(responseCode = "401", description = "Credenciales inválidas", content = @Content)
    })
    public ResponseEntity<JwtUserResponse> login(
            @Parameter(description = "Credenciales del usuario", required = true)
            @Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
