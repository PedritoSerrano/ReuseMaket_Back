package com.salesianostriana.dam.reusemarket.categoria.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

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
    @Lob
    private String descripcion;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "categoria")
    private List<Producto> listaProducto;
}
