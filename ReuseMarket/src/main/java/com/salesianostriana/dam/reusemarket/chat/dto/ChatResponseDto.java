package com.salesianostriana.dam.reusemarket.chat.dto;

import com.salesianostriana.dam.reusemarket.chat.model.Chat;
import com.salesianostriana.dam.reusemarket.mensaje.model.Mensaje;
import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.UUID;

public record ChatResponseDto(
        Long idChat,
        UUID idOtroUsuario,
        String nombreOtroUsuario,
        Long idProducto,
        String tituloProducto,
        String ultimoMensaje,
        LocalDateTime fechaUltimoMensaje
) {
    public static ChatResponseDto of(Chat chat, UUID usuarioLogueadoId) {
        Usuario otroUsuario = chat.getComprador().getId().equals(usuarioLogueadoId)
                ? chat.getVendedor()
                : chat.getComprador();

        Mensaje ultimo = chat.getMensajes().stream()
                .max(Comparator.comparing(Mensaje::getFechaEnvio))
                .orElse(null);

        return new ChatResponseDto(
                chat.getId(),
                otroUsuario.getId(),
                otroUsuario.getNombre(),
                chat.getProducto().getId(),
                chat.getProducto().getTitulo(),
                ultimo != null ? ultimo.getContenido() : "",
                ultimo != null ? ultimo.getFechaEnvio() : null
        );
    }
}