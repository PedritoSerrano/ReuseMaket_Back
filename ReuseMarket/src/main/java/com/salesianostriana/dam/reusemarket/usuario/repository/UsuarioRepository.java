package com.salesianostriana.dam.reusemarket.usuario.repository;

import com.salesianostriana.dam.reusemarket.producto.model.Producto;
import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

    Optional<Usuario> findByUsername(String username);

    boolean existsByUsername(String username);

    @Query("SELECT p FROM Usuario u " +
            "JOIN u.favoritos p " +
            "JOIN FETCH p.categoria " +
            "LEFT JOIN FETCH p.usuario " +
            "WHERE u.id = :usuarioId")
    Page<Producto> findFavoritosByUsuarioId(Pageable pageable, @Param("usuarioId") UUID usuarioId);

    @EntityGraph(attributePaths = "favoritos")
    Optional<Usuario> findWithFavoritosById(UUID id);



}
