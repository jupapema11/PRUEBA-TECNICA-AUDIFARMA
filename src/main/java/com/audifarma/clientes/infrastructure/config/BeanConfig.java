package com.audifarma.clientes.infrastructure.config;

import com.audifarma.clientes.application.service.ClienteService;
import com.audifarma.clientes.domain.port.in.ClienteUseCase;
import com.audifarma.clientes.domain.port.out.ClienteRepositoryPort;
import com.audifarma.clientes.infrastructure.adapter.out.persistence.ClientePersistenceAdapter;
import com.audifarma.clientes.infrastructure.adapter.out.persistence.repository.ClienteJpaRepository;
import com.audifarma.clientes.infrastructure.adapter.out.persistence.repository.DireccionJpaRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de inyección de dependencias.
 * Conecta los puertos con sus adaptadores siguiendo la Arquitectura Hexagonal.
 */
@Configuration
public class BeanConfig {

    @Bean
    public ClienteRepositoryPort clienteRepositoryPort(
            ClienteJpaRepository clienteJpaRepository,
            DireccionJpaRepository direccionJpaRepository) {
        return new ClientePersistenceAdapter(clienteJpaRepository, direccionJpaRepository);
    }

    @Bean
    public ClienteUseCase clienteUseCase(ClienteRepositoryPort clienteRepositoryPort) {
        return new ClienteService(clienteRepositoryPort);
    }
}
