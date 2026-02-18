package com.salesianostriana.dam.reusemarket.producto.service;

import com.salesianostriana.dam.reusemarket.producto.model.Producto;
import com.salesianostriana.dam.reusemarket.producto.model.enums.EstadoAnuncio;
import com.salesianostriana.dam.reusemarket.producto.repository.ProductoRepository;
import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductoService {
    private final ProductoRepository productoRepository;

    public Producto cambiarEstado (Long productoId, EstadoAnuncio estadoAnuncio, Usuario usuario){
        Producto p = productoRepository.findById(productoId).orElseThrow(
                ()-> new EntityNotFoundException("No se ha encontrado el producto con id %d".formatted(productoId))
        );
        if (!p.getUsuario().getId().equals(usuario.getId()))
            throw  new RuntimeException("No eres el dueño del producto");
        p.setEstadoAnuncio(estadoAnuncio);

        return productoRepository.save(p);


    }

}
