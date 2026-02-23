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

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;

    public Usuario agregarOEliminarFavorito(Usuario usuario, Long idProducto) throws BadRequestException {
        try {
            usuario = usuarioRepository.findWithFavoritosById(usuario.getId())
                    .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));
            Producto producto = productoRepository.findById(idProducto)
                    .orElseThrow(() -> new EntityNotFoundException("El producto con el id: %d, no existe".formatted(idProducto)));
            if (!usuario.getFavoritos().contains(producto)) {
                usuario.getFavoritos().add(producto);
            } else {
                usuario.getFavoritos().remove(producto);
            }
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

    public Usuario obtenerUsuario(UUID id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("El usuario con el id: %s, no existe".formatted(usuario.getId().toString())));
    }

}
