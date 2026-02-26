package com.salesianostriana.dam.reusemarket.error;

import com.salesianostriana.dam.reusemarket.categoria.error.NombreExistenteError;
import com.salesianostriana.dam.reusemarket.mensaje.error.EscribirASiMismo;
import io.jsonwebtoken.JwtException;
import jakarta.persistence.EntityNotFoundException;
import org.apache.coyote.BadRequestException;
import org.jspecify.annotations.Nullable;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(EntityNotFoundException.class)
    public ProblemDetail handleEntityNotFoundException(EntityNotFoundException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setTitle("Entidad no encontrada");
        
        return pd;
    }

    @ExceptionHandler(BadRequestException.class)
    public ProblemDetail handleBadRequestException(BadRequestException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        pd.setTitle("Parámetro invalido");
        return pd;
    }

    @ExceptionHandler(NombreExistenteError.class)
    public ProblemDetail handleBadRequestException(NombreExistenteError ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        pd.setTitle("Datos duplicados");
        return pd;
    }

    @ExceptionHandler(EscribirASiMismo.class)
    public ProblemDetail handleBadRequestException(EscribirASiMismo ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        pd.setTitle("Datos duplicados");
        return pd;
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Error de parámetros");
        List<ApiValidationSubError> subErrors = ex.getAllErrors()
                .stream()
                .map(ApiValidationSubError::from)
                .toList();
        pd.setProperty("invalid-params", subErrors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(pd);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ErrorResponse handleAuthenticationException(AuthenticationException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.getMessage());
        ErrorResponse response = ErrorResponse.builder(ex, pd)
                .header("WWW-Authenticate", "Bearer")
                .build();
        return response;
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handlerAccessDeniedException(AccessDeniedException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, ex.getMessage());
        return pd;
    }

    public ProblemDetail handleJwtException(JwtException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.getMessage());
        return pd;
    }

}
