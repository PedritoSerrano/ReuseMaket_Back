package com.salesianostriana.dam.reusemarket.categoria.controller;

import com.salesianostriana.dam.reusemarket.categoria.dto.CategoriaRequestDto;
import com.salesianostriana.dam.reusemarket.categoria.dto.CategoriaResponseDto;
import com.salesianostriana.dam.reusemarket.categoria.model.Categoria;
import com.salesianostriana.dam.reusemarket.categoria.service.CategoriaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/categorias")
@RequiredArgsConstructor
public class CategoriaController {

    private final CategoriaService categoriaService;

    @GetMapping
    public ResponseEntity<List<CategoriaResponseDto>> listarCategorias(){
        return ResponseEntity.ok(categoriaService.listarCategoria());
    }

    @PostMapping("/crear")
    public ResponseEntity<Categoria> crearCategoria(@Valid @RequestBody CategoriaRequestDto nuevaCategoria){
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaService.crearCategoria(nuevaCategoria));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Categoria> buscarCategoria(@PathVariable UUID id){
        return ResponseEntity.ok(categoriaService.buscarCategoria(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Categoria> editarCategoria(@PathVariable UUID id, @Valid @RequestBody CategoriaRequestDto categoriaDto){
        return ResponseEntity.status(HttpStatus.OK).body(categoriaService.editarCategoria(categoriaDto,id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity eliminarCategoria(@PathVariable UUID id){
        categoriaService.eliminarCategoria(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

}
