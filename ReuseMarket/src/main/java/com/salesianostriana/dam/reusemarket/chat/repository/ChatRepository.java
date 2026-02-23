package com.salesianostriana.dam.reusemarket.chat.repository;

import com.salesianostriana.dam.reusemarket.chat.model.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChatRepository extends JpaRepository<Chat, Long> {

    @Query("SELECT c FROM Chat c WHERE c.comprador.id = :usuarioId OR c.vendedor.id = :usuarioId")
    List<Chat> findMisChats(@Param("usuarioId") UUID usuarioId);

    Optional<Chat> findByProductoIdAndCompradorId(Long productoId, UUID compradorId);
}