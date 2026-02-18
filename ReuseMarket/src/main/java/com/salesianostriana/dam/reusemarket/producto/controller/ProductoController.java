package com.salesianostriana.dam.reusemarket.producto.controller;

import com.salesianostriana.dam.reusemarket.producto.dto.ProductoResponseDto;
import com.salesianostriana.dam.reusemarket.producto.model.enums.EstadoAnuncio;
import com.salesianostriana.dam.reusemarket.producto.service.ProductoService;
import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/productos")
public class ProductoController {
    private final ProductoService productoService;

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
