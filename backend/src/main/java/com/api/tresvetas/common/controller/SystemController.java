package com.api.tresvetas.common.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.api.tresvetas.common.dto.ApiInfoResponseDTO;
import com.api.tresvetas.common.dto.ApiResponse;
import com.api.tresvetas.common.dto.HealthResponseDTO;
import com.api.tresvetas.common.factory.ApiResponseFactory;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.health.actuate.endpoint.HealthEndpoint;
import org.springframework.boot.health.contributor.Status;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador de los endpoints públicos del sistema.
 *
 * @author Jabier Zurro Aduriz
 */
@Tag(name = "Sistema", description = "Estado e información de la API.")
@RestController
@RequestMapping("/system")
public class SystemController {

    private final HealthEndpoint healthEndpoint;

    @Value("${spring.application.name}")
    private String appName;

    @Value("${app.version}")
    private String appVersion;

    @Value("${app.description}")
    private String appDescription;

    @Value("${app.author}")
    private String appAuthor;

    public SystemController(HealthEndpoint healthEndpoint) {
        this.healthEndpoint = healthEndpoint;
    }

    @Operation(summary = "Consultar el estado de la API", description = "Ruta: /health.")
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @GetMapping("/health")
    /**
     * Ejecuta la operación getHealth definida por este componente.
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<HealthResponseDTO>> getHealth(
            HttpServletRequest request
    ) {
        Status status = healthEndpoint.health().getStatus();

        boolean operativo = Status.UP.equals(status);

        return ApiResponseFactory.build(
                operativo
                        ? HttpStatus.OK
                        : HttpStatus.SERVICE_UNAVAILABLE,
                operativo
                        ? "La API está operativa."
                        : "La API no está completamente operativa.",
                new HealthResponseDTO(status.getCode()),
                request
        );
    }

    @Operation(summary = "Consultar información de la API", description = "Ruta: /info.")
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @GetMapping("/info")
    /**
     * Ejecuta la operación getInfo definida por este componente.
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<ApiInfoResponseDTO>> getInfo(
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Información general de la API.",
                new ApiInfoResponseDTO(
                        appName,
                        appVersion,
                        appDescription,
                        appAuthor
                ),
                request
        );
    }
}