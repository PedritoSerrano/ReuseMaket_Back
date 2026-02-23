package com.salesianostriana.dam.reusemarket.mensaje.repository;

import com.salesianostriana.dam.reusemarket.mensaje.model.Mensaje;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MensajeRepository extends JpaRepository<Mensaje, Long> {

    List<Mensaje> findByChatIdOrderByFechaEnvioAsc(Long chatId);
}