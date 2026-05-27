package com.audifarma.clientes.domain.exception;

public class ClienteDuplicadoException extends RuntimeException {

    public ClienteDuplicadoException(String numeroDocumento) {
        super("Ya existe un cliente con el número de documento: " + numeroDocumento);
    }
}
