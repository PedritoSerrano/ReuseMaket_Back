package com.salesianostriana.dam.reusemarket.security.auth.service;

import com.salesianostriana.dam.reusemarket.security.auth.dto.JwtUserResponse;
import com.salesianostriana.dam.reusemarket.security.auth.dto.LoginRequest;
import com.salesianostriana.dam.reusemarket.security.auth.dto.RegisterRequest;
import com.salesianostriana.dam.reusemarket.security.jwt.JwtAccessTokenService;
import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;
import com.salesianostriana.dam.reusemarket.usuario.model.UsuarioRole;
import com.salesianostriana.dam.reusemarket.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtAccessTokenService jwtService;

    public JwtUserResponse register (RegisterRequest request) {

        if (usuarioRepository.existsByUsername(request.username())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre de usuario ya existe");
        }

        Usuario user = Usuario.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .email(request.email())
                .nombre(request.nombre())
                .roles(Set.of(UsuarioRole.USER))
                .build();

        usuarioRepository.save(user);

        return login(new LoginRequest(user.getUsername(), request.password()));
    }

    public JwtUserResponse login (LoginRequest request) {

        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        Usuario user = usuarioRepository.findByUsername(auth.getName()).get();
        String token = jwtService.generateAccessToken(user.getId().toString());

        return JwtUserResponse.builder()
                .username(user.getUsername())
                .email(user.getEmail())
                .roles(user.getRoles())
                .token(token)
                .build();
    }

}
