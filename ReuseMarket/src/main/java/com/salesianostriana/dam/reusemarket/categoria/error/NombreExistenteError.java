package com.salesianostriana.dam.reusemarket.categoria.error;

public class NombreExistenteError extends RuntimeException {
    public NombreExistenteError(String message) {
        super(message);
    }
    public NombreExistenteError() {
        super();
    }
}
