package com.api.tresvetas.usuarios.controller;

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
import com.api.tresvetas.usuarios.dto.patch.PersonaPatchDTO;
import com.api.tresvetas.usuarios.dto.response.PersonaResponseDTO;
import com.api.tresvetas.usuarios.dto.update.PersonaUpdateDTO;
import com.api.tresvetas.usuarios.service.PersonaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Representa controlador REST PersonaController del dominio usuarios. Su comportamiento se define por sus operaciones y relaciones declaradas en esta clase.
 *
 * @author Jabier Zurro Aduriz
 */
@Tag(name = "Personas", description = "Datos personales vinculados a cuentas.")
@RestController
@RequiredArgsConstructor
@RequestMapping("/personas")
public class PersonaController {

    private final PersonaService personaService;

    @PreAuthorize("hasRole('ADMIN') or @personaServiceImpl.isOwner(#id, principal.subject) or (hasRole('PRODUCCION') and @pedidoServiceImpl.tienePedidoParaPersona(#id))")
    @Operation(summary = "Consultar personas por identificador", description = "Ruta: /{id}. Requiere autenticación JWT. El acceso corresponde a ADMIN, al propietario o a PRODUCCION cuando la persona está asociada a un pedido existente.", security = @SecurityRequirement(name = "JwtCookie"))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Acceso denegado o token CSRF ausente o no válido", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Recurso solicitado no encontrado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @GetMapping("/{id}")
    /**
     * Devuelve los datos personales a ADMIN, al propietario o a PRODUCCION si existe un pedido asociado.
     * @param id identificador de la persona
     * @param request solicitud HTTP
     * @return respuesta con los datos personales
     */
    public ResponseEntity<ApiResponse<PersonaResponseDTO>> getPersonaById(
            @PathVariable Integer id,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Información de la persona.",
                personaService.getPersonById(id),
                request
        );
    }

    @PreAuthorize("hasRole('ADMIN') or @personaServiceImpl.isOwner(#id, principal.subject)")
    @Operation(summary = "Actualizar completamente personas", description = "Ruta: /{id}. Requiere autenticación JWT y los permisos configurados para esta operación. PUT sustituye los datos editables mediante el DTO de actualización completa. Las solicitudes de modificación requieren el token CSRF en X-XSRF-TOKEN.", security = @SecurityRequirement(name = "JwtCookie"), parameters = @Parameter(name = "X-XSRF-TOKEN", in = ParameterIn.HEADER, required = true, description = "Token CSRF obtenido de la cookie XSRF-TOKEN y enviado en la cabecera X-XSRF-TOKEN."))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Cuerpo ausente, JSON no válido o errores de validación", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Acceso denegado o token CSRF ausente o no válido", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Recurso solicitado no encontrado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto con el estado o los datos existentes", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @PutMapping("/{id}")
    /**
     * Ejecuta la operación updatePersona definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<PersonaResponseDTO>> updatePersona(
            @PathVariable Integer id,
            @Valid @RequestBody PersonaUpdateDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Datos personales actualizados correctamente.",
                personaService.update(id, dto),
                request
        );
    }

    @PreAuthorize("hasRole('ADMIN') or @personaServiceImpl.isOwner(#id, principal.subject)")
    @Operation(summary = "Actualizar parcialmente personas", description = "Ruta: /{id}. Requiere autenticación JWT y los permisos configurados para esta operación. PATCH aplica una actualización parcial mediante el DTO correspondiente. Las solicitudes de modificación requieren el token CSRF en X-XSRF-TOKEN.", security = @SecurityRequirement(name = "JwtCookie"), parameters = @Parameter(name = "X-XSRF-TOKEN", in = ParameterIn.HEADER, required = true, description = "Token CSRF obtenido de la cookie XSRF-TOKEN y enviado en la cabecera X-XSRF-TOKEN."))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Cuerpo ausente, JSON no válido o errores de validación", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Acceso denegado o token CSRF ausente o no válido", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Recurso solicitado no encontrado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto con el estado o los datos existentes", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @PatchMapping("/{id}")
    /**
     * Ejecuta la operación patchPersona definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<PersonaResponseDTO>> patchPersona(
            @PathVariable Integer id,
            @Valid @RequestBody PersonaPatchDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Datos personales actualizados correctamente.",
                personaService.patch(id, dto),
                request
        );
    }
}