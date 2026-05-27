package com.audifarma.clientes.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Cliente - Dominio")
class ClienteTest {

    private Cliente crearClienteConDireccion() {
        Direccion dir = new Direccion(1L, TipoDireccion.CASA,
                "Calle 50", "Medellín", "Antioquia", null);
        return new Cliente(1L, TipoDocumento.CC, "99999999",
                "Ana", "García", "ana@email.com",
                null, LocalDate.of(1995, 6, 20), List.of(dir));
    }

    @Test
    @DisplayName("debe agregar dirección retornando nuevo cliente inmutable")
    void debeAgregarDireccion() {
        Cliente cliente = crearClienteConDireccion();
        Direccion nueva = new Direccion(2L, TipoDireccion.TRABAJO,
                "Carrera 10", "Bogotá", "Cundinamarca", "110111");

        Cliente actualizado = cliente.agregarDireccion(nueva);

        assertThat(actualizado.getDirecciones()).hasSize(2);
        assertThat(cliente.getDirecciones()).hasSize(1);
    }

    @Test
    @DisplayName("debe eliminar dirección existente")
    void debeEliminarDireccionExistente() {
        Cliente cliente = crearClienteConDireccion();

        Cliente actualizado = cliente.eliminarDireccion(1L);

        assertThat(actualizado.getDirecciones()).isEmpty();
    }

    @Test
    @DisplayName("debe lanzar excepción al eliminar dirección inexistente")
    void debeLanzarExcepcionAlEliminarDireccionInexistente() {
        Cliente cliente = crearClienteConDireccion();

        assertThatThrownBy(() -> cliente.eliminarDireccion(99L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("debe lanzar excepción si nombres es null")
    void debeLanzarExcepcionSiNombresEsNull() {
        assertThatThrownBy(() -> new Cliente(null, TipoDocumento.CC,
                "12345", null, "Apellido", "email@test.com",
                null, null, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("nombres");
    }

    @Test
    @DisplayName("equals y hashCode basados en id")
    void equalsYHashCode() {
        Cliente c1 = crearClienteConDireccion();
        Cliente c2 = new Cliente(1L, TipoDocumento.CE, "111",
                "Otro", "Apellido", "otro@email.com",
                null, null, null);

        assertThat(c1).isEqualTo(c2);
        assertThat(c1.hashCode()).isEqualTo(c2.hashCode());
    }
}
