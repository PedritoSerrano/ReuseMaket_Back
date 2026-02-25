package com.salesianostriana.dam.reusemarket.valoracion.service;

import com.salesianostriana.dam.reusemarket.producto.model.Producto;
import com.salesianostriana.dam.reusemarket.producto.model.enums.EstadoAnuncio;
import com.salesianostriana.dam.reusemarket.producto.repository.ProductoRepository;
import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;
import com.salesianostriana.dam.reusemarket.usuario.repository.UsuarioRepository;
import com.salesianostriana.dam.reusemarket.valoracion.dto.CreateValoracionDto;
import com.salesianostriana.dam.reusemarket.valoracion.dto.ValoracionResponseDto;
import com.salesianostriana.dam.reusemarket.valoracion.model.Valoracion;
import com.salesianostriana.dam.reusemarket.valoracion.repository.ValoracionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ValoracionService {

    private final ValoracionRepository valoracionRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository; // Para guardar la nueva media

    @Transactional
    public ValoracionResponseDto crearValoracion(CreateValoracionDto dto, Usuario usuarioLogueado) throws BadRequestException{

        Producto producto = productoRepository.findById(dto.productoId())
                .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado"));

        // Producto vendido para valorarlo
        if (producto.getEstadoAnuncio() != EstadoAnuncio.VENDIDO) {
            throw new BadRequestException("Solo se pueden valorar productos que ya han sido vendidos.");
        }

        // Evitar valoraciones duplicadas (una valoración por producto hecha por usuario)
        if (valoracionRepository.existsByProductoIdAndEvaluadorId(producto.getId(), usuarioLogueado.getId())) {
            throw new BadRequestException("Ya has valorado este producto anteriormente.");
        }

        // Evitar que el usuario valore su propio producto
        if (producto.getUsuario().getId().equals(usuarioLogueado.getId())) {
            throw new BadRequestException("No puedes valorar tu propio producto.");
        }

        // Crear la valoración
        Valoracion valoracion = new Valoracion();
        valoracion.setPuntuacion(dto.puntuacion());
        valoracion.setComentario(dto.comentario());
        valoracion.setFechaValoracion(java.time.LocalDateTime.now());
        valoracion.setProducto(producto);
        valoracion.setEvaluador(usuarioLogueado);
        valoracion.setEvaluado(producto.getUsuario());

        valoracionRepository.save(valoracion);

        // Calcular la valoración media
        Usuario vendedor = producto.getUsuario();
        Double nuevaMedia = valoracionRepository.findValoracionMediaByVendedorId(vendedor.getId());
        nuevaMedia = Math.round(nuevaMedia * 100.0) / 100.0;
        vendedor.setReputacionMedia(nuevaMedia);
        usuarioRepository.save(vendedor);

        return ValoracionResponseDto.of(valoracion);
    }

    @Transactional(readOnly = true)
    public List<ValoracionResponseDto> obtenerValoracionesPorUsuario(Usuario usuario) {
        return valoracionRepository.findByEvaluadoOrderByFechaValoracionDesc(usuario)
                .stream()
                .map(ValoracionResponseDto::of)
                .toList();
    }

}
