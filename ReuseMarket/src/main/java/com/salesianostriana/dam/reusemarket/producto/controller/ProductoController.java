package com.salesianostriana.dam.reusemarket.producto.controller;

import com.salesianostriana.dam.reusemarket.producto.dto.CreateProductoDto;
import com.salesianostriana.dam.reusemarket.producto.dto.ProductoDetailDto;
import com.salesianostriana.dam.reusemarket.producto.dto.ProductoFiltroDto;
import com.salesianostriana.dam.reusemarket.producto.dto.ProductoResponseDto;
import com.salesianostriana.dam.reusemarket.producto.model.Producto;
import com.salesianostriana.dam.reusemarket.producto.model.enums.Condicion;
import com.salesianostriana.dam.reusemarket.producto.model.enums.EstadoAnuncio;
import com.salesianostriana.dam.reusemarket.producto.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Tag(name = "Producto", description = "Controller de los productos del marketplace")
@RestController
@RequestMapping("/api/v1/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;

    // Crear producto
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Crear un nuevo producto", description = "Crea un producto asociado al usuario autenticado.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Producto creado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o categoría no encontrada")
    })
    public ResponseEntity<ProductoDetailDto> crearProducto(
            @Valid @RequestPart("nuevoProducto") CreateProductoDto cmd,
            @RequestPart(value = "files", required = false) List<MultipartFile> files,
            @AuthenticationPrincipal Usuario usuarioLogueado) throws BadRequestException {

        Producto nuevoProducto = productoService.crearProducto(cmd, files, usuarioLogueado);
        return ResponseEntity.status(HttpStatus.CREATED).body(ProductoDetailDto.of(nuevoProducto));
    }

    // Actualizar producto
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Editar un producto", description = "Edita un producto existente. Solo el propietario puede hacerlo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto actualizado exitosamente"),
            @ApiResponse(responseCode = "403", description = "No tienes permiso para editar este producto"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    })
    public ResponseEntity<ProductoDetailDto> editarProducto(
            @PathVariable Long id,
            @Valid @RequestPart("nuevoProducto") CreateProductoDto cmd,
            @RequestPart(value = "files", required = false) List<MultipartFile> files,
            @AuthenticationPrincipal Usuario usuarioLogueado) throws BadRequestException {

        Producto productoActualizado = productoService.editarProducto(id, cmd, files, usuarioLogueado);
        return ResponseEntity.ok(ProductoDetailDto.of(productoActualizado));
    }

    // Eliminar producto
    @PreAuthorize("#usuarioLogueado.id == authentication.principal.id or hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un producto", description = "Elimina un producto existente. Solo el propietario puede borrarlo.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Producto eliminado con éxito"),
            @ApiResponse(responseCode = "403", description = "No tienes permiso para eliminar este producto"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    })
    public ResponseEntity<?> eliminarProducto(
            @PathVariable Long id,
            @AuthenticationPrincipal Usuario usuarioLogueado) throws BadRequestException{

        productoService.eliminarProducto(id, usuarioLogueado);
        return ResponseEntity.noContent().build();
    }

    // Cambiar estado del producto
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
    @PatchMapping("/{id}/estado")
    public ResponseEntity<ProductoResponseDto> cambiarEstado(
            @PathVariable("id") Long productoId,
            @RequestParam EstadoAnuncio estadoAnuncio,
            @AuthenticationPrincipal Usuario usuarioLogueado
    ) throws BadRequestException {
        return ResponseEntity.ok(
                ProductoResponseDto.of(productoService.cambiarEstado(productoId, estadoAnuncio, usuarioLogueado))
        );
    }

    // Comprar producto (cambiar estado a VENDIDO para poder valorarlo)
    @Operation(summary = "Comprar un producto", description = "Simula la compra de un producto cambiándolo a VENDIDO. El comprador no puede ser el dueño del producto.")
    @PostMapping("/{id}/comprar")
    public ResponseEntity<ProductoResponseDto> comprarProducto(
            @PathVariable("id") Long productoId,
            @AuthenticationPrincipal Usuario usuarioLogueado) throws BadRequestException {

        return ResponseEntity.ok(productoService.comprarProducto(productoId, usuarioLogueado));
    }

    // Filtrar productos
    @GetMapping("/filtrar")
    @Operation(summary = "Filtra productos por múltiples criterios",
            description = "Permite filtrar productos por categoría, condición, estado del anuncio y rango de precios. Todos los filtros son opcionales y se pueden combinar.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de productos filtrados obtenida correctamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Page.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "content": [
                                                    {
                                                        "titulo": "iPhone 13 Pro",
                                                        "precio": 850.00,
                                                        "fotos": ["https://ejemplo.com/foto1.jpg", "https://ejemplo.com/foto2.jpg"],
                                                        "fechaPublicacion": "2026-02-15T10:30:00",
                                                        "condicion": "COMO_NUEVO",
                                                        "estadoAnuncio": "ACTIVO",
                                                        "usuario": {
                                                            "nombre": "Juan Pérez",
                                                            "fechaRegistro": "2025-01-10"
                                                        },
                                                        "categoria": {
                                                            "nombre": "Electrónica"
                                                        }
                                                    },
                                                    {
                                                        "titulo": "Samsung Galaxy S21",
                                                        "precio": 650.00,
                                                        "fotos": ["https://ejemplo.com/foto3.jpg"],
                                                        "fechaPublicacion": "2026-02-14T15:20:00",
                                                        "condicion": "BUEN_ESTADO",
                                                        "estadoAnuncio": "ACTIVO",
                                                        "usuario": {
                                                            "nombre": "María García",
                                                            "fechaRegistro": "2025-02-05"
                                                        },
                                                        "categoria": {
                                                            "nombre": "Electrónica"
                                                        }
                                                    }
                                                ],
                                                "pageable": {
                                                    "pageNumber": 0,
                                                    "pageSize": 10,
                                                    "sort": {
                                                        "sorted": true,
                                                        "unsorted": false,
                                                        "empty": false
                                                    }
                                                },
                                                "totalElements": 2,
                                                "totalPages": 1,
                                                "last": true,
                                                "first": true,
                                                "numberOfElements": 2,
                                                "size": 10,
                                                "number": 0,
                                                "empty": false
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No se han encontrado productos que cumplan con los criterios de filtrado"
            )
    })
    public ResponseEntity<Page<ProductoResponseDto>> filtrarProducto(
            @PageableDefault(size = 10, page = 0, direction = Sort.Direction.ASC, sort = "precio") Pageable pageable,
            @RequestParam(required = false) Long idCategoria,
            @RequestParam(required = false) Condicion condicion,
            @RequestParam(required = false) EstadoAnuncio estadoAnuncio,
            @RequestParam(required = false) Double precioMin,
            @RequestParam(required = false) Double precioMax,
            @AuthenticationPrincipal Usuario usuario) {
        ProductoFiltroDto filtro = new ProductoFiltroDto(condicion, estadoAnuncio, precioMin, precioMax, idCategoria);
        Page<ProductoResponseDto> resultado = productoService.filtrar(pageable, filtro,usuario).map(ProductoResponseDto::of);
        return ResponseEntity.ok(resultado);
    }

    // Listar todos los productos
    @GetMapping
    @Operation(summary = "Devuelve todos los productos disponibles",
            description = "Lista todos los productos del marketplace con paginación. No aplica ningún filtro.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de productos obtenida correctamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Page.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "content": [
                                                    {
                                                        "titulo": "MacBook Pro 2021",
                                                        "precio": 1200.00,
                                                        "fotos": ["https://ejemplo.com/macbook1.jpg", "https://ejemplo.com/macbook2.jpg"],
                                                        "fechaPublicacion": "2026-02-17T09:00:00",
                                                        "condicion": "NUEVO",
                                                        "estadoAnuncio": "ACTIVO",
                                                        "usuario": {
                                                            "nombre": "Carlos López",
                                                            "fechaRegistro": "2024-11-20"
                                                        },
                                                        "categoria": {
                                                            "nombre": "Informática"
                                                        }
                                                    },
                                                    {
                                                        "titulo": "Bicicleta de montaña",
                                                        "precio": 350.00,
                                                        "fotos": ["https://ejemplo.com/bici1.jpg"],
                                                        "fechaPublicacion": "2026-02-16T14:30:00",
                                                        "condicion": "BUEN_ESTADO",
                                                        "estadoAnuncio": "ACTIVO",
                                                        "usuario": {
                                                            "nombre": "Ana Martínez",
                                                            "fechaRegistro": "2025-03-15"
                                                        },
                                                        "categoria": {
                                                            "nombre": "Deportes"
                                                        }
                                                    }
                                                ],
                                                "pageable": {
                                                    "pageNumber": 0,
                                                    "pageSize": 10,
                                                    "sort": {
                                                        "sorted": true,
                                                        "unsorted": false,
                                                        "empty": false
                                                    }
                                                },
                                                "totalElements": 2,
                                                "totalPages": 1,
                                                "last": true,
                                                "first": true,
                                                "numberOfElements": 2,
                                                "size": 10,
                                                "number": 0,
                                                "empty": false
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No se han encontrado productos para listar"
            )
    })
    public ResponseEntity<Page<ProductoResponseDto>> listarProductos(
            @AuthenticationPrincipal Usuario usuarioAutenticado,
            Pageable pageable) {
        return ResponseEntity.ok(productoService.findAllExceptoMisProductos(usuarioAutenticado, pageable).map(ProductoResponseDto::of));
    }


    @GetMapping("/mis-anuncios")
    @Operation(summary = "Obtiene los anuncios del usuario autenticado",
            description = "Devuelve una lista paginada con todos los productos que ha publicado el usuario que realiza la petición (independientemente de su estado).")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de mis productos obtenida correctamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Page.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "content": [
                                                    {
                                                        "titulo": "Bicicleta de montaña",
                                                        "precio": 350.00,
                                                        "estadoAnuncio": "DISPONIBLE",
                                                        "fechaPublicacion": "2026-02-19T10:30:00"
                                                    }
                                                ],
                                                "pageable": {
                                                    "pageNumber": 0,
                                                    "pageSize": 10
                                                },
                                                "totalElements": 1,
                                                "totalPages": 1
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "El usuario no está autenticado (Token inválido o ausente)"
            )
    })
    public ResponseEntity<Page<ProductoDetailDto>> obtenerMisProductos(
            @PageableDefault(size = 10, page = 0, direction = Sort.Direction.ASC, sort = "fechaPublicacion") Pageable pageable,
            @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(productoService.listarMisAnuncios(pageable, usuario));
    }

    @Operation(
            summary = "Obtener detalle de un producto",
            description = "Devuelve la información completa de un producto a partir de su ID numérico."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Producto encontrado y devuelto correctamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ProductoResponseDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Producto no encontrado con el ID especificado",
                    content = @Content
            )
    })
    @GetMapping("/{id:[0-9]+}")
    public ResponseEntity<ProductoResponseDto> obtenerProducto(
            @Parameter(description = "ID numérico del producto a consultar", required = true, example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(ProductoResponseDto.of(productoService.obtenerProducto(id)));
    }

}