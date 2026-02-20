package com.salesianostriana.dam.reusemarket.producto.service;

import com.salesianostriana.dam.reusemarket.producto.dto.CreateProductoDto;
import com.salesianostriana.dam.reusemarket.producto.dto.ProductoDetailDto;
import com.salesianostriana.dam.reusemarket.producto.dto.ProductoFiltroDto;
import com.salesianostriana.dam.reusemarket.producto.model.Producto;
import com.salesianostriana.dam.reusemarket.producto.model.enums.EstadoAnuncio;
import com.salesianostriana.dam.reusemarket.producto.repository.ProductoRepository;
import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;

    public Producto cambiarEstado (Long productoId, EstadoAnuncio estadoAnuncio, Usuario usuario) {
        Producto p = productoRepository.findById(productoId).orElseThrow(
                () -> new EntityNotFoundException("No se ha encontrado el producto con id %d".formatted(productoId))
        );
        if (!p.getUsuario().getId().equals(usuario.getId()))
            throw new RuntimeException("No eres el dueño del producto");
        p.setEstadoAnuncio(estadoAnuncio);

        return productoRepository.save(p);
    }

    @Transactional(readOnly = true)
    public Page<Producto> findAll(Pageable pageable){
        Page<Producto> lista = productoRepository.findAll(pageable);
        if (lista.isEmpty()){
            throw new EntityNotFoundException("No se han encontrado productos para listar");
        }
        return lista;
    }

    @Transactional(readOnly = true)
    public Page<Producto> filtrar(Pageable pageable, ProductoFiltroDto filtro) {
        Page<Producto> paginaProductos = productoRepository.findBy(
                PredicateSpecification.allOf(
                        ProductoFilter.filtarPorCategoria(filtro.idCategoria()),
                        ProductoFilter.filtarPorCondicion(filtro.condicion()),
                        ProductoFilter.filtarPorEstado(filtro.estadoAnuncio()),
                        ProductoFilter.filtarPorPrecio(filtro.precioMin(), filtro.precioMax())
                ),
                q -> q.page(pageable)
        );
        paginaProductos.forEach(p -> {
            if (p.getUsuario() != null) p.getUsuario().getNombre();
            if (p.getCategoria() != null) p.getCategoria().getNombre();
            if (p.getFotos() != null) p.getFotos().size();
        });
        return paginaProductos;
    }

    @Transactional(readOnly = true)
    public Page<ProductoDetailDto> listarMisAnuncios(Pageable pageable, Usuario usuario){
        return productoRepository.findByUsuarioId(usuario.getId(), pageable)
                .map(ProductoDetailDto::of);
    }

}
