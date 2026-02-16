package com.salesianostriana.dam.reusemarket.categoria.repository;

import com.salesianostriana.dam.reusemarket.categoria.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria,UUID> {


    boolean existsByNombre(String nombre);
}
