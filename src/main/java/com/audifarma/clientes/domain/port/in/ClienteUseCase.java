package com.audifarma.clientes.domain.port.in;

import com.audifarma.clientes.domain.model.Cliente;
import com.audifarma.clientes.domain.model.Direccion;

import java.util.List;

/**
 * Puerto de entrada (driving port) que define los casos de uso del dominio de Clientes.
 */
public interface ClienteUseCase {

    Cliente crearCliente(Cliente cliente);

    Cliente actualizarCliente(Long id, Cliente cliente);

    Cliente obtenerClientePorId(Long id);

    Cliente obtenerClientePorDocumento(String numeroDocumento);

    List<Cliente> listarClientes();

    Cliente agregarDireccion(Long clienteId, Direccion direccion);

    Cliente eliminarDireccion(Long clienteId, Long direccionId);
}
