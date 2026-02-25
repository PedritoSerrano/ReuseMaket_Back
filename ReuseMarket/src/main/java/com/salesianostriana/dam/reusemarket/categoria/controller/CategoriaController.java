package com.salesianostriana.dam.reusemarket.categoria.controller;

import com.salesianostriana.dam.reusemarket.categoria.dto.CategoriaRequestDto;
import com.salesianostriana.dam.reusemarket.categoria.dto.CategoriaResponseDto;
import com.salesianostriana.dam.reusemarket.categoria.model.Categoria;
import com.salesianostriana.dam.reusemarket.categoria.service.CategoriaService;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Categoria", description = "Controller de las categorías")
@RestController
@RequestMapping("/api/v1/categorias")
@RequiredArgsConstructor
public class CategoriaController {

    private final CategoriaService categoriaService;

    @GetMapping
    @Operation(summary = "Devuelve todas las categorías")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de categorías",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = CategoriaResponseDto.class)),
                            examples = @ExampleObject(
                                    value = """
                                            [
                                                {
                                                    "nombre": "Electrónica",
                                                    "descripcion": "Dispositivos electrónicos y accesorios"
                                                },
                                                {
                                                    "nombre": "Ropa",
                                                    "descripcion": "Prendas de vestir y complementos"
                                                }
                                            ]
                                            """
                            )
                    )
            ),
            @ApiResponse(responseCode = "404", description = "No hay categorías registradas")
    })
    public ResponseEntity<List<CategoriaResponseDto>> listarCategorias() {

        List<CategoriaResponseDto> respuesta = categoriaService.listarCategoria()
                .stream()
                .map(CategoriaResponseDto::of)
                .toList();

        return ResponseEntity.ok(respuesta);
    }
    @PostMapping("/crear")
    @Operation(summary = "Crea una nueva categoría")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Categoría creada correctamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Categoria.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
                                                "nombre": "Electrónica",
                                                "descripcion": "Dispositivos electrónicos y accesorios"
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Datos de la categoría incorrectos")
    })
    public ResponseEntity<CategoriaResponseDto> crearCategoria(@Valid @RequestBody CategoriaRequestDto nuevaCategoria){
        return ResponseEntity.status(HttpStatus.CREATED).body(CategoriaResponseDto.of(categoriaService.crearCategoria(nuevaCategoria)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Devuelve una categoría por su ID")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Categoría encontrada",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Categoria.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "id": "1",
                                                "nombre": "Electrónica",
                                                "descripcion": "Dispositivos electrónicos y accesorios"
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(responseCode = "404", description = "No se ha encontrado la categoría con ese ID")
    })
    public ResponseEntity<CategoriaResponseDto> buscarCategoria(@PathVariable Long id){
        return ResponseEntity.ok(CategoriaResponseDto.of(categoriaService.buscarCategoria(id)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Edita una categoría existente")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Categoría editada correctamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Categoria.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "id": "1",
                                                "nombre": "Electrónica Actualizada",
                                                "descripcion": "Dispositivos electrónicos y accesorios modernos"
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Datos de la categoría incorrectos"),
            @ApiResponse(responseCode = "404", description = "No se ha encontrado la categoría con ese ID")
    })
    public ResponseEntity<CategoriaResponseDto> editarCategoria(@PathVariable Long id, @Valid @RequestBody CategoriaRequestDto categoriaDto){
        return ResponseEntity.status(HttpStatus.OK).body(CategoriaResponseDto.of(categoriaService.editarCategoria(categoriaDto,id)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina una categoría por su ID")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Categoría eliminada correctamente"
            ),
            @ApiResponse(responseCode = "404", description = "No se ha encontrado la categoría con ese ID")
    })
    public ResponseEntity<Void> eliminarCategoria(@PathVariable Long id){
        categoriaService.eliminarCategoria(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

}
