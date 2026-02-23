package com.salesianostriana.dam.reusemarket.mensaje.service;

import com.salesianostriana.dam.reusemarket.mensaje.error.EscribirASiMismo;
import com.salesianostriana.dam.reusemarket.mensaje.dto.MensajeRequestDto;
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

    public Mensaje crearMensaje(MensajeRequestDto dto, Usuario emisor){
        Producto producto = productoRepository.findById(dto.idProducto())
                .orElseThrow(() -> new EntityNotFoundException("No se ha encontrado el producto para chatear"));

        Usuario receptor = usuarioRepository.findById(dto.idReceptor())
                .orElseThrow(() -> new EntityNotFoundException("No se ha encontrado al usuario que le quieres enviar el mensaje"));

        if (emisor.getId().equals(receptor.getId())){
            throw new EscribirASiMismo("No puedes escribirle a un producto que es tuyo");
        }

        Mensaje mensaje = MensajeRequestDto.toEntity(dto, producto, emisor, receptor);
        return mensajeRepository.save(mensaje);
    }

    public List<Mensaje> obtenerConversacion(Long idProducto, Usuario usuarioAutenticado, UUID idOtroUsuario) {
        Producto producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new EntityNotFoundException("No se ha encontrado el producto"));

        Usuario otroUsuario = usuarioRepository.findById(idOtroUsuario)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));

        return mensajeRepository.findConversacionByProductoAndUsuarios(
                producto.getId(),
                usuarioAutenticado.getId(),
                otroUsuario.getId()
        );
    }
}