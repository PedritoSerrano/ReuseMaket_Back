package com.salesianostriana.dam.reusemarket.mensaje.error;

public class EscribirASiMismo extends RuntimeException {
    public EscribirASiMismo(String message) {
        super(message);
    }
    public EscribirASiMismo() {
        super();
    }
}
