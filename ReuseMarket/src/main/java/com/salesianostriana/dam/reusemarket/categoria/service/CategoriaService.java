package com.salesianostriana.dam.reusemarket.categoria.service;

import com.salesianostriana.dam.reusemarket.categoria.dto.CreateCategoria;
import com.salesianostriana.dam.reusemarket.categoria.model.Categoria;
import com.salesianostriana.dam.reusemarket.categoria.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public Categoria crearCategoria(CreateCategoria categoria){
        Categoria crearCategoria = categoria.toEntity(categoria);
        return categoriaRepository.save(crearCategoria);
    }
}
