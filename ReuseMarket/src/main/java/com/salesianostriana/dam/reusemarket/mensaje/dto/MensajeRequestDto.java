package com.salesianostriana.dam.reusemarket.mensaje.dto;

import com.salesianostriana.dam.reusemarket.mensaje.model.Mensaje;
import com.salesianostriana.dam.reusemarket.producto.model.Producto;
import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.UUID;

public record MensajeRequestDto(
        @NotBlank
        String contenido,
        LocalDateTime fechaEnvio,
        Long idProducto,
        UUID idEmisor,
        UUID idReceptor
) {

    public static Mensaje toEntity(MensajeRequestDto mensaje, Producto producto, Usuario emisor, Usuario receptor){
        return  Mensaje.builder()
                .contenido(mensaje.contenido())
                .fechaEnvio(mensaje.fechaEnvio())
                .producto(producto)
                .emisor(emisor)
                .receptor(receptor)
                .build();
    }
}
