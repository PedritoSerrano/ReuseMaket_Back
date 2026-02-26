package com.salesianostriana.dam.reusemarket.producto.service;

import com.salesianostriana.dam.reusemarket.categoria.model.Categoria;
import com.salesianostriana.dam.reusemarket.categoria.service.CategoriaService;
import com.salesianostriana.dam.reusemarket.files.shared.model.FileMetaData;
import com.salesianostriana.dam.reusemarket.files.storage.StorageService;
import com.salesianostriana.dam.reusemarket.producto.dto.CreateProductoDto;
import com.salesianostriana.dam.reusemarket.producto.dto.ProductoDetailDto;
import com.salesianostriana.dam.reusemarket.producto.dto.ProductoFiltroDto;
import com.salesianostriana.dam.reusemarket.producto.dto.ProductoResponseDto;
import com.salesianostriana.dam.reusemarket.producto.model.Producto;
import com.salesianostriana.dam.reusemarket.producto.model.enums.EstadoAnuncio;
import com.salesianostriana.dam.reusemarket.producto.repository.ProductoRepository;
import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;
import com.salesianostriana.dam.reusemarket.usuario.model.UsuarioRole;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import java.util.stream.Collectors;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaService categoriaService;
    private final StorageService storageService;

    // CREAR PRODUCTO
    public Producto crearProducto(CreateProductoDto cmd, List<MultipartFile>files, Usuario usuario) throws BadRequestException {
        Producto producto = Producto.builder()
                .titulo(cmd.titulo())
                .descripcion(cmd.descripcion())
                .precio(cmd.precio())
                .condicion(cmd.condicion())
                .usuario(usuario)
                .estadoAnuncio(EstadoAnuncio.DISPONIBLE)
                .fechaPublicacion(LocalDateTime.now())
                .build();

        if (files != null && !files.isEmpty()){
            Set<String>nombreFotos= files.stream()
                    .map(file -> {
                        FileMetaData meta = storageService.store(file);
                        return meta.getId();
                    })
                    .collect(Collectors.toSet());
            producto.setFotos(nombreFotos);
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
    @Transactional
    public Producto editarProducto(Long id, CreateProductoDto cmd, List<MultipartFile> files, Usuario usuario) throws BadRequestException {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No se ha encontrado el producto con id: " + id));

        if (!producto.getUsuario().getId().equals(usuario.getId())) {
            throw new BadRequestException("No eres el dueño de este producto y no puedes editarlo");
        }

        producto.setTitulo(cmd.titulo());
        producto.setDescripcion(cmd.descripcion());
        producto.setPrecio(cmd.precio());
        producto.setCondicion(cmd.condicion());

        if (files != null && !files.isEmpty()){
            Set<String>nombreFotos= files.stream()
                    .map(file -> {
                        FileMetaData meta = storageService.store(file);
                        return meta.getId();
                    })
                    .collect(Collectors.toSet());
            producto.setFotos(nombreFotos);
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
    public void eliminarProducto(Long id, Usuario usuario) throws BadRequestException{
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No se ha encontrado el producto con id: " + id));

        boolean isAdmin = usuario.getRoles().contains(UsuarioRole.ADMIN);

        if (!isAdmin && !producto.getUsuario().getId().equals(usuario.getId())) {
            throw new BadRequestException("No tienes permiso para borrar este producto");
        }
        productoRepository.delete(producto);
    }

    // CAMBIAR ESTADO DEL PRODUCTO
    public Producto cambiarEstado (Long productoId, EstadoAnuncio estadoAnuncio, Usuario usuario) throws BadRequestException {
        Producto p = productoRepository.findById(productoId).orElseThrow(
                () -> new EntityNotFoundException("Producto no encontrado")
        );

        boolean isAdmin = usuario.getRoles().contains(UsuarioRole.ADMIN);

        if (!isAdmin && !p.getUsuario().getId().equals(usuario.getId())) {
            throw new BadRequestException("No tienes permiso para cambiar el estado");
        }
        p.setEstadoAnuncio(estadoAnuncio);
        return productoRepository.save(p);
    }

    // LISTAR TODOS PRODUCTOS

    @Transactional(readOnly = true)
    public Page<Producto> findAllExceptoMisProductos(Usuario usuarioAutenticado, Pageable pageable){

        return productoRepository.findByUsuarioIdNot(usuarioAutenticado.getId(), pageable);
    }

    @Transactional(readOnly = true)
    public Page<Producto> filtrar(Pageable pageable, ProductoFiltroDto filtro, Usuario usuario) {

        Page<Producto> paginaProductos = productoRepository.findBy(
                PredicateSpecification.allOf(
                        ProductoFilter.filtarPorCategoria(filtro.idCategoria()),
                        ProductoFilter.filtarPorCondicion(filtro.condicion()),
                        ProductoFilter.filtarPorEstado(filtro.estadoAnuncio()),
                        ProductoFilter.filtarPorPrecio(filtro.precioMin(), filtro.precioMax()),
                        ProductoFilter.filtrarPorUsuarioDistinto(usuario.getId())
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

    // COMPRAR PRODUCTO
    @Transactional
    public ProductoResponseDto comprarProducto(Long productoId, Usuario comprador) throws BadRequestException {

      Producto p = productoRepository.findByIdWithDetails(productoId).orElseThrow(
                () -> new EntityNotFoundException("No se ha encontrado el producto con id %d".formatted(productoId))
        );

        if (p.getUsuario().getId().equals(comprador.getId())) {
            throw new BadRequestException("No puedes comprar tu propio producto");
        }

        if (p.getEstadoAnuncio() != EstadoAnuncio.DISPONIBLE) {
            throw new BadRequestException("Este producto ya no está disponible para su compra");
        }

        
        p.setEstadoAnuncio(EstadoAnuncio.VENDIDO);
        p = productoRepository.save(p);
        if (p.getCategoria() != null) {
            p.getCategoria().getNombre();
        }
        if (p.getFotos() != null) {
            p.getFotos().size();
        }

        return ProductoResponseDto.of(p);
    }

    public Producto obtenerProducto(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("El producto con el id: %d, no existe".formatted(id)));
    }


}
