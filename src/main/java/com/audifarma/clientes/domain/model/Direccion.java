package com.audifarma.clientes.domain.model;

import java.util.Objects;

/**
 * Entidad de dominio que representa la dirección de un cliente.
 * Inmutable salvo por los setters necesarios para JPA en la capa de infraestructura.
 */
public final class Direccion {

    private final Long id;
    private final TipoDireccion tipo;
    private final String direccion;
    private final String ciudad;
    private final String departamento;
    private final String codigoPostal;

    public Direccion(Long id, TipoDireccion tipo, String direccion,
                     String ciudad, String departamento, String codigoPostal) {
        this.id = id;
        this.tipo = Objects.requireNonNull(tipo, "El tipo de dirección es obligatorio");
        this.direccion = Objects.requireNonNull(direccion, "La dirección es obligatoria");
        this.ciudad = Objects.requireNonNull(ciudad, "La ciudad es obligatoria");
        this.departamento = Objects.requireNonNull(departamento, "El departamento es obligatorio");
        this.codigoPostal = codigoPostal;
    }

    public Long getId() { return id; }
    public TipoDireccion getTipo() { return tipo; }
    public String getDireccion() { return direccion; }
    public String getCiudad() { return ciudad; }
    public String getDepartamento() { return departamento; }
    public String getCodigoPostal() { return codigoPostal; }

    public Direccion withId(Long newId) {
        return new Direccion(newId, tipo, direccion, ciudad, departamento, codigoPostal);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Direccion d)) return false;
        return Objects.equals(id, d.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "Direccion{id=%d, tipo=%s, ciudad=%s}".formatted(id, tipo, ciudad);
    }
}
