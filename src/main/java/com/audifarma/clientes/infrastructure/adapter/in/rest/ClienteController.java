package com.audifarma.clientes.infrastructure.adapter.in.rest;

import com.audifarma.clientes.domain.model.Cliente;
import com.audifarma.clientes.domain.model.Direccion;
import com.audifarma.clientes.domain.port.in.ClienteUseCase;
import com.audifarma.clientes.infrastructure.adapter.in.rest.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Adaptador de entrada (driving adapter) — controlador REST para la gestión de clientes.
 */
@RestController
@RequestMapping("/api/v1/clientes")
@Tag(name = "Clientes", description = "API para la gestión de clientes y sus direcciones")
public class ClienteController {

    private final ClienteUseCase clienteUseCase;

    public ClienteController(ClienteUseCase clienteUseCase) {
        this.clienteUseCase = clienteUseCase;
    }

    @Operation(summary = "Crear un nuevo cliente")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cliente creado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "409", description = "Ya existe un cliente con ese documento")
    })
    @PostMapping
    public ResponseEntity<ClienteResponse> crearCliente(@Valid @RequestBody ClienteRequest request) {
        Cliente cliente = toClienteDomain(null, request);
        Cliente creado = clienteUseCase.crearCliente(cliente);
        return ResponseEntity.status(HttpStatus.CREATED).body(ClienteResponse.from(creado));
    }

    @Operation(summary = "Actualizar un cliente existente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cliente actualizado exitosamente"),
            @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponse> actualizarCliente(
            @Parameter(description = "ID del cliente") @PathVariable Long id,
            @Valid @RequestBody ClienteRequest request) {
        Cliente cliente = toClienteDomain(id, request);
        Cliente actualizado = clienteUseCase.actualizarCliente(id, cliente);
        return ResponseEntity.ok(ClienteResponse.from(actualizado));
    }

    @Operation(summary = "Obtener un cliente por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cliente encontrado"),
            @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponse> obtenerClientePorId(
            @Parameter(description = "ID del cliente") @PathVariable Long id) {
        Cliente cliente = clienteUseCase.obtenerClientePorId(id);
        return ResponseEntity.ok(ClienteResponse.from(cliente));
    }

    @Operation(summary = "Obtener un cliente por número de documento")
    @ApiResponse(responseCode = "200", description = "Cliente encontrado")
    @GetMapping("/documento/{numeroDocumento}")
    public ResponseEntity<ClienteResponse> obtenerClientePorDocumento(
            @Parameter(description = "Número de documento") @PathVariable String numeroDocumento) {
        Cliente cliente = clienteUseCase.obtenerClientePorDocumento(numeroDocumento);
        return ResponseEntity.ok(ClienteResponse.from(cliente));
    }

    @Operation(summary = "Listar todos los clientes")
    @GetMapping
    public ResponseEntity<List<ClienteResponse>> listarClientes() {
        List<ClienteResponse> clientes = clienteUseCase.listarClientes().stream()
                .map(ClienteResponse::from)
                .toList();
        return ResponseEntity.ok(clientes);
    }

    @Operation(summary = "Agregar una dirección a un cliente")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Dirección agregada"),
            @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    })
    @PostMapping("/{clienteId}/direcciones")
    public ResponseEntity<ClienteResponse> agregarDireccion(
            @Parameter(description = "ID del cliente") @PathVariable Long clienteId,
            @Valid @RequestBody DireccionRequest request) {
        Direccion direccion = toDireccionDomain(null, request);
        Cliente actualizado = clienteUseCase.agregarDireccion(clienteId, direccion);
        return ResponseEntity.status(HttpStatus.CREATED).body(ClienteResponse.from(actualizado));
    }

    @Operation(summary = "Eliminar una dirección de un cliente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Dirección eliminada"),
            @ApiResponse(responseCode = "404", description = "Cliente o dirección no encontrada")
    })
    @DeleteMapping("/{clienteId}/direcciones/{direccionId}")
    public ResponseEntity<ClienteResponse> eliminarDireccion(
            @Parameter(description = "ID del cliente") @PathVariable Long clienteId,
            @Parameter(description = "ID de la dirección") @PathVariable Long direccionId) {
        Cliente actualizado = clienteUseCase.eliminarDireccion(clienteId, direccionId);
        return ResponseEntity.ok(ClienteResponse.from(actualizado));
    }

    // ---- Helpers de mapeo ----

    private Cliente toClienteDomain(Long id, ClienteRequest req) {
        return new Cliente(id, req.tipoDocumento(), req.numeroDocumento(),
                req.nombres(), req.apellidos(), req.email(),
                req.telefono(), req.fechaNacimiento(), null);
    }

    private Direccion toDireccionDomain(Long id, DireccionRequest req) {
        return new Direccion(id, req.tipo(), req.direccion(),
                req.ciudad(), req.departamento(), req.codigoPostal());
    }
}
