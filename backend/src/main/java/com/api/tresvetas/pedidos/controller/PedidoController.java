package com.api.tresvetas.pedidos.controller;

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
import com.api.tresvetas.pedidos.dto.patch.PedidoPatchDTO;
import com.api.tresvetas.pedidos.dto.request.PedidoRequestDTO;
import com.api.tresvetas.pedidos.dto.response.PedidoResponseDTO;
import com.api.tresvetas.pedidos.dto.update.PedidoUpdateDTO;
import com.api.tresvetas.pedidos.service.PedidoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Describe el controlador REST PedidoController del dominio pedidos y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Tag(name = "Pedidos", description = "Pedidos y sus estados.")
@RestController
@RequiredArgsConstructor
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    @Operation(summary = "Listar pedidos", description = "Ruta: /. Requiere autenticación JWT y la autorización configurada por rol o titularidad para este recurso.", security = @SecurityRequirement(name = "JwtCookie"))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PRODUCCION')")
    /**
     * Ejecuta la operación getAllPedidos definida por este componente.
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<List<PedidoResponseDTO>>> getAllPedidos(
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Pedidos obtenidos correctamente.",
                pedidoService.getAllPedidos(),
                request
        );
    }

    @Operation(summary = "Listar los pedidos propios", description = "Ruta: /mis-pedidos. Requiere autenticación JWT y la autorización configurada por rol o titularidad para este recurso.", security = @SecurityRequirement(name = "JwtCookie"))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @GetMapping("/mis-pedidos")
    @PreAuthorize("hasRole('USUARIO')")
    /**
     * Ejecuta la operación getPedidosByUsuario definida por este componente.
     * @param jwt parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<List<PedidoResponseDTO>>> getPedidosByUsuario(
            @AuthenticationPrincipal Jwt jwt,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Pedidos del usuario obtenidos correctamente.",
                pedidoService.getPedidosByUsuario(jwt.getSubject()),
                request
        );
    }

    @Operation(summary = "Consultar pedidos por identificador", description = "Ruta: /{id}. Requiere autenticación JWT y la autorización configurada por rol o titularidad para este recurso.", security = @SecurityRequirement(name = "JwtCookie"))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Recurso solicitado no encontrado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRODUCCION') or "
            + "@pedidoServiceImpl.isOwner(#id, principal.subject)")
    /**
     * Ejecuta la operación getPedidoById definida por este componente.
     * @param id parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<PedidoResponseDTO>> getPedidoById(
            @PathVariable Integer id,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Pedido obtenido correctamente.",
                pedidoService.getPedidoById(id),
                request
        );
    }

    @Operation(summary = "Crear pedidos", description = "Ruta: /. Las solicitudes de modificación requieren el token CSRF en X-XSRF-TOKEN. Requiere autenticación JWT y la autorización configurada por rol o titularidad para este recurso.", parameters = @Parameter(name = "X-XSRF-TOKEN", in = ParameterIn.HEADER, required = true, description = "Token CSRF obtenido de la cookie XSRF-TOKEN y enviado en la cabecera X-XSRF-TOKEN."), security = @SecurityRequirement(name = "JwtCookie"))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Cuerpo ausente, JSON no válido o errores de validación", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Acceso denegado o token CSRF ausente o no válido", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto con el estado o los datos existentes", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @PostMapping
    @PreAuthorize("hasRole('USUARIO')")
    /**
     * Ejecuta la operación create definida por este componente.
     * @param jwt parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<PedidoResponseDTO>> create(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody PedidoRequestDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.CREATED,
                "Pedido formalizado correctamente.",
                pedidoService.create(jwt.getSubject(), dto),
                request
        );
    }

    @Operation(summary = "Actualizar completamente pedidos", description = "Ruta: /{id}. PUT sustituye los datos editables mediante el DTO de actualización completa. Las solicitudes de modificación requieren el token CSRF en X-XSRF-TOKEN. Requiere autenticación JWT y la autorización configurada por rol o titularidad para este recurso.", parameters = @Parameter(name = "X-XSRF-TOKEN", in = ParameterIn.HEADER, required = true, description = "Token CSRF obtenido de la cookie XSRF-TOKEN y enviado en la cabecera X-XSRF-TOKEN."), security = @SecurityRequirement(name = "JwtCookie"))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Cuerpo ausente, JSON no válido o errores de validación", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Acceso denegado o token CSRF ausente o no válido", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Recurso solicitado no encontrado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto con el estado o los datos existentes", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('USUARIO') and "
            + "@pedidoServiceImpl.isOwner(#id, principal.subject)")
    /**
     * Ejecuta la operación update definida por este componente.
     * @param id parámetro de la operación
     * @param jwt parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<PedidoResponseDTO>> update(
            @PathVariable Integer id,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody PedidoUpdateDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Pedido actualizado correctamente.",
                pedidoService.update(id, jwt.getSubject(), dto),
                request
        );
    }

    @Operation(summary = "Actualizar parcialmente pedidos", description = "Ruta: /{id}. PATCH aplica una actualización parcial mediante el DTO correspondiente. Las solicitudes de modificación requieren el token CSRF en X-XSRF-TOKEN. Requiere autenticación JWT y la autorización configurada por rol o titularidad para este recurso.", parameters = @Parameter(name = "X-XSRF-TOKEN", in = ParameterIn.HEADER, required = true, description = "Token CSRF obtenido de la cookie XSRF-TOKEN y enviado en la cabecera X-XSRF-TOKEN."), security = @SecurityRequirement(name = "JwtCookie"))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Cuerpo ausente, JSON no válido o errores de validación", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Acceso denegado o token CSRF ausente o no válido", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Recurso solicitado no encontrado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto con el estado o los datos existentes", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('PRODUCCION') or "
            + "(hasRole('USUARIO') and "
            + "@pedidoServiceImpl.isOwner(#id, principal.subject))")
    /**
     * Ejecuta la operación patch definida por este componente.
     * @param id parámetro de la operación
     * @param jwt parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<PedidoResponseDTO>> patch(
            @PathVariable Integer id,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody PedidoPatchDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Pedido actualizado correctamente.",
                pedidoService.patch(id, jwt.getSubject(), dto),
                request
        );
    }
}