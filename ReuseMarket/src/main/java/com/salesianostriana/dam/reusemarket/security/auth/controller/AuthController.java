package com.salesianostriana.dam.reusemarket.security.auth.controller;

import com.salesianostriana.dam.reusemarket.security.auth.dto.JwtUserResponse;
import com.salesianostriana.dam.reusemarket.security.auth.dto.LoginRequest;
import com.salesianostriana.dam.reusemarket.security.auth.dto.RegisterRequest;
import com.salesianostriana.dam.reusemarket.security.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<JwtUserResponse> register(
            @RequestPart("nuevoUsuario") @Valid RegisterRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        JwtUserResponse response = authService.register(request, file);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<JwtUserResponse> login (@Valid @RequestBody LoginRequest request){
        return ResponseEntity.ok(authService.login(request));
    }
}
