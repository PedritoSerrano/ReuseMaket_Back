package com.salesianostriana.dam.reusemarket.mensaje.repository;

import com.salesianostriana.dam.reusemarket.mensaje.model.Mensaje;
import com.salesianostriana.dam.reusemarket.producto.model.Producto;
import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MensajeRepository extends JpaRepository<Mensaje, Long> {

    List<Mensaje> findByProducto(Producto producto);

    @Query("""
            SELECT m FROM Mensaje m 
            WHERE m.producto.id = :productoId 
            AND (
                (m.emisor.id = :usuario1Id AND m.receptor.id = :usuario2Id) 
                OR 
                (m.emisor.id = :usuario2Id AND m.receptor.id = :usuario1Id)
            ) 
            ORDER BY m.fechaEnvio ASC
            """)
    List<Mensaje> findConversacionByProductoAndUsuarios(
            @Param("productoId") Long productoId,
            @Param("usuario1Id") UUID usuario1Id,
            @Param("usuario2Id") UUID usuario2Id
    );
}
