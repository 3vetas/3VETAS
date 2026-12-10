package com.api.tresvetas.catalogo.controller;

import com.api.tresvetas.catalogo.dto.patch.FormatoPatchDTO;
import com.api.tresvetas.catalogo.dto.request.FormatoRequestDTO;
import com.api.tresvetas.catalogo.dto.response.FormatoResponseDTO;
import com.api.tresvetas.catalogo.dto.update.FormatoUpdateDTO;
import com.api.tresvetas.catalogo.service.FormatoService;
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
 * Describe el controlador REST FormatoController del dominio catalogo y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/formatos")
public class FormatoController {

    private final FormatoService formatoService;

    @GetMapping
    /**
     * Ejecuta la operación getAllFormatos definida por este componente.
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<List<FormatoResponseDTO>>> getAllFormatos(
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Listado de formatos.",
                formatoService.getAllFormatos(),
                request
        );
    }

    @GetMapping("/{id}")
    /**
     * Ejecuta la operación getFormatoById definida por este componente.
     * @param id parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<FormatoResponseDTO>> getFormatoById(
            @PathVariable Integer id,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Información del formato.",
                formatoService.getFormatoById(id),
                request
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PRODUCCION')")
    @PostMapping
    /**
     * Ejecuta la operación createFormato definida por este componente.
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<FormatoResponseDTO>> createFormato(
            @Valid @RequestBody FormatoRequestDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.CREATED,
                "Formato creado correctamente.",
                formatoService.create(dto),
                request
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    /**
     * Ejecuta la operación updateFormato definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<FormatoResponseDTO>> updateFormato(
            @PathVariable Integer id,
            @Valid @RequestBody FormatoUpdateDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Formato actualizado correctamente.",
                formatoService.update(id, dto),
                request
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}")
    /**
     * Ejecuta la operación patchFormato definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<FormatoResponseDTO>> patchFormato(
            @PathVariable Integer id,
            @Valid @RequestBody FormatoPatchDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Formato actualizado correctamente.",
                formatoService.patch(id, dto),
                request
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    /**
     * Ejecuta la operación deleteFormato definida por este componente.
     * @param id parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<Void> deleteFormato(
            @PathVariable Integer id
    ) {
        formatoService.delete(id);

        return ResponseEntity.noContent().build();
    }
}