package com.salesianostriana.dam.reusemarket.categoria.service;

import com.salesianostriana.dam.reusemarket.categoria.dto.CategoriaRequestDto;
import com.salesianostriana.dam.reusemarket.categoria.dto.CategoriaResponseDto;
import com.salesianostriana.dam.reusemarket.categoria.error.NombreExistenteError;
import com.salesianostriana.dam.reusemarket.categoria.model.Categoria;
import com.salesianostriana.dam.reusemarket.categoria.repository.CategoriaRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public Categoria crearCategoria(CategoriaRequestDto categoria){
        if(categoriaRepository.existsByNombre(categoria.nombre())){
            throw new NombreExistenteError("No puedes introducir ese nombre por que ya lo tiene otra categoría");
        }
        Categoria crearCategoria = CategoriaRequestDto.toEntity(categoria);
        return categoriaRepository.save(crearCategoria);
    }

    public void eliminarCategoria(Long id){
        Categoria comprobarCategoria = categoriaRepository.findById(id)
                .orElseThrow( () -> new EntityNotFoundException("No se ha encontrado la categoria con ese id: " + id));
        categoriaRepository.delete(comprobarCategoria);
    }

    public Categoria buscarCategoria(Long id){
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No se ha encontrado la categoría con el id: "+id));
    }

    public Categoria editarCategoria(CategoriaRequestDto categoria, Long id){
        Categoria buscarCategoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No se ha encontrado la categoría con el id: "+ id));

        if(categoriaRepository.existsByNombreAndIdNot(buscarCategoria.getNombre(), id)){
            throw new NombreExistenteError("No puedes introducir ese nombre por que ya lo tiene otra categoría");
        }

        buscarCategoria.setNombre(categoria.nombre());
        buscarCategoria.setDescripcion(categoria.descripcion());
        return categoriaRepository.save(buscarCategoria);
    }

    public List<CategoriaResponseDto> listarCategoria(){
        List<Categoria> categorias = categoriaRepository.findAll();
        if (categorias.isEmpty()){
            throw new EntityNotFoundException("No se ha encontrado ninguna categorías");
        }
        return categorias.stream()
                .map(CategoriaResponseDto::of)
                .toList();
    }
}
