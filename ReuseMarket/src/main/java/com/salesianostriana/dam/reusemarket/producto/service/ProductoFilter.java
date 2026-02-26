package com.salesianostriana.dam.reusemarket.producto.service;

import com.salesianostriana.dam.reusemarket.producto.model.Producto;
import com.salesianostriana.dam.reusemarket.producto.model.enums.Condicion;
import com.salesianostriana.dam.reusemarket.producto.model.enums.EstadoAnuncio;
import org.springframework.data.jpa.domain.PredicateSpecification;

import java.util.UUID;

public interface ProductoFilter {


    static PredicateSpecification<Producto> filtarPorCategoria(Long id){
        return  (from, criteriaBuilder) ->
                id == null ? criteriaBuilder.and() : criteriaBuilder.equal(from.join("categoria").get("id"),id);
    }

    static PredicateSpecification<Producto> filtarPorCondicion(Condicion condicion){
        return (from, criteriaBuilder) ->
                condicion == null ? criteriaBuilder.and() : criteriaBuilder.equal(from.get("condicion"),condicion);
    }

    static PredicateSpecification<Producto> filtarPorEstado(EstadoAnuncio estadoAnuncio){
        return (from, criteriaBuilder) ->
                estadoAnuncio == null ? criteriaBuilder.and() : criteriaBuilder.equal(from.get("estadoAnuncio"),estadoAnuncio);
    }

    static PredicateSpecification<Producto> filtarPorPrecio(Double precioMin, Double precioMax){
        Double precioMinReal = precioMin == null ? Double.NEGATIVE_INFINITY : precioMin;
        Double precioMaxReal = precioMax == null ? Double.POSITIVE_INFINITY : precioMax;
        return (from, criteriaBuilder) ->
                criteriaBuilder.between(from.get("precio"),precioMinReal,precioMaxReal);
    }
     static PredicateSpecification<Producto> filtrarPorUsuarioDistinto(UUID usuarioId) {
        return (root, cb) ->
                usuarioId == null ? cb.and()
                        : cb.notEqual(root.get("usuario").get("id"), usuarioId);
    }

}
