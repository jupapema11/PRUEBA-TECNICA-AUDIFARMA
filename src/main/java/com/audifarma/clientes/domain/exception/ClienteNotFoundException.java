package com.audifarma.clientes.domain.exception;

public class ClienteNotFoundException extends RuntimeException {

    public ClienteNotFoundException(Long id) {
        super("No se encontró el cliente con id: " + id);
    }

    public ClienteNotFoundException(String numeroDocumento) {
        super("No se encontró el cliente con número de documento: " + numeroDocumento);
    }
}
