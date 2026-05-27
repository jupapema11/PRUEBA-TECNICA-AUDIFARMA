package com.audifarma.clientes.infrastructure.adapter.in.rest;

import com.audifarma.clientes.infrastructure.adapter.in.rest.dto.ClienteRequest;
import com.audifarma.clientes.infrastructure.adapter.in.rest.dto.DireccionRequest;
import com.audifarma.clientes.domain.model.TipoDocumento;
import com.audifarma.clientes.domain.model.TipoDireccion;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("ClienteController - Tests de Integración")
class ClienteControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static Long clienteIdCreado;

    @Test
    @Order(1)
    @DisplayName("POST /api/v1/clientes - debe crear un cliente exitosamente")
    void debeCrearClienteExitosamente() throws Exception {
        ClienteRequest request = new ClienteRequest(
                TipoDocumento.CC,
                "10001234",
                "María",
                "López",
                "maria.lopez@email.com",
                "3101234567",
                LocalDate.of(1992, 3, 10)
        );

        MvcResult result = mockMvc.perform(post("/api/v1/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombres").value("María"))
                .andExpect(jsonPath("$.apellidos").value("López"))
                .andExpect(jsonPath("$.numeroDocumento").value("10001234"))
                .andExpect(jsonPath("$.direcciones").isArray())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        clienteIdCreado = objectMapper.readTree(body).get("id").asLong();
    }

    @Test
    @Order(2)
    @DisplayName("POST /api/v1/clientes - debe retornar 409 cuando el documento ya existe")
    void debeRetornar409CuandoDocumentoYaExiste() throws Exception {
        ClienteRequest request = new ClienteRequest(
                TipoDocumento.CC,
                "10001234",
                "Otro", "Apellido",
                "otro@email.com",
                null, null
        );

        mockMvc.perform(post("/api/v1/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    @Order(3)
    @DisplayName("POST /api/v1/clientes - debe retornar 400 cuando datos son inválidos")
    void debeRetornar400CuandoDatosInvalidos() throws Exception {
        String requestInvalido = """
                {
                    "tipoDocumento": "CC",
                    "nombres": "Test"
                }
                """;

        mockMvc.perform(post("/api/v1/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @Order(4)
    @DisplayName("GET /api/v1/clientes/{id} - debe obtener cliente por id")
    void debeObtenerClientePorId() throws Exception {
        mockMvc.perform(get("/api/v1/clientes/{id}", clienteIdCreado))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(clienteIdCreado))
                .andExpect(jsonPath("$.nombres").value("María"));
    }

    @Test
    @Order(5)
    @DisplayName("GET /api/v1/clientes/{id} - debe retornar 404 cuando no existe")
    void debeRetornar404CuandoClienteNoExiste() throws Exception {
        mockMvc.perform(get("/api/v1/clientes/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @Order(6)
    @DisplayName("GET /api/v1/clientes/documento/{numero} - debe obtener cliente por documento")
    void debeObtenerClientePorDocumento() throws Exception {
        mockMvc.perform(get("/api/v1/clientes/documento/10001234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numeroDocumento").value("10001234"));
    }

    @Test
    @Order(7)
    @DisplayName("GET /api/v1/clientes - debe listar todos los clientes")
    void debeListarTodosLosClientes() throws Exception {
        mockMvc.perform(get("/api/v1/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    @Order(8)
    @DisplayName("PUT /api/v1/clientes/{id} - debe actualizar el cliente")
    void debeActualizarCliente() throws Exception {
        ClienteRequest request = new ClienteRequest(
                TipoDocumento.CC,
                "10001234",
                "María Camila",
                "López García",
                "maria.camila@email.com",
                "3109999999",
                LocalDate.of(1992, 3, 10)
        );

        mockMvc.perform(put("/api/v1/clientes/{id}", clienteIdCreado)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombres").value("María Camila"))
                .andExpect(jsonPath("$.apellidos").value("López García"));
    }

    @Test
    @Order(9)
    @DisplayName("POST /api/v1/clientes/{id}/direcciones - debe agregar dirección")
    void debeAgregarDireccion() throws Exception {
        DireccionRequest request = new DireccionRequest(
                TipoDireccion.CASA,
                "Carrera 45 #20-30",
                "Medellín",
                "Antioquia",
                "050001"
        );

        mockMvc.perform(post("/api/v1/clientes/{clienteId}/direcciones", clienteIdCreado)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.direcciones").isArray())
                .andExpect(jsonPath("$.direcciones", hasSize(1)))
                .andExpect(jsonPath("$.direcciones[0].ciudad").value("Medellín"));
    }

    @Test
    @Order(10)
    @DisplayName("DELETE /api/v1/clientes/{id}/direcciones/{dirId} - debe eliminar dirección")
    void debeEliminarDireccion() throws Exception {
        // Primero obtenemos el cliente para conocer el id de la dirección
        MvcResult result = mockMvc.perform(get("/api/v1/clientes/{id}", clienteIdCreado))
                .andExpect(status().isOk())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        Long direccionId = objectMapper.readTree(body)
                .get("direcciones").get(0).get("id").asLong();

        mockMvc.perform(delete("/api/v1/clientes/{clienteId}/direcciones/{direccionId}",
                        clienteIdCreado, direccionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.direcciones").isArray())
                .andExpect(jsonPath("$.direcciones", hasSize(0)));
    }

    @Test
    @Order(11)
    @DisplayName("GET /actuator/health - debe retornar estado UP")
    void debeRetornarHealthUp() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
