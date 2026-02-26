package com.salesianostriana.dam.reusemarket.producto.repository;

import com.salesianostriana.dam.reusemarket.producto.model.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ProductoRepository extends JpaRepository<Producto,Long>, JpaSpecificationExecutor<Producto>{
    @EntityGraph(attributePaths = {"usuario", "categoria", "fotos"})
    Page<Producto>findByUsuarioId(UUID usuarioId, Pageable pageable);

    @EntityGraph(attributePaths = {"usuario", "categoria", "fotos"})
    Page<Producto> findAll(Pageable pageable);

    @Query("SELECT p FROM Producto p LEFT JOIN FETCH p.categoria LEFT JOIN FETCH p.usuario WHERE p.id = :id")
    Optional<Producto> findByIdWithDetails(@Param("id") Long id);

    @EntityGraph(attributePaths = {"usuario", "categoria", "fotos"})
    Page<Producto> findByUsuarioIdNot(UUID usuarioId, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"usuario", "categoria", "fotos"})
    Optional<Producto> findById(Long id);

}
