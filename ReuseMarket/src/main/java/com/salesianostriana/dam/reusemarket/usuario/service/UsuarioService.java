package com.salesianostriana.dam.reusemarket.usuario.service;

import com.salesianostriana.dam.reusemarket.producto.model.Producto;
import com.salesianostriana.dam.reusemarket.producto.repository.ProductoRepository;
import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;
import com.salesianostriana.dam.reusemarket.usuario.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;

    public Usuario agregarFavorito(Usuario usuario, Long idProducto) throws BadRequestException {
        try {
            usuario = usuarioRepository.findWithFavoritosById(usuario.getId())
                    .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));
            Producto producto = productoRepository.findById(idProducto)
                    .orElseThrow(() -> new EntityNotFoundException("El producto con el id: %d, no existe".formatted(idProducto)));
            usuario.getFavoritos().add(producto);
            return usuarioRepository.save(usuario);
        } catch (EntityNotFoundException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    public Usuario eliminarFavorito(Usuario usuario, Long idProducto) throws BadRequestException {
        try {
            usuario = usuarioRepository.findWithFavoritosById(usuario.getId())
                    .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));
            Producto producto = productoRepository.findById(idProducto)
                    .orElseThrow(() -> new EntityNotFoundException("El producto con el id: %d, no existe".formatted(idProducto)));
            usuario.getFavoritos().remove(producto);
            return usuarioRepository.save(usuario);
        } catch (EntityNotFoundException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    public Page<Producto> obtenerFavoritos(Pageable pageable, Usuario usuario) {
        Page<Producto> favoritos = usuarioRepository.findFavoritosByUsuarioId(pageable, usuario.getId());
        if (favoritos.isEmpty()) {
            throw new EntityNotFoundException("No tienes favoritos");
        }
        return favoritos;
    }

}
