package com.salesianostriana.dam.reusemarket.usuario.controller;

import com.salesianostriana.dam.reusemarket.producto.dto.ProductoSummaryDto;
import com.salesianostriana.dam.reusemarket.usuario.dto.UsuarioResponse;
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
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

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
    @PostMapping("/favoritos/añadir/{id:[0-9]+}")
    public ResponseEntity<UsuarioResponse> agregarFavorito(
            @Parameter(hidden = true) @AuthenticationPrincipal Usuario usuario,
            @Parameter(description = "ID del producto a añadir a favoritos", required = true, example = "1")
            @PathVariable("id") Long idProducto) throws BadRequestException {
        return ResponseEntity.ok(UsuarioResponse.of(usuarioService.agregarFavorito(usuario, idProducto)));
    }

    @Operation(
        summary = "Eliminar producto de favoritos",
        description = "Permite al usuario autenticado eliminar un producto de su lista de favoritos. " +
                      "El producto debe existir y estar actualmente en la lista de favoritos del usuario."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Producto eliminado exitosamente de favoritos",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = UsuarioResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Solicitud incorrecta - El producto no existe o no está en favoritos",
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
    @PostMapping("/favoritos/eliminar/{id:[0-9]+}")
    public ResponseEntity<UsuarioResponse> eliminarFavorito(
            @Parameter(hidden = true) @AuthenticationPrincipal Usuario usuario,
            @Parameter(description = "ID del producto a eliminar de favoritos", required = true, example = "1")
            @PathVariable("id") Long idProducto) throws BadRequestException {
        return ResponseEntity.ok(UsuarioResponse.of(usuarioService.eliminarFavorito(usuario, idProducto)));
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

}
