package com.audifarma.clientes.infrastructure.adapter.out.persistence;

import com.audifarma.clientes.domain.exception.ClienteNotFoundException;
import com.audifarma.clientes.domain.model.Cliente;
import com.audifarma.clientes.domain.model.Direccion;
import com.audifarma.clientes.domain.model.TipoDireccion;
import com.audifarma.clientes.domain.model.TipoDocumento;
import com.audifarma.clientes.domain.port.out.ClienteRepositoryPort;
import com.audifarma.clientes.infrastructure.adapter.out.persistence.entity.ClienteEntity;
import com.audifarma.clientes.infrastructure.adapter.out.persistence.entity.DireccionEntity;
import com.audifarma.clientes.infrastructure.adapter.out.persistence.repository.ClienteJpaRepository;
import com.audifarma.clientes.infrastructure.adapter.out.persistence.repository.DireccionJpaRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Adaptador de salida (driven adapter) que implementa el puerto de repositorio
 * usando Spring Data JPA con base de datos H2.
 */
public class ClientePersistenceAdapter implements ClienteRepositoryPort {

    private final ClienteJpaRepository clienteJpaRepository;
    private final DireccionJpaRepository direccionJpaRepository;

    public ClientePersistenceAdapter(ClienteJpaRepository clienteJpaRepository,
                                     DireccionJpaRepository direccionJpaRepository) {
        this.clienteJpaRepository = clienteJpaRepository;
        this.direccionJpaRepository = direccionJpaRepository;
    }

    @Override
    public Cliente guardar(Cliente cliente) {
        ClienteEntity entity = toEntity(cliente);
        ClienteEntity saved = clienteJpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Cliente> buscarPorId(Long id) {
        return clienteJpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Cliente> buscarPorNumeroDocumento(String numeroDocumento) {
        return clienteJpaRepository.findByNumeroDocumento(numeroDocumento).map(this::toDomain);
    }

    @Override
    public List<Cliente> listarTodos() {
        return clienteJpaRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public boolean existePorNumeroDocumento(String numeroDocumento) {
        return clienteJpaRepository.existsByNumeroDocumento(numeroDocumento);
    }

    @Override
    public void eliminarDireccion(Long clienteId, Long direccionId) {
        DireccionEntity direccion = direccionJpaRepository.findById(direccionId)
                .orElseThrow(() -> new ClienteNotFoundException(
                        "Dirección con id %d no encontrada".formatted(direccionId)));
        if (!direccion.getCliente().getId().equals(clienteId)) {
            throw new IllegalArgumentException(
                    "La dirección %d no pertenece al cliente %d".formatted(direccionId, clienteId));
        }
        direccionJpaRepository.deleteById(direccionId);
    }

    // ---- Mappers ----

    private ClienteEntity toEntity(Cliente cliente) {
        ClienteEntity entity = new ClienteEntity();
        entity.setId(cliente.getId());
        entity.setTipoDocumento(cliente.getTipoDocumento());
        entity.setNumeroDocumento(cliente.getNumeroDocumento());
        entity.setNombres(cliente.getNombres());
        entity.setApellidos(cliente.getApellidos());
        entity.setEmail(cliente.getEmail());
        entity.setTelefono(cliente.getTelefono());
        entity.setFechaNacimiento(cliente.getFechaNacimiento());

        List<DireccionEntity> direccionEntities = new ArrayList<>();
        for (Direccion d : cliente.getDirecciones()) {
            DireccionEntity de = toEntity(d);
            de.setCliente(entity);
            direccionEntities.add(de);
        }
        entity.setDirecciones(direccionEntities);
        return entity;
    }

    private DireccionEntity toEntity(Direccion direccion) {
        DireccionEntity entity = new DireccionEntity();
        entity.setId(direccion.getId());
        entity.setTipo(direccion.getTipo());
        entity.setDireccion(direccion.getDireccion());
        entity.setCiudad(direccion.getCiudad());
        entity.setDepartamento(direccion.getDepartamento());
        entity.setCodigoPostal(direccion.getCodigoPostal());
        return entity;
    }

    private Cliente toDomain(ClienteEntity entity) {
        List<Direccion> direcciones = entity.getDirecciones().stream()
                .map(this::toDomain)
                .toList();
        return new Cliente(
                entity.getId(),
                entity.getTipoDocumento(),
                entity.getNumeroDocumento(),
                entity.getNombres(),
                entity.getApellidos(),
                entity.getEmail(),
                entity.getTelefono(),
                entity.getFechaNacimiento(),
                direcciones
        );
    }

    private Direccion toDomain(DireccionEntity entity) {
        return new Direccion(
                entity.getId(),
                entity.getTipo(),
                entity.getDireccion(),
                entity.getCiudad(),
                entity.getDepartamento(),
                entity.getCodigoPostal()
        );
    }
}
