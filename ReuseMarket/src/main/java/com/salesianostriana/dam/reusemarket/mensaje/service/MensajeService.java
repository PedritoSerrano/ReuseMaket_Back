package com.salesianostriana.dam.reusemarket.mensaje.service;

import com.salesianostriana.dam.reusemarket.chat.model.Chat;
import com.salesianostriana.dam.reusemarket.chat.repository.ChatRepository;
import com.salesianostriana.dam.reusemarket.mensaje.dto.MensajeRequestDto;
import com.salesianostriana.dam.reusemarket.mensaje.dto.MensajeResponseDto;
import com.salesianostriana.dam.reusemarket.mensaje.model.Mensaje;
import com.salesianostriana.dam.reusemarket.mensaje.repository.MensajeRepository;
import com.salesianostriana.dam.reusemarket.producto.model.Producto;
import com.salesianostriana.dam.reusemarket.producto.repository.ProductoRepository;
import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MensajeService {

    private final MensajeRepository mensajeRepository;
    private final ChatRepository chatRepository;

    public List<MensajeResponseDto> obtenerMensajesPorChat(Long idChat) {
        return mensajeRepository.findByChatIdOrderByFechaEnvioAsc(idChat)
                .stream()
                .map(MensajeResponseDto::of)
                .toList();
    }

    @Transactional
    public MensajeResponseDto enviarMensajeAChat(Long idChat, MensajeRequestDto dto, Usuario emisor) {
        Chat chat = chatRepository.findById(idChat)
                .orElseThrow(() -> new EntityNotFoundException("Chat no encontrado"));

        return guardarMensaje(dto.contenido(), emisor, chat);
    }

    private MensajeResponseDto guardarMensaje(String contenido, Usuario emisor, Chat chat) {
        Mensaje mensaje = Mensaje.builder()
                .contenido(contenido)
                .fechaEnvio(LocalDateTime.now())
                .emisor(emisor)
                .chat(chat)
                .build();

        return MensajeResponseDto.of(mensajeRepository.save(mensaje));
    }
}