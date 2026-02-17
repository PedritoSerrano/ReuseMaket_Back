package com.salesianostriana.dam.reusemarket.producto.service;

import com.salesianostriana.dam.reusemarket.producto.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;


}
