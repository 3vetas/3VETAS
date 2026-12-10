package com.api.tresvetas.pedidos.controller;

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
@RestController
@RequiredArgsConstructor
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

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