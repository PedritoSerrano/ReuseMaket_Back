package com.salesianostriana.dam.reusemarket.mensaje.service;

import com.salesianostriana.dam.reusemarket.mensaje.EscribirASiMismo;
import com.salesianostriana.dam.reusemarket.mensaje.dto.MensajeRequestDto;
import com.salesianostriana.dam.reusemarket.mensaje.dto.MensajeResponseDto;
import com.salesianostriana.dam.reusemarket.mensaje.model.Mensaje;
import com.salesianostriana.dam.reusemarket.mensaje.repository.MensajeRepository;
import com.salesianostriana.dam.reusemarket.producto.model.Producto;
import com.salesianostriana.dam.reusemarket.producto.repository.ProductoRepository;
import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;
import com.salesianostriana.dam.reusemarket.usuario.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MensajeService {

    private final MensajeRepository mensajeRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public Mensaje crearMensaje(MensajeRequestDto dto){
        Producto producto = productoRepository.findById(dto.idProducto())
                .orElseThrow(() -> new EntityNotFoundException("No se ha encontrado el producto para chatear"));
        Usuario receptor = usuarioRepository.findById(UUID.fromString(dto.idReceptor().toString()))
                .orElseThrow(() -> new EntityNotFoundException("No se ha encontrado al usuario que le quieres enviar el mensaje"));
        Usuario emisor = usuarioRepository.findById(UUID.fromString(dto.idEmisor().toString()))
                .orElseThrow(() -> new EntityNotFoundException("No se ha encontrado al usuario emisor"));

        if (dto.idEmisor().equals(dto.idReceptor())){
            throw new EscribirASiMismo("No puedes escribirle a un producto que es tuyo");
        }
        Mensaje mensaje = MensajeRequestDto.toEntity(dto, producto, emisor, receptor);
        return mensajeRepository.save(mensaje);
    }

    public List<Mensaje> obtenerMensajesPorProducto(Long idProducto) {
        Producto producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new EntityNotFoundException("No se ha encontrado el producto para ver mensajes"));
        List<Mensaje> mensajes = mensajeRepository.findByProducto(producto);
        return mensajes;

    }

}
