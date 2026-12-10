package com.api.tresvetas.catalogo.controller;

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
@RestController
@RequiredArgsConstructor
@RequestMapping("/tipos-tablero")
public class TipoTableroController {

    private final TipoTableroService tipoTableroService;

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