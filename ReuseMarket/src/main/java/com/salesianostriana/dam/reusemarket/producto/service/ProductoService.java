package com.salesianostriana.dam.reusemarket.producto.service;

import com.salesianostriana.dam.reusemarket.producto.dto.ProductoDetailDto;
import com.salesianostriana.dam.reusemarket.producto.dto.ProductoFiltroDto;
import com.salesianostriana.dam.reusemarket.producto.model.Producto;
import com.salesianostriana.dam.reusemarket.producto.repository.ProductoRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;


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


}
