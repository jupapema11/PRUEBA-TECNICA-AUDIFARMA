package com.audifarma.clientes.infrastructure.adapter.in.rest.dto;

import com.audifarma.clientes.domain.model.Direccion;
import com.audifarma.clientes.domain.model.TipoDireccion;

/**
 * DTO de respuesta para una dirección.
 * Usa record de Java 21.
 */
public record DireccionResponse(
        Long id,
        TipoDireccion tipo,
        String direccion,
        String ciudad,
        String departamento,
        String codigoPostal
) {
    public static DireccionResponse from(Direccion d) {
        return new DireccionResponse(
                d.getId(),
                d.getTipo(),
                d.getDireccion(),
                d.getCiudad(),
                d.getDepartamento(),
                d.getCodigoPostal()
        );
    }
}
