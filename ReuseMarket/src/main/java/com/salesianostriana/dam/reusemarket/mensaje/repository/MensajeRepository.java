package com.salesianostriana.dam.reusemarket.mensaje.repository;

import com.salesianostriana.dam.reusemarket.mensaje.model.Mensaje;
import com.salesianostriana.dam.reusemarket.producto.model.Producto;
import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MensajeRepository extends JpaRepository<Mensaje, Long> {

    List<Mensaje> findByProducto(Producto producto);
}
