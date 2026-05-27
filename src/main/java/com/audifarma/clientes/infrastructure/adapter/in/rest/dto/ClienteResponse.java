package com.audifarma.clientes.infrastructure.adapter.in.rest.dto;

import com.audifarma.clientes.domain.model.Cliente;
import com.audifarma.clientes.domain.model.TipoDocumento;

import java.time.LocalDate;
import java.util.List;

/**
 * DTO de respuesta para un cliente con sus direcciones.
 * Usa record de Java 21.
 */
public record ClienteResponse(
        Long id,
        TipoDocumento tipoDocumento,
        String numeroDocumento,
        String nombres,
        String apellidos,
        String email,
        String telefono,
        LocalDate fechaNacimiento,
        List<DireccionResponse> direcciones
) {
    public static ClienteResponse from(Cliente c) {
        List<DireccionResponse> dirs = c.getDirecciones().stream()
                .map(DireccionResponse::from)
                .toList();
        return new ClienteResponse(
                c.getId(),
                c.getTipoDocumento(),
                c.getNumeroDocumento(),
                c.getNombres(),
                c.getApellidos(),
                c.getEmail(),
                c.getTelefono(),
                c.getFechaNacimiento(),
                dirs
        );
    }
}
