package com.salesianostriana.dam.reusemarket.chat.service;

import com.salesianostriana.dam.reusemarket.chat.dto.ChatResponseDto;
import com.salesianostriana.dam.reusemarket.chat.model.Chat;
import com.salesianostriana.dam.reusemarket.chat.repository.ChatRepository;
import com.salesianostriana.dam.reusemarket.producto.model.Producto;
import com.salesianostriana.dam.reusemarket.producto.repository.ProductoRepository;
import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;
import jakarta.persistence.EntityNotFoundException;
import org.apache.coyote.BadRequestException;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatRepository chatRepository;
    private final ProductoRepository productoRepository;

    @Transactional(readOnly = true)
    public List<ChatResponseDto> obtenerBandejaDeEntrada(Usuario usuarioAutenticado) {
        return chatRepository.findMisChats(usuarioAutenticado.getId())
                .stream()
                .map(chat -> ChatResponseDto.of(chat, usuarioAutenticado.getId()))
                .sorted((c1, c2) -> {
                    if (c1.fechaUltimoMensaje() == null) return 1;
                    if (c2.fechaUltimoMensaje() == null) return -1;
                    return c2.fechaUltimoMensaje().compareTo(c1.fechaUltimoMensaje());
                })
                .toList();
    }
    @Transactional
    public ChatResponseDto crearOObtenerChat(Long idProducto, Usuario comprador) throws BadRequestException {

        Producto producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado"));

        if (producto.getUsuario().getId().equals(comprador.getId())) {
            throw new BadRequestException("No puedes crear un chat para tu propio producto");
        }

        Chat chat = chatRepository.findByProductoIdAndCompradorId(idProducto, comprador.getId())
                .orElseGet(() -> {
                    Chat nuevoChat = Chat.builder()
                            .producto(producto)
                            .comprador(comprador)
                            .vendedor(producto.getUsuario())
                            .build();
                    return chatRepository.save(nuevoChat);
                });

        return ChatResponseDto.of(chat, comprador.getId());
    }
}