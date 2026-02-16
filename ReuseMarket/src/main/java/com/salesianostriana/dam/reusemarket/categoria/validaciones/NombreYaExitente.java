package com.salesianostriana.dam.reusemarket.categoria.validaciones;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ValidarNombre.class)
@Target({ ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface NombreYaExitente {

    String message() default "El nombre que has introducido ya esta en uso";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

}
