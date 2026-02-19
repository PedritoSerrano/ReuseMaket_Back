package com.salesianostriana.dam.reusemarket.producto.repository;

import com.salesianostriana.dam.reusemarket.producto.model.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.UUID;

public interface ProductoRepository extends JpaRepository<Producto,Long>, JpaSpecificationExecutor<Producto>{

    Page<Producto>findByUsuarioId(UUID usuarioId, Pageable pageable);

}
