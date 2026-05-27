package com.audifarma.clientes.infrastructure.adapter.in.rest.dto;

import com.audifarma.clientes.domain.model.TipoDireccion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO de entrada para una dirección.
 * Usa record de Java 21 para inmutabilidad.
 */
public record DireccionRequest(

        @NotNull(message = "El tipo de dirección es obligatorio")
        TipoDireccion tipo,

        @NotBlank(message = "La dirección es obligatoria")
        String direccion,

        @NotBlank(message = "La ciudad es obligatoria")
        String ciudad,

        @NotBlank(message = "El departamento es obligatorio")
        String departamento,

        String codigoPostal
) {}
