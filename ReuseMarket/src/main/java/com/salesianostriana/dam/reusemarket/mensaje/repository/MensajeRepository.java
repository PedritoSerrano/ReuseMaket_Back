package com.salesianostriana.dam.reusemarket.mensaje.repository;

import com.salesianostriana.dam.reusemarket.mensaje.model.Mensaje;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MensajeRepository extends JpaRepository<Mensaje, Long> {}
