package com.salesianostriana.dam.reusemarket.producto.model.repository;

import com.salesianostriana.dam.reusemarket.producto.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoRepository extends JpaRepository<Producto,Long> {
}
