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
    private final CategoriaService categoriaService;

    // CREAR PRODUCTO
    public Producto crearProducto(CreateProductoDto cmd, Usuario usuario) throws BadRequestException {
        Producto producto = Producto.builder()
                .titulo(cmd.titulo())
                .descripcion(cmd.descripcion())
                .precio(cmd.precio())
                .condicion(cmd.condicion())
                .usuario(usuario)
                .estadoAnuncio(EstadoAnuncio.DISPONIBLE)
                .build();

        if (cmd.fotos() != null && !cmd.fotos().isEmpty()) {
            producto.setFotos(cmd.fotos());
        }

        try {
            Categoria categoria = categoriaService.buscarCategoria(cmd.categoriaId());
            producto.setCategoria(categoria);
        } catch (EntityNotFoundException e) {
            throw new BadRequestException(e.getMessage());
        }

        return productoRepository.save(producto);
    }

    // EDITAR PRODUCTO
    public Producto editarProducto(Long id, CreateProductoDto cmd, Usuario usuario) throws BadRequestException {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No se ha encontrado el producto con id: " + id));

        if (!producto.getUsuario().getId().equals(usuario.getId())) {
            throw new RuntimeException("No eres el dueño de este producto y no puedes editarlo");
        }

        producto.setTitulo(cmd.titulo());
        producto.setDescripcion(cmd.descripcion());
        producto.setPrecio(cmd.precio());
        producto.setCondicion(cmd.condicion());

        if (cmd.fotos() != null && !cmd.fotos().isEmpty()) {
            producto.setFotos(cmd.fotos());
        }

        try {
            Categoria categoria = categoriaService.buscarCategoria(cmd.categoriaId());
            producto.setCategoria(categoria);
        } catch (EntityNotFoundException e) {
            throw new BadRequestException(e.getMessage());
        }

        return productoRepository.save(producto);
    }

    // ELIMINAR PRODUCTO
    public void eliminarProducto(Long id, Usuario usuario) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No se ha encontrado el producto con id: " + id));

        if (!producto.getUsuario().getId().equals(usuario.getId())) {
            throw new RuntimeException("No eres el dueño de este producto y no puedes borrarlo");
        }

        productoRepository.delete(producto);
    }

    // CAMBIAR ESTADO DEL PRODUCTO
    public Producto cambiarEstado (Long productoId, EstadoAnuncio estadoAnuncio, Usuario usuario) {
        Producto p = productoRepository.findById(productoId).orElseThrow(
                () -> new EntityNotFoundException("No se ha encontrado el producto con id %d".formatted(productoId))
        );
        if (!p.getUsuario().getId().equals(usuario.getId()))
            throw new RuntimeException("No eres el dueño del producto");
        p.setEstadoAnuncio(estadoAnuncio);

        return productoRepository.save(p);
    }


    // LISTAR TODOS PRODUCTOS
    public Page<ProductoDetailDto> findAll(Pageable pageable){
        Page<ProductoDetailDto> lista = productoRepository.findAll(pageable)
                .map(ProductoDetailDto::of);
        if (lista.isEmpty()){
            throw new EntityNotFoundException("No se han encontrado productos para listar");
        }
        return lista;
    }

    // FILTRAR PRODUCTOS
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
