package com.salesianostriana.dam.reusemarket.categoria.model;

import com.salesianostriana.dam.reusemarket.producto.model.Producto;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "categoria")
public class Categoria {

    @Id
    @GeneratedValue
    private Long id;

    @Column(unique = true)
    private String nombre;
    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "categoria")
    @ToString.Exclude
    private List<Producto> listaProducto;
}
