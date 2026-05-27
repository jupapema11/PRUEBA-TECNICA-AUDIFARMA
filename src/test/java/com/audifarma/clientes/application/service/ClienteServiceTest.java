package com.audifarma.clientes.application.service;

import com.audifarma.clientes.domain.exception.ClienteDuplicadoException;
import com.audifarma.clientes.domain.exception.ClienteNotFoundException;
import com.audifarma.clientes.domain.model.Cliente;
import com.audifarma.clientes.domain.model.Direccion;
import com.audifarma.clientes.domain.model.TipoDireccion;
import com.audifarma.clientes.domain.model.TipoDocumento;
import com.audifarma.clientes.domain.port.out.ClienteRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ClienteService - Casos de Uso")
class ClienteServiceTest {

    @Mock
    private ClienteRepositoryPort clienteRepository;

    @InjectMocks
    private ClienteService clienteService;

    private Cliente clienteBase;
    private Direccion direccionBase;

    @BeforeEach
    void setUp() {
        direccionBase = new Direccion(1L, TipoDireccion.CASA, "Calle 50 #30-10",
                "Medellín", "Antioquia", "050001");

        clienteBase = new Cliente(1L, TipoDocumento.CC, "12345678",
                "Juan", "Pérez", "juan@email.com",
                "3001234567", LocalDate.of(1990, 1, 15),
                List.of(direccionBase));
    }

    @Nested
    @DisplayName("Crear Cliente")
    class CrearClienteTests {

        @Test
        @DisplayName("debe crear un cliente cuando no existe duplicado")
        void debeCrearClienteCuandoNoExisteDuplicado() {
            when(clienteRepository.existePorNumeroDocumento("12345678")).thenReturn(false);
            when(clienteRepository.guardar(any(Cliente.class))).thenReturn(clienteBase);

            Cliente resultado = clienteService.crearCliente(clienteBase);

            assertThat(resultado).isNotNull();
            assertThat(resultado.getNumeroDocumento()).isEqualTo("12345678");
            verify(clienteRepository).guardar(clienteBase);
        }

        @Test
        @DisplayName("debe lanzar excepción cuando el documento ya existe")
        void debeLanzarExcepcionCuandoDocumentoYaExiste() {
            when(clienteRepository.existePorNumeroDocumento("12345678")).thenReturn(true);

            assertThatThrownBy(() -> clienteService.crearCliente(clienteBase))
                    .isInstanceOf(ClienteDuplicadoException.class)
                    .hasMessageContaining("12345678");

            verify(clienteRepository, never()).guardar(any());
        }
    }

    @Nested
    @DisplayName("Actualizar Cliente")
    class ActualizarClienteTests {

        @Test
        @DisplayName("debe actualizar el cliente cuando existe")
        void debeActualizarClienteCuandoExiste() {
            Cliente clienteActualizado = new Cliente(null, TipoDocumento.CC, "12345678",
                    "Juan Carlos", "Pérez", "juanc@email.com",
                    "3009876543", LocalDate.of(1990, 1, 15), null);
            Cliente esperado = new Cliente(1L, TipoDocumento.CC, "12345678",
                    "Juan Carlos", "Pérez", "juanc@email.com",
                    "3009876543", LocalDate.of(1990, 1, 15), List.of());

            when(clienteRepository.buscarPorId(1L)).thenReturn(Optional.of(clienteBase));
            when(clienteRepository.guardar(any(Cliente.class))).thenReturn(esperado);

            Cliente resultado = clienteService.actualizarCliente(1L, clienteActualizado);

            assertThat(resultado.getNombres()).isEqualTo("Juan Carlos");
        }

        @Test
        @DisplayName("debe lanzar excepción cuando el cliente no existe")
        void debeLanzarExcepcionCuandoClienteNoExiste() {
            when(clienteRepository.buscarPorId(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> clienteService.actualizarCliente(99L, clienteBase))
                    .isInstanceOf(ClienteNotFoundException.class)
                    .hasMessageContaining("99");
        }
    }

    @Nested
    @DisplayName("Obtener Cliente")
    class ObtenerClienteTests {

        @Test
        @DisplayName("debe retornar el cliente cuando existe por id")
        void debeRetornarClientePorId() {
            when(clienteRepository.buscarPorId(1L)).thenReturn(Optional.of(clienteBase));

            Cliente resultado = clienteService.obtenerClientePorId(1L);

            assertThat(resultado).isNotNull();
            assertThat(resultado.getId()).isEqualTo(1L);
        }

        @Test
        @DisplayName("debe lanzar excepción cuando no existe por id")
        void debeLanzarExcepcionCuandoNoExistePorId() {
            when(clienteRepository.buscarPorId(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> clienteService.obtenerClientePorId(99L))
                    .isInstanceOf(ClienteNotFoundException.class);
        }

        @Test
        @DisplayName("debe retornar el cliente cuando existe por documento")
        void debeRetornarClientePorDocumento() {
            when(clienteRepository.buscarPorNumeroDocumento("12345678")).thenReturn(Optional.of(clienteBase));

            Cliente resultado = clienteService.obtenerClientePorDocumento("12345678");

            assertThat(resultado.getNumeroDocumento()).isEqualTo("12345678");
        }

        @Test
        @DisplayName("debe listar todos los clientes")
        void debeListarTodosLosClientes() {
            when(clienteRepository.listarTodos()).thenReturn(List.of(clienteBase));

            List<Cliente> clientes = clienteService.listarClientes();

            assertThat(clientes).hasSize(1);
        }
    }

    @Nested
    @DisplayName("Gestión de Direcciones")
    class DireccionesTests {

        @Test
        @DisplayName("debe agregar dirección al cliente")
        void debeAgregarDireccion() {
            Direccion nuevaDireccion = new Direccion(null, TipoDireccion.TRABAJO,
                    "Carrera 80 #10-50", "Medellín", "Antioquia", "050020");
            Cliente clienteConDos = clienteBase.agregarDireccion(nuevaDireccion);

            when(clienteRepository.buscarPorId(1L)).thenReturn(Optional.of(clienteBase));
            when(clienteRepository.guardar(any())).thenReturn(clienteConDos);

            Cliente resultado = clienteService.agregarDireccion(1L, nuevaDireccion);

            assertThat(resultado.getDirecciones()).hasSize(2);
        }

        @Test
        @DisplayName("debe eliminar dirección del cliente")
        void debeEliminarDireccion() {
            Cliente clienteSinDirecciones = new Cliente(1L, TipoDocumento.CC, "12345678",
                    "Juan", "Pérez", "juan@email.com",
                    "3001234567", LocalDate.of(1990, 1, 15), List.of());

            when(clienteRepository.buscarPorId(1L)).thenReturn(Optional.of(clienteBase));
            doNothing().when(clienteRepository).eliminarDireccion(1L, 1L);

            Cliente resultado = clienteService.eliminarDireccion(1L, 1L);

            assertThat(resultado.getDirecciones()).isEmpty();
            verify(clienteRepository).eliminarDireccion(1L, 1L);
        }

        @Test
        @DisplayName("debe lanzar excepción al eliminar dirección de cliente inexistente")
        void debeLanzarExcepcionAlEliminarDireccionDeClienteInexistente() {
            when(clienteRepository.buscarPorId(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> clienteService.eliminarDireccion(99L, 1L))
                    .isInstanceOf(ClienteNotFoundException.class);
        }
    }
}
