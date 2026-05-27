package com.audifarma.clientes.domain.port.out;

import com.audifarma.clientes.domain.model.Cliente;

import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida (driven port) que abstrae la persistencia de Clientes.
 */
public interface ClienteRepositoryPort {

    Cliente guardar(Cliente cliente);

    Optional<Cliente> buscarPorId(Long id);

    Optional<Cliente> buscarPorNumeroDocumento(String numeroDocumento);

    List<Cliente> listarTodos();

    boolean existePorNumeroDocumento(String numeroDocumento);

    void eliminarDireccion(Long clienteId, Long direccionId);
}
