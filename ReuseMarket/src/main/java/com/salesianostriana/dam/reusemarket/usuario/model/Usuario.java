package com.salesianostriana.dam.reusemarket.usuario.model;

import com.salesianostriana.dam.reusemarket.producto.model.Producto;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;


@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class Usuario implements UserDetails {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(columnDefinition = "TEXT")
    private String fotoPerfil;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Builder.Default
    private double reputacionMedia = 0;

    @Builder.Default
    @Column(nullable = false)
    private LocalDate fechaRegistro = LocalDate.now();

    @Builder.Default
    private boolean activo = true;

    @ElementCollection(fetch = FetchType.EAGER)
    @Builder.Default
    private Set<UsuarioRole> roles = new HashSet<>();

    @ManyToMany
    @JoinTable(
            name = "usuario_favoritos",
            joinColumns = @JoinColumn(name = "usuario_id"),
            inverseJoinColumns = @JoinColumn(name = "producto_id")
    )
    @Builder.Default
    @ToString.Exclude
    private Set<Producto> favoritos = new HashSet<>();

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles.stream()
                .map(role -> "ROLE_" + role)
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toSet());
    }
    @Override
    public boolean isEnabled() {
        return this.activo;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

}
