package com.salesianostriana.dam.reusemarket.producto.controller;

import com.salesianostriana.dam.reusemarket.producto.dto.ProductoResponseDto;
import com.salesianostriana.dam.reusemarket.producto.model.enums.EstadoAnuncio;
import com.salesianostriana.dam.reusemarket.producto.service.ProductoService;
import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/productos")
public class ProductoController {
    private final ProductoService productoService;

    @Operation(summary = "Cambia el estado de un anuncio",
            description = "Permite al propietario de un anuncio modificar su estado (DISPONIBLE, VENDIDO, PAUSADO).")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Estado del producto modificado correctamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ProductoResponseDto.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "id": 1,
                                                "titulo": "iPhone 13 Pro",
                                                "descripcion": "Teléfono en perfecto estado, siempre con funda.",
                                                "precio": 850.0,
                                                "condicion": "COMO_NUEVO",
                                                "estadoAnuncio": "VENDIDO",
                                                "fotos": [
                                                    "https://ejemplo.com/foto1.jpg",
                                                    "https://ejemplo.com/foto2.jpg"
                                                ],
                                                "fechaPublicacion": "15/02/2026 10:30",
                                                "categoriaId": 3,
                                                "nombreCategoria": "Electrónica",
                                                "vendedorId": 5,
                                                "nombreVendedor": "Juan Pérez"
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Acceso denegado. El usuario autenticado no es el creador del anuncio.",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "status": 403,
                                                "error": "Forbidden",
                                                "message": "Acceso Denegado: Solo el propietario puede cambiar el estado de este producto",
                                                "path": "/productos/1/estado"
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No se ha encontrado el producto con el ID especificado.",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "status": 404,
                                                "error": "Not Found",
                                                "message": "Error: Producto no encontrado con ID 1",
                                                "path": "/productos/1/estado"
                                            }
                                            """
                            )
                    )
            )
    })
    @PatchMapping ("/{id}/estado")
    public ResponseEntity<ProductoResponseDto>cambiarEstado (
            @PathVariable Long productoId,
            @RequestParam EstadoAnuncio estadoAnuncio,
            @AuthenticationPrincipal Usuario usuarioLogueado
            ){
        return ResponseEntity.ok(
                ProductoResponseDto.of(productoService.cambiarEstado(productoId,estadoAnuncio,usuarioLogueado))
        );
    }


}
