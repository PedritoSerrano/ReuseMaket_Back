package com.salesianostriana.dam.reusemarket.auth.service;

import com.salesianostriana.dam.reusemarket.auth.dto.JwtUserResponse;
import com.salesianostriana.dam.reusemarket.auth.dto.LoginRequest;
import com.salesianostriana.dam.reusemarket.auth.dto.RegisterRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtProvider jwtProvider;

    public JwtUserResponse register (RegisterRequest request) {

        if (!request.password().equals(request.verifyPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Las contraseñas no coinciden");
        }

        if (usuarioRepository.existsByUsername(request.username())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre de usuario ya existe");
        }

        Usuario user = new Usuario.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .email(request.email())
                .nombre(request.nombre())
                .apellidos(request.apellidos())
                .rol(UserRole.USER)
                .build();

        usuarioRepository.save(user);

        return login(new LoginRequest(user.getUsername(), request.password()));
    }

    public JwtUserResponse login (LoginRequest request) {

        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        Usuario user = (Usuario) auth.getPrincipal();
        String token = jwtProvider.generateToken(auth);

        return JwtUserResponse.builder()
                .username(user.getUsername())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .token(token)
                .build();
    }

}
