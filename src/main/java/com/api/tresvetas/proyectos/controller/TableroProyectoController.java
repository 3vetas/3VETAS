package com.api.tresvetas.proyectos.controller;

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
import com.api.tresvetas.proyectos.dto.patch.TableroProyectoPatchDTO;
import com.api.tresvetas.proyectos.dto.request.TableroProyectoRequestDTO;
import com.api.tresvetas.proyectos.dto.response.TableroProyectoResponseDTO;
import com.api.tresvetas.proyectos.dto.update.TableroProyectoUpdateDTO;
import com.api.tresvetas.proyectos.service.TableroProyectoService;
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
import org.springframework.web.bind.annotation.RestController;

/**
 * Describe el controlador REST TableroProyectoController del dominio proyectos y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Tag(name = "Proyectos · grupos de material", description = "Grupos de material incluidos en proyectos.")
@RestController
@RequiredArgsConstructor
public class TableroProyectoController {

    private final TableroProyectoService tableroProyectoService;

    @Operation(summary = "Listar los grupos de material de un proyecto", description = "Ruta: /proyectos/{proyectoId}/tableros. Requiere autenticación JWT y la autorización configurada por rol o titularidad para este recurso.", security = @SecurityRequirement(name = "JwtCookie"))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Recurso solicitado no encontrado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @GetMapping("/proyectos/{proyectoId}/tableros")
    @PreAuthorize("hasRole('ADMIN') or @proyectoServiceImpl.isOwner(#proyectoId, principal.subject)")
    /**
     * Ejecuta la operación getAllTablerosProyecto definida por este componente.
     * @param proyectoId parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<List<TableroProyectoResponseDTO>>> getAllTablerosProyecto(
            @PathVariable Integer proyectoId,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Tableros del proyecto obtenidos correctamente.",
                tableroProyectoService.getAllTablerosProyecto(proyectoId),
                request
        );
    }

    @Operation(summary = "Consultar grupos de material por identificador", description = "Ruta: /tableros-proyecto/{id}. Requiere autenticación JWT y la autorización configurada por rol o titularidad para este recurso.", security = @SecurityRequirement(name = "JwtCookie"))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Recurso solicitado no encontrado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @GetMapping("/tableros-proyecto/{id}")
    @PreAuthorize("hasRole('ADMIN') or @tableroProyectoServiceImpl.isOwner(#id, principal.subject)")
    /**
     * Ejecuta la operación getTableroProyectoById definida por este componente.
     * @param id parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<TableroProyectoResponseDTO>> getTableroProyectoById(
            @PathVariable Integer id,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Tablero del proyecto obtenido correctamente.",
                tableroProyectoService.getTableroProyectoById(id),
                request
        );
    }

    @Operation(summary = "Crear grupos de material", description = "Ruta: /proyectos/{proyectoId}/tableros. Las solicitudes de modificación requieren el token CSRF en X-XSRF-TOKEN. Requiere autenticación JWT y la autorización configurada por rol o titularidad para este recurso.", parameters = @Parameter(name = "X-XSRF-TOKEN", in = ParameterIn.HEADER, required = true, description = "Token CSRF obtenido de la cookie XSRF-TOKEN y enviado en la cabecera X-XSRF-TOKEN."), security = @SecurityRequirement(name = "JwtCookie"))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Cuerpo ausente, JSON no válido o errores de validación", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Acceso denegado o token CSRF ausente o no válido", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Recurso solicitado no encontrado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto con el estado o los datos existentes", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @PostMapping("/proyectos/{proyectoId}/tableros")
    @PreAuthorize("@proyectoServiceImpl.isOwner(#proyectoId, principal.subject)")
    /**
     * Ejecuta la operación create definida por este componente.
     * @param proyectoId parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<TableroProyectoResponseDTO>> create(
            @PathVariable Integer proyectoId,
            @Valid @RequestBody TableroProyectoRequestDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.CREATED,
                "Tablero del proyecto creado correctamente.",
                tableroProyectoService.create(proyectoId, dto),
                request
        );
    }

    @Operation(summary = "Actualizar completamente grupos de material", description = "Ruta: /tableros-proyecto/{id}. PUT sustituye los datos editables mediante el DTO de actualización completa. Las solicitudes de modificación requieren el token CSRF en X-XSRF-TOKEN. Requiere autenticación JWT y la autorización configurada por rol o titularidad para este recurso.", parameters = @Parameter(name = "X-XSRF-TOKEN", in = ParameterIn.HEADER, required = true, description = "Token CSRF obtenido de la cookie XSRF-TOKEN y enviado en la cabecera X-XSRF-TOKEN."), security = @SecurityRequirement(name = "JwtCookie"))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Cuerpo ausente, JSON no válido o errores de validación", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Acceso denegado o token CSRF ausente o no válido", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Recurso solicitado no encontrado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto con el estado o los datos existentes", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @PutMapping("/tableros-proyecto/{id}")
    @PreAuthorize("@tableroProyectoServiceImpl.isOwner(#id, principal.subject)")
    /**
     * Ejecuta la operación update definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<TableroProyectoResponseDTO>> update(
            @PathVariable Integer id,
            @Valid @RequestBody TableroProyectoUpdateDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Tablero del proyecto actualizado correctamente.",
                tableroProyectoService.update(id, dto),
                request
        );
    }

    @Operation(summary = "Actualizar parcialmente grupos de material", description = "Ruta: /tableros-proyecto/{id}. PATCH aplica una actualización parcial mediante el DTO correspondiente. Las solicitudes de modificación requieren el token CSRF en X-XSRF-TOKEN. Requiere autenticación JWT y la autorización configurada por rol o titularidad para este recurso.", parameters = @Parameter(name = "X-XSRF-TOKEN", in = ParameterIn.HEADER, required = true, description = "Token CSRF obtenido de la cookie XSRF-TOKEN y enviado en la cabecera X-XSRF-TOKEN."), security = @SecurityRequirement(name = "JwtCookie"))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Cuerpo ausente, JSON no válido o errores de validación", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Acceso denegado o token CSRF ausente o no válido", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Recurso solicitado no encontrado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto con el estado o los datos existentes", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @PatchMapping("/tableros-proyecto/{id}")
    @PreAuthorize("@tableroProyectoServiceImpl.isOwner(#id, principal.subject)")
    /**
     * Ejecuta la operación patch definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<TableroProyectoResponseDTO>> patch(
            @PathVariable Integer id,
            @Valid @RequestBody TableroProyectoPatchDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Tablero del proyecto actualizado correctamente.",
                tableroProyectoService.patch(id, dto),
                request
        );
    }

    @Operation(summary = "Eliminar grupos de material", description = "Ruta: /tableros-proyecto/{id}. Las solicitudes de modificación requieren el token CSRF en X-XSRF-TOKEN. Requiere autenticación JWT y la autorización configurada por rol o titularidad para este recurso.", parameters = @Parameter(name = "X-XSRF-TOKEN", in = ParameterIn.HEADER, required = true, description = "Token CSRF obtenido de la cookie XSRF-TOKEN y enviado en la cabecera X-XSRF-TOKEN."), security = @SecurityRequirement(name = "JwtCookie"))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "Operación completada sin cuerpo de respuesta"), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Acceso denegado o token CSRF ausente o no válido", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Recurso solicitado no encontrado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto con el estado o los datos existentes", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @DeleteMapping("/tableros-proyecto/{id}")
    @PreAuthorize("@tableroProyectoServiceImpl.isOwner(#id, principal.subject)")
    /**
     * Ejecuta la operación delete definida por este componente.
     * @param id parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        tableroProyectoService.delete(id);

        return ResponseEntity.noContent().build();
    }
}