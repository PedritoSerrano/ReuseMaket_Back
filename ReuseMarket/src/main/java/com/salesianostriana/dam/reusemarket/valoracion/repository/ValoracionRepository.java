package com.salesianostriana.dam.reusemarket.valoracion.repository;

import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;
import com.salesianostriana.dam.reusemarket.valoracion.model.Valoracion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ValoracionRepository extends JpaRepository<Valoracion, Long> {

    // Valoración única (un usuario solo puede valorar un producto una vez)
    boolean existsByProductoIdAndEvaluadorId(Long productoId, UUID evaluadorId);

    // Calcular la valoracion media de un vendedor
    @Query("SELECT AVG(v.puntuacion) FROM Valoracion v WHERE v.evaluado.id = :vendedorId")
    Double findValoracionMediaByVendedorId(@Param("vendedorId") UUID vendedorId);

    List<Valoracion> findByEvaluadoOrderByFechaValoracionDesc(Usuario usuario);
}
