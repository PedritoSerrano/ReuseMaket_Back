package com.salesianostriana.dam.reusemarket.producto.model;

import com.salesianostriana.dam.reusemarket.categoria.model.Categoria;
import com.salesianostriana.dam.reusemarket.producto.model.enums.Condicion;
import com.salesianostriana.dam.reusemarket.producto.model.enums.EstadoAnuncio;
import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Set;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter @Setter
public class Producto {

    @Id @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;
    private String titulo;
    private String descripcion;
    private double precio;
    @ElementCollection
    @CollectionTable(name = "producto_fotos", joinColumns = @JoinColumn(name = "producto_id"))
    @Column(name = "foto")
    private Set<String>fotos;
    private LocalDateTime fechaPublicacion;

    @Enumerated(EnumType.STRING)
    private Condicion condicion;
    @Enumerated(EnumType.STRING)
    private EstadoAnuncio estadoAnuncio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    @ToString.Exclude
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id")
    @ToString.Exclude
    private Categoria categoria;
}
