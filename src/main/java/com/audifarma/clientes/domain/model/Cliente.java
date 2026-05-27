package com.audifarma.clientes.domain.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Entidad raíz de agregado del dominio de Clientes.
 * Encapsula la lógica de negocio para la gestión de clientes y sus direcciones.
 */
public final class Cliente {

    private final Long id;
    private final TipoDocumento tipoDocumento;
    private final String numeroDocumento;
    private final String nombres;
    private final String apellidos;
    private final String email;
    private final String telefono;
    private final LocalDate fechaNacimiento;
    private final List<Direccion> direcciones;

    public Cliente(Long id, TipoDocumento tipoDocumento, String numeroDocumento,
                   String nombres, String apellidos, String email,
                   String telefono, LocalDate fechaNacimiento, List<Direccion> direcciones) {
        this.id = id;
        this.tipoDocumento = Objects.requireNonNull(tipoDocumento, "El tipo de documento es obligatorio");
        this.numeroDocumento = Objects.requireNonNull(numeroDocumento, "El número de documento es obligatorio");
        this.nombres = Objects.requireNonNull(nombres, "Los nombres son obligatorios");
        this.apellidos = Objects.requireNonNull(apellidos, "Los apellidos son obligatorios");
        this.email = Objects.requireNonNull(email, "El email es obligatorio");
        this.telefono = telefono;
        this.fechaNacimiento = fechaNacimiento;
        this.direcciones = new ArrayList<>(direcciones != null ? direcciones : List.of());
    }

    public Long getId() { return id; }
    public TipoDocumento getTipoDocumento() { return tipoDocumento; }
    public String getNumeroDocumento() { return numeroDocumento; }
    public String getNombres() { return nombres; }
    public String getApellidos() { return apellidos; }
    public String getEmail() { return email; }
    public String getTelefono() { return telefono; }
    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public List<Direccion> getDirecciones() { return Collections.unmodifiableList(direcciones); }

    /** Agrega una dirección al cliente, lanzando excepción si ya existe por id. */
    public Cliente agregarDireccion(Direccion nuevaDireccion) {
        List<Direccion> nuevaLista = new ArrayList<>(direcciones);
        nuevaLista.add(nuevaDireccion);
        return new Cliente(id, tipoDocumento, numeroDocumento, nombres, apellidos,
                email, telefono, fechaNacimiento, nuevaLista);
    }

    /** Elimina una dirección por su id, lanzando excepción si no existe. */
    public Cliente eliminarDireccion(Long direccionId) {
        boolean existia = direcciones.stream().anyMatch(d -> Objects.equals(d.getId(), direccionId));
        if (!existia) {
            throw new IllegalArgumentException(
                    "La dirección con id %d no pertenece a este cliente".formatted(direccionId));
        }
        List<Direccion> nuevaLista = direcciones.stream()
                .filter(d -> !Objects.equals(d.getId(), direccionId))
                .toList();
        return new Cliente(id, tipoDocumento, numeroDocumento, nombres, apellidos,
                email, telefono, fechaNacimiento, nuevaLista);
    }

    public Cliente withId(Long newId) {
        return new Cliente(newId, tipoDocumento, numeroDocumento, nombres, apellidos,
                email, telefono, fechaNacimiento, direcciones);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cliente c)) return false;
        return Objects.equals(id, c.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "Cliente{id=%d, numeroDocumento='%s', nombres='%s %s'}"
                .formatted(id, numeroDocumento, nombres, apellidos);
    }
}
