package com.salesianostriana.dam.reusemarket.producto.repository;

import com.salesianostriana.dam.reusemarket.producto.model.Producto;
import org.hibernate.query.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto,Long>, JpaSpecificationExecutor<Producto>{


}
