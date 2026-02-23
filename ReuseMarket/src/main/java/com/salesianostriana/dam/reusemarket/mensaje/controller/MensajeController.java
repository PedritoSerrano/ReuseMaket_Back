package com.salesianostriana.dam.reusemarket.mensaje.controller;

import com.salesianostriana.dam.reusemarket.mensaje.dto.MensajeRequestDto;
import com.salesianostriana.dam.reusemarket.mensaje.dto.MensajeResponseDto;
import com.salesianostriana.dam.reusemarket.mensaje.model.Mensaje;
import com.salesianostriana.dam.reusemarket.mensaje.service.MensajeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/mensajes")
@RequiredArgsConstructor
public class MensajeController {

    private final MensajeService mensajeService;

    @PostMapping("/crear")
    public ResponseEntity<MensajeResponseDto> crearMensaje(@RequestBody MensajeRequestDto mensajeRequestDto){
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(MensajeResponseDto.of(mensajeService.crearMensaje(mensajeRequestDto)));
    }

    @GetMapping("/producto/{idProducto}")
    public ResponseEntity<List<MensajeResponseDto>> listarMensajes(@PathVariable Long idProducto){

        return ResponseEntity.ok(
                MensajeResponseDto.of(
                        mensajeService.obtenerMensajesPorProducto(idProducto)
                )
        );
    }
}
