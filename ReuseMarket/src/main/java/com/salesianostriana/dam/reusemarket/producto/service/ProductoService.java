package com.salesianostriana.dam.reusemarket.producto.service;

import com.salesianostriana.dam.reusemarket.categoria.model.Categoria;
import com.salesianostriana.dam.reusemarket.categoria.service.CategoriaService;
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

import java.util.List;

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

    public Page<ProductoDetailDto> findAll(Pageable pageable){
        Page<ProductoDetailDto> lista = productoRepository.findAll(pageable)
                .map(ProductoDetailDto::of);
        if (lista.isEmpty()){
            throw new EntityNotFoundException("No se han encontrado productos para listar");
        }
        return lista;
    }

    public Page<Producto> filtrar(Pageable pageable, ProductoFiltroDto productoDetailDto){
        return productoRepository.findBy(
                PredicateSpecification.allOf(
                        ProductoFilter.filtarPorCategoria(productoDetailDto.idCategoria()),
                        ProductoFilter.filtarPorCondicion(productoDetailDto.condicion()),
                        ProductoFilter.filtarPorEstado(productoDetailDto.estadoAnuncio()),
                        ProductoFilter.filtarPorPrecio(productoDetailDto.precioMin(),productoDetailDto.precioMax())
                ),
                q -> q.page(pageable)
        );
    }


    public  Page<Producto>listarMisAnuncios(Pageable pageable, Usuario usuario){
        return productoRepository.findByUsuarioId(usuario.getId(), pageable);
    }

}
