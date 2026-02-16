package com.salesianostriana.dam.reusemarket.categoria.validaciones;


import com.salesianostriana.dam.reusemarket.categoria.repository.CategoriaRepository;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ValidarNombre implements ConstraintValidator<NombreYaExitente,String>{

    private final CategoriaRepository categoriaRepository;

    @Override
    public boolean isValid(String s, ConstraintValidatorContext constraintValidatorContext) {
        return !categoriaRepository.existsByNombre(s);
    }
}
