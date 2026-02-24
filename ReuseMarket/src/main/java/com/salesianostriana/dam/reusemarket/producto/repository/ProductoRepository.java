package com.salesianostriana.dam.reusemarket.producto.repository;

import com.salesianostriana.dam.reusemarket.producto.model.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.UUID;

public interface ProductoRepository extends JpaRepository<Producto,Long>, JpaSpecificationExecutor<Producto>{
    @EntityGraph(attributePaths = {"usuario", "categoria", "fotos"})
    Page<Producto>findByUsuarioId(UUID usuarioId, Pageable pageable);

    @EntityGraph(attributePaths = {"usuario", "categoria", "fotos"})
    Page<Producto> findByUsuarioIdNot(UUID usuarioId, Pageable pageable);
}
