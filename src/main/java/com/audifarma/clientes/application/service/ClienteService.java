package com.audifarma.clientes.application.service;

import com.audifarma.clientes.domain.exception.ClienteDuplicadoException;
import com.audifarma.clientes.domain.exception.ClienteNotFoundException;
import com.audifarma.clientes.domain.model.Cliente;
import com.audifarma.clientes.domain.model.Direccion;
import com.audifarma.clientes.domain.port.in.ClienteUseCase;
import com.audifarma.clientes.domain.port.out.ClienteRepositoryPort;

import java.util.List;

/**
 * Servicio de aplicación que implementa los casos de uso del dominio de Clientes.
 * Orquesta la lógica de negocio delegando la persistencia al puerto de salida.
 */
public class ClienteService implements ClienteUseCase {

    private final ClienteRepositoryPort clienteRepository;

    public ClienteService(ClienteRepositoryPort clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Override
    public Cliente crearCliente(Cliente cliente) {
        if (clienteRepository.existePorNumeroDocumento(cliente.getNumeroDocumento())) {
            throw new ClienteDuplicadoException(cliente.getNumeroDocumento());
        }
        return clienteRepository.guardar(cliente);
    }

    @Override
    public Cliente actualizarCliente(Long id, Cliente clienteActualizado) {
        Cliente existente = clienteRepository.buscarPorId(id)
                .orElseThrow(() -> new ClienteNotFoundException(id));

        // Si cambia el número de documento, verificar que no esté en uso por otro cliente
        if (!existente.getNumeroDocumento().equals(clienteActualizado.getNumeroDocumento())
                && clienteRepository.existePorNumeroDocumento(clienteActualizado.getNumeroDocumento())) {
            throw new ClienteDuplicadoException(clienteActualizado.getNumeroDocumento());
        }

        Cliente clienteConId = new Cliente(
                id,
                clienteActualizado.getTipoDocumento(),
                clienteActualizado.getNumeroDocumento(),
                clienteActualizado.getNombres(),
                clienteActualizado.getApellidos(),
                clienteActualizado.getEmail(),
                clienteActualizado.getTelefono(),
                clienteActualizado.getFechaNacimiento(),
                existente.getDirecciones()
        );

        return clienteRepository.guardar(clienteConId);
    }

    @Override
    public Cliente obtenerClientePorId(Long id) {
        return clienteRepository.buscarPorId(id)
                .orElseThrow(() -> new ClienteNotFoundException(id));
    }

    @Override
    public Cliente obtenerClientePorDocumento(String numeroDocumento) {
        return clienteRepository.buscarPorNumeroDocumento(numeroDocumento)
                .orElseThrow(() -> new ClienteNotFoundException(numeroDocumento));
    }

    @Override
    public List<Cliente> listarClientes() {
        return clienteRepository.listarTodos();
    }

    @Override
    public Cliente agregarDireccion(Long clienteId, Direccion direccion) {
        Cliente cliente = clienteRepository.buscarPorId(clienteId)
                .orElseThrow(() -> new ClienteNotFoundException(clienteId));
        Cliente clienteActualizado = cliente.agregarDireccion(direccion);
        return clienteRepository.guardar(clienteActualizado);
    }

    @Override
    public Cliente eliminarDireccion(Long clienteId, Long direccionId) {
        Cliente cliente = clienteRepository.buscarPorId(clienteId)
                .orElseThrow(() -> new ClienteNotFoundException(clienteId));
        clienteRepository.eliminarDireccion(clienteId, direccionId);
        Cliente clienteActualizado = cliente.eliminarDireccion(direccionId);
        return clienteActualizado;
    }
}
