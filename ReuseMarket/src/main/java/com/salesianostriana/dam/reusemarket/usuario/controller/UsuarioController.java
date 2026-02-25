package com.salesianostriana.dam.reusemarket.usuario.controller;

import com.salesianostriana.dam.reusemarket.producto.dto.ProductoSummaryDto;
import com.salesianostriana.dam.reusemarket.usuario.dto.UsuarioResponse;
import com.salesianostriana.dam.reusemarket.usuario.dto.UsuarioSummaryDTO;
import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;
import com.salesianostriana.dam.reusemarket.usuario.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "API para la gestión de usuarios y sus productos favoritos")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @Operation(
        summary = "Añadir producto a favoritos",
        description = "Permite al usuario autenticado añadir un producto a su lista de favoritos. " +
                      "El producto debe existir y no estar ya en la lista de favoritos del usuario."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Producto añadido exitosamente a favoritos",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = UsuarioResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Solicitud incorrecta - El producto no existe o ya está en favoritos",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "401",
            description = "No autorizado - Usuario no autenticado",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Producto no encontrado",
            content = @Content
        )
    })
    @PostMapping("/favoritos/añadir-eliminar/{id:[0-9]+}")
    public ResponseEntity<UsuarioResponse> agregarFavorito(
            @Parameter(hidden = true) @AuthenticationPrincipal Usuario usuario,
            @Parameter(description = "ID del producto a añadir a favoritos", required = true, example = "1")
            @PathVariable("id") Long idProducto) throws BadRequestException {
        return ResponseEntity.ok(UsuarioResponse.of(usuarioService.agregarOEliminarFavorito(usuario, idProducto)));
    }

    @Operation(
        summary = "Obtener productos favoritos",
        description = "Retorna una lista paginada de todos los productos marcados como favoritos por el usuario autenticado. " +
                      "Los productos se devuelven en formato resumido (ProductoSummaryDto)."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Lista de productos favoritos obtenida exitosamente",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Page.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "No autorizado - Usuario no autenticado",
            content = @Content
        )
    })
    @GetMapping("/favoritos")
    public Page<ProductoSummaryDto> obtenerProductosFavoritos(
            @Parameter(description = "Parámetros de paginación (page, size, sort)", example = "page=0&size=10&sort=id,desc")
            @PageableDefault Pageable pageable,
            @Parameter(hidden = true) @AuthenticationPrincipal Usuario usuario) {
        return usuarioService.obtenerFavoritos(pageable, usuario).map(ProductoSummaryDto::of);
    }

    @Operation(
        summary = "Obtener mi perfil",
        description = "Devuelve la información del perfil del usuario autenticado actualmente."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Perfil del usuario obtenido exitosamente",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = UsuarioSummaryDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "No autorizado - Usuario no autenticado",
            content = @Content
        )
    })
    @GetMapping
    public ResponseEntity<UsuarioSummaryDTO> obtenerMiPerfilUsuario(@Parameter(hidden = true) @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(UsuarioSummaryDTO.of(usuarioService.obtenerUsuario(usuario.getId())));
    }

    @Operation(
        summary = "Obtener perfil de un usuario por ID",
        description = "Devuelve la información del perfil de cualquier usuario a partir de su UUID."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Perfil del usuario obtenido exitosamente",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = UsuarioSummaryDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Usuario no encontrado con el ID proporcionado",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "401",
            description = "No autorizado - Usuario no autenticado",
            content = @Content
        )
    })
    @GetMapping("/cuenta")
    public ResponseEntity<UsuarioSummaryDTO> obtenerMiPerfilUsuario(
            @Parameter(description = "UUID del usuario a consultar", required = true, example = "9008ecda-d124-4796-a04b-70c4cd596a3b")
            UUID id) {
        return ResponseEntity.ok(UsuarioSummaryDTO.of(usuarioService.obtenerUsuario(id)));
    }

}
