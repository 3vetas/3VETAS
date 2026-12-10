package com.api.tresvetas.catalogo.controller;

import com.api.tresvetas.catalogo.dto.patch.GrosorPatchDTO;
import com.api.tresvetas.catalogo.dto.request.GrosorRequestDTO;
import com.api.tresvetas.catalogo.dto.response.GrosorResponseDTO;
import com.api.tresvetas.catalogo.dto.update.GrosorUpdateDTO;
import com.api.tresvetas.catalogo.service.GrosorService;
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
 * Describe el controlador REST GrosorController del dominio catalogo y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/grosores")
public class GrosorController {

    private final GrosorService grosorService;

    @GetMapping
    /**
     * Ejecuta la operación getAllGrosores definida por este componente.
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<List<GrosorResponseDTO>>> getAllGrosores(
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Listado de grosores.",
                grosorService.getAllGrosores(),
                request
        );
    }

    @GetMapping("/{id}")
    /**
     * Ejecuta la operación getGrosorById definida por este componente.
     * @param id parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<GrosorResponseDTO>> getGrosorById(
            @PathVariable Integer id,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Información del grosor.",
                grosorService.getGrosorById(id),
                request
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PRODUCCION')")
    @PostMapping
    /**
     * Ejecuta la operación createGrosor definida por este componente.
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<GrosorResponseDTO>> createGrosor(
            @Valid @RequestBody GrosorRequestDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.CREATED,
                "Grosor creado correctamente.",
                grosorService.create(dto),
                request
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    /**
     * Ejecuta la operación updateGrosor definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<GrosorResponseDTO>> updateGrosor(
            @PathVariable Integer id,
            @Valid @RequestBody GrosorUpdateDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Grosor actualizado correctamente.",
                grosorService.update(id, dto),
                request
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}")
    /**
     * Ejecuta la operación patchGrosor definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<GrosorResponseDTO>> patchGrosor(
            @PathVariable Integer id,
            @Valid @RequestBody GrosorPatchDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Grosor actualizado correctamente.",
                grosorService.patch(id, dto),
                request
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    /**
     * Ejecuta la operación deleteGrosor definida por este componente.
     * @param id parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<Void> deleteGrosor(
            @PathVariable Integer id
    ) {
        grosorService.delete(id);

        return ResponseEntity.noContent().build();
    }
}