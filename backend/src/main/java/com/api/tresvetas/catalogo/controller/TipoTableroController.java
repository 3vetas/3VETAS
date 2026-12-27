package com.api.tresvetas.catalogo.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.api.tresvetas.catalogo.dto.patch.TipoTableroPatchDTO;
import com.api.tresvetas.catalogo.dto.request.TipoTableroRequestDTO;
import com.api.tresvetas.catalogo.dto.response.TipoTableroResponseDTO;
import com.api.tresvetas.catalogo.dto.update.TipoTableroUpdateDTO;
import com.api.tresvetas.catalogo.service.TipoTableroService;
import com.api.tresvetas.common.dto.ApiResponse;
import com.api.tresvetas.common.factory.ApiResponseFactory;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Describe el controlador REST TipoTableroController del dominio catalogo y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Tag(name = "Catálogo · tipos de tablero", description = "Tipos de tablero disponibles.")
@RestController
@RequiredArgsConstructor
@RequestMapping("/tipos-tablero")
public class TipoTableroController {

    private final TipoTableroService tipoTableroService;

    @Operation(summary = "Listar tipos de tablero", description = "Ruta: /. Requiere autenticación JWT y la autorización configurada por rol o titularidad para este recurso.", security = @SecurityRequirement(name = "JwtCookie"))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @GetMapping
    /**
     * Ejecuta la operación getAllTiposTablero definida por este componente.
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<List<TipoTableroResponseDTO>>> getAllTiposTablero(
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Listado de tipos de tablero.",
                tipoTableroService.getAllTiposTablero(),
                request
        );
    }

    @Operation(summary = "Consultar tipos de tablero por identificador", description = "Ruta: /{id}. Requiere autenticación JWT y la autorización configurada por rol o titularidad para este recurso.", security = @SecurityRequirement(name = "JwtCookie"))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Recurso solicitado no encontrado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @GetMapping("/{id}")
    /**
     * Ejecuta la operación getTipoTableroById definida por este componente.
     * @param id parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<TipoTableroResponseDTO>> getTipoTableroById(
            @PathVariable Integer id,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Información del tipo de tablero.",
                tipoTableroService.getTipoTableroById(id),
                request
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PRODUCCION')")
    @Operation(summary = "Crear tipos de tablero", description = "Ruta: /. Requiere autenticación JWT y los permisos configurados para esta operación. Las solicitudes de modificación requieren el token CSRF en X-XSRF-TOKEN.", security = @SecurityRequirement(name = "JwtCookie"), parameters = @Parameter(name = "X-XSRF-TOKEN", in = ParameterIn.HEADER, required = true, description = "Token CSRF obtenido de la cookie XSRF-TOKEN y enviado en la cabecera X-XSRF-TOKEN."))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Cuerpo ausente, JSON no válido o errores de validación", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Acceso denegado o token CSRF ausente o no válido", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto con el estado o los datos existentes", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @PostMapping
    /**
     * Ejecuta la operación createTipoTablero definida por este componente.
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<TipoTableroResponseDTO>> createTipoTablero(
            @Valid @RequestBody TipoTableroRequestDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.CREATED,
                "Tipo de tablero creado correctamente.",
                tipoTableroService.create(dto),
                request
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar completamente tipos de tablero", description = "Ruta: /{id}. Requiere autenticación JWT y los permisos configurados para esta operación. PUT sustituye los datos editables mediante el DTO de actualización completa. Las solicitudes de modificación requieren el token CSRF en X-XSRF-TOKEN.", security = @SecurityRequirement(name = "JwtCookie"), parameters = @Parameter(name = "X-XSRF-TOKEN", in = ParameterIn.HEADER, required = true, description = "Token CSRF obtenido de la cookie XSRF-TOKEN y enviado en la cabecera X-XSRF-TOKEN."))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Cuerpo ausente, JSON no válido o errores de validación", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Acceso denegado o token CSRF ausente o no válido", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Recurso solicitado no encontrado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto con el estado o los datos existentes", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @PutMapping("/{id}")
    /**
     * Ejecuta la operación updateTipoTablero definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<TipoTableroResponseDTO>> updateTipoTablero(
            @PathVariable Integer id,
            @Valid @RequestBody TipoTableroUpdateDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Tipo de tablero actualizado correctamente.",
                tipoTableroService.update(id, dto),
                request
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar parcialmente tipos de tablero", description = "Ruta: /{id}. Requiere autenticación JWT y los permisos configurados para esta operación. PATCH aplica una actualización parcial mediante el DTO correspondiente. Las solicitudes de modificación requieren el token CSRF en X-XSRF-TOKEN.", security = @SecurityRequirement(name = "JwtCookie"), parameters = @Parameter(name = "X-XSRF-TOKEN", in = ParameterIn.HEADER, required = true, description = "Token CSRF obtenido de la cookie XSRF-TOKEN y enviado en la cabecera X-XSRF-TOKEN."))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Cuerpo ausente, JSON no válido o errores de validación", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Acceso denegado o token CSRF ausente o no válido", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Recurso solicitado no encontrado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto con el estado o los datos existentes", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @PatchMapping("/{id}")
    /**
     * Ejecuta la operación patchTipoTablero definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<TipoTableroResponseDTO>> patchTipoTablero(
            @PathVariable Integer id,
            @Valid @RequestBody TipoTableroPatchDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Tipo de tablero actualizado correctamente.",
                tipoTableroService.patch(id, dto),
                request
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar tipos de tablero", description = "Ruta: /{id}. Requiere autenticación JWT y los permisos configurados para esta operación. Las solicitudes de modificación requieren el token CSRF en X-XSRF-TOKEN.", security = @SecurityRequirement(name = "JwtCookie"), parameters = @Parameter(name = "X-XSRF-TOKEN", in = ParameterIn.HEADER, required = true, description = "Token CSRF obtenido de la cookie XSRF-TOKEN y enviado en la cabecera X-XSRF-TOKEN."))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "Operación completada sin cuerpo de respuesta"), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Acceso denegado o token CSRF ausente o no válido", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Recurso solicitado no encontrado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto con el estado o los datos existentes", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @DeleteMapping("/{id}")
    /**
     * Ejecuta la operación deleteTipoTablero definida por este componente.
     * @param id parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<Void> deleteTipoTablero(
            @PathVariable Integer id
    ) {
        tipoTableroService.delete(id);

        return ResponseEntity.noContent().build();
    }
}