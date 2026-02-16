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

    public JwtUserResponse resgister (RegisterRequest request) {

        if (!request.getPassword().equals(request.getVerifyPassword()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Las contraseñas no coinciden");
        }

        if (usuarioRepository.existsByUsername(request.getUsername())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre de usuario ya existe");
        }

        Usuario user = new Usuario.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .nombre(request.getNombre())
                .apellidos(request.getApellidos())
                .avatar(request.getAvatar())
                .rol(UserRole.USER)
                .build();

        usuarioRepository.save(user);

        return login(new LoginRequest(user.getUsername(), request.getPassword()));
    }

    public JwtUserResponse login (LoginRequest request) {

        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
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
