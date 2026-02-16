package com.salesianostriana.dam.reusemarket.valoracion.repository;

import com.salesianostriana.dam.reusemarket.valoracion.model.Valoracion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ValoracionRepository extends JpaRepository<Valoracion, Long> {}
