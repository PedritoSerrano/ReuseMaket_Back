package com.salesianostriana.dam.reusemarket.usuario.controller;

import com.salesianostriana.dam.reusemarket.producto.dto.ProductoDetailDto;
import com.salesianostriana.dam.reusemarket.producto.dto.ProductoSummaryDto;
import com.salesianostriana.dam.reusemarket.usuario.dto.UsuarioResponse;
import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;
import com.salesianostriana.dam.reusemarket.usuario.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @PostMapping("/favoritos/añadir/{id:[0-9]+}")
    public ResponseEntity<UsuarioResponse> agregarFavorito(@AuthenticationPrincipal Usuario usuario, @PathVariable("id") Long idProducto) throws BadRequestException {
        return ResponseEntity.ok(UsuarioResponse.of(usuarioService.agregarFavorito(usuario, idProducto)));
    }

    @PostMapping("/favoritos/eliminar/{id:[0-9]+}")
    public ResponseEntity<UsuarioResponse> eliminarFavorito(@AuthenticationPrincipal Usuario usuario, @PathVariable("id") Long idProducto) throws BadRequestException {
        return ResponseEntity.ok(UsuarioResponse.of(usuarioService.eliminarFavorito(usuario, idProducto)));
    }

    @GetMapping("/favoritos")
    public Page<ProductoSummaryDto> obtenerProductosFavoritos(@PageableDefault Pageable pageable, @AuthenticationPrincipal Usuario usuario) {
        return usuarioService.obtenerFavoritos(pageable, usuario).map(ProductoSummaryDto::of);
    }

}
