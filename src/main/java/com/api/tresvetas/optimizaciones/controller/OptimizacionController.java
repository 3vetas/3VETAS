package com.api.tresvetas.optimizaciones.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.api.tresvetas.common.dto.ApiResponse;
import com.api.tresvetas.common.factory.ApiResponseFactory;
import com.api.tresvetas.optimizaciones.dto.patch.OptimizacionPatchDTO;
import com.api.tresvetas.optimizaciones.dto.request.OptimizacionRequestDTO;
import com.api.tresvetas.optimizaciones.dto.response.OptimizacionResponseDTO;
import com.api.tresvetas.optimizaciones.service.OptimizacionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Describe el controlador REST OptimizacionController del dominio optimizaciones y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Tag(name = "Optimizaciones", description = "Alternativas de distribución y aprovechamiento de tableros.")
@RestController
@RequiredArgsConstructor
public class OptimizacionController {

    private final OptimizacionService optimizacionService;

    @Operation(summary = "Listar las alternativas de optimización de un grupo de material", description = "Ruta: /tableros-proyecto/{tableroProyectoId}/optimizaciones. Requiere autenticación JWT y la autorización configurada por rol o titularidad para este recurso.", security = @SecurityRequirement(name = "JwtCookie"))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Recurso solicitado no encontrado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @GetMapping("/tableros-proyecto/{tableroProyectoId}/optimizaciones")
    @PreAuthorize("hasRole('ADMIN') or "
            + "@tableroProyectoServiceImpl.isOwner("
            + "#tableroProyectoId, principal.subject)")
    /**
     * Ejecuta la operación getAllOptimizaciones definida por este componente.
     * @param tableroProyectoId parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<List<OptimizacionResponseDTO>>>
            getAllOptimizaciones(
                    @PathVariable Integer tableroProyectoId,
                    HttpServletRequest request
            ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Optimizaciones obtenidas correctamente.",
                optimizacionService.getAllOptimizaciones(tableroProyectoId),
                request
        );
    }

    @Operation(summary = "Consultar optimizaciones por identificador", description = "Ruta: /optimizaciones/{id}. Requiere autenticación JWT. El acceso corresponde a ADMIN, al propietario o a PRODUCCION cuando la optimización forma parte de un pedido existente.", security = @SecurityRequirement(name = "JwtCookie"))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Recurso solicitado no encontrado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @GetMapping("/optimizaciones/{id}")
    @PreAuthorize("hasRole('ADMIN') or " +
            "@optimizacionServiceImpl.isOwner(#id, principal.subject) or " +
            "(hasRole('PRODUCCION') and " +
            "@pedidoServiceImpl.tienePedidoParaOptimizacion(#id))")
    /**
     * Devuelve la optimización a ADMIN, a su propietario o a PRODUCCION si forma parte de un pedido existente.
     * @param id identificador de la optimización
     * @param request solicitud HTTP
     * @return respuesta con la optimización
     */
    public ResponseEntity<ApiResponse<OptimizacionResponseDTO>>
            getOptimizacionById(
                    @PathVariable Integer id,
                    HttpServletRequest request
            ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Optimización obtenida correctamente.",
                optimizacionService.getOptimizacionById(id),
                request
        );
    }

    @Operation(summary = "Generar alternativas de optimización", description = "Ruta: /optimizaciones. Las solicitudes de modificación requieren el token CSRF en X-XSRF-TOKEN. Requiere autenticación JWT y la autorización configurada por rol o titularidad para este recurso.", parameters = @Parameter(name = "X-XSRF-TOKEN", in = ParameterIn.HEADER, required = true, description = "Token CSRF obtenido de la cookie XSRF-TOKEN y enviado en la cabecera X-XSRF-TOKEN."), security = @SecurityRequirement(name = "JwtCookie"))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Cuerpo ausente, JSON no válido o errores de validación", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Acceso denegado o token CSRF ausente o no válido", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto con el estado o los datos existentes", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @PostMapping("/optimizaciones")
    @PreAuthorize("@tableroProyectoServiceImpl.isOwner("
            + "#dto.tableroProyectoId, principal.subject)")
    /**
     * Ejecuta la operación create definida por este componente.
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<List<OptimizacionResponseDTO>>> create(
            @Valid @RequestBody OptimizacionRequestDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.CREATED,
                "Optimizaciones generadas correctamente.",
                optimizacionService.create(dto),
                request
        );
    }

    @Operation(summary = "Actualizar parcialmente optimizaciones", description = "Ruta: /optimizaciones/{id}. PATCH aplica una actualización parcial mediante el DTO correspondiente. Las solicitudes de modificación requieren el token CSRF en X-XSRF-TOKEN. Requiere autenticación JWT y la autorización configurada por rol o titularidad para este recurso.", parameters = @Parameter(name = "X-XSRF-TOKEN", in = ParameterIn.HEADER, required = true, description = "Token CSRF obtenido de la cookie XSRF-TOKEN y enviado en la cabecera X-XSRF-TOKEN."), security = @SecurityRequirement(name = "JwtCookie"))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Cuerpo ausente, JSON no válido o errores de validación", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Acceso denegado o token CSRF ausente o no válido", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Recurso solicitado no encontrado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto con el estado o los datos existentes", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @PatchMapping("/optimizaciones/{id}")
    @PreAuthorize("@optimizacionServiceImpl.isOwner(#id, principal.subject)")
    /**
     * Ejecuta la operación patch definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<OptimizacionResponseDTO>> patch(
            @PathVariable Integer id,
            @Valid @RequestBody OptimizacionPatchDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Optimización actualizada correctamente.",
                optimizacionService.patch(id, dto),
                request
        );
    }

    @Operation(summary = "Eliminar optimizaciones", description = "Ruta: /optimizaciones/{id}. Las solicitudes de modificación requieren el token CSRF en X-XSRF-TOKEN. Requiere autenticación JWT y la autorización configurada por rol o titularidad para este recurso.", parameters = @Parameter(name = "X-XSRF-TOKEN", in = ParameterIn.HEADER, required = true, description = "Token CSRF obtenido de la cookie XSRF-TOKEN y enviado en la cabecera X-XSRF-TOKEN."), security = @SecurityRequirement(name = "JwtCookie"))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "Operación completada sin cuerpo de respuesta"), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Acceso denegado o token CSRF ausente o no válido", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Recurso solicitado no encontrado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto con el estado o los datos existentes", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @DeleteMapping("/optimizaciones/{id}")
    @PreAuthorize("@optimizacionServiceImpl.isOwner(#id, principal.subject)")
    /**
     * Ejecuta la operación delete definida por este componente.
     * @param id parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        optimizacionService.delete(id);

        return ResponseEntity.noContent().build();
    }
}