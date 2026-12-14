package com.api.tresvetas.catalogo.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.api.tresvetas.catalogo.dto.request.TableroRequestDTO;
import com.api.tresvetas.catalogo.dto.response.TableroResponseDTO;
import com.api.tresvetas.catalogo.service.TableroService;
import com.api.tresvetas.common.exception.base.ConflictException;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

@WebMvcTest(TableroController.class)
@AutoConfigureMockMvc(addFilters = false)
class TableroControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private TableroService tableroService;

    @Test
    @DisplayName("Devuelve el catálogo de tableros dentro de la respuesta común")
    void getAllTablerosDevuelveRespuestaApi() throws Exception {
        // Arrange
        TableroResponseDTO tablero = new TableroResponseDTO(1, 2, 3, 4, 5, "REF-01", "Tablero de prueba", new BigDecimal("25.00"), 6, true);
        when(tableroService.getAllTableros()).thenReturn(List.of(tablero));

        // Act & Assert
        mockMvc.perform(get("/tableros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Listado de tableros."))
                .andExpect(jsonPath("$.data[0].referencia").value("REF-01"));
    }

    @Test
    @DisplayName("Crea un tablero y responde con estado 201")
    void createTableroRespondeCreado() throws Exception {
        // Arrange
        TableroResponseDTO tablero = new TableroResponseDTO(1, 2, 3, 4, 5, "REF-01", "Tablero de prueba", new BigDecimal("25.00"), 0, true);
        when(tableroService.create(any(TableroRequestDTO.class))).thenReturn(tablero);
        String cuerpo = """
                {"tipoTableroId":2,"acabadoId":3,"formatoId":4,"grosorId":5,"referencia":"REF-01","descripcion":"Tablero de prueba","precioTablero":25.00,"activo":true}
                """;

        // Act & Assert
        mockMvc.perform(post("/tableros").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(1));
        verify(tableroService).create(any(TableroRequestDTO.class));
    }

    @Test
    @DisplayName("Rechaza un cuerpo que incumple las validaciones del DTO")
    void createTableroRechazaSolicitudInvalida() throws Exception {
        // Arrange
        String cuerpo = """
                {"tipoTableroId":0,"acabadoId":3,"formatoId":4,"grosorId":5,"referencia":"","precioTablero":-1}
                """;

        // Act & Assert
        mockMvc.perform(post("/tableros").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Traduce el conflicto del servicio a una respuesta HTTP 409")
    void createTableroRespondeConflicto() throws Exception {
        // Arrange
        when(tableroService.create(any(TableroRequestDTO.class))).thenThrow(new ConflictException("Referencia duplicada"));
        String cuerpo = """
                {"tipoTableroId":2,"acabadoId":3,"formatoId":4,"grosorId":5,"referencia":"REF-01","descripcion":"Tablero de prueba","precioTablero":25.00,"activo":true}
                """;

        // Act & Assert
        mockMvc.perform(post("/tableros").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isConflict());
    }
}