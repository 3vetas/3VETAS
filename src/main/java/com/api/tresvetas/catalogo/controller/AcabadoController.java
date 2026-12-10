package com.api.tresvetas.catalogo.controller;

import com.api.tresvetas.catalogo.dto.patch.AcabadoPatchDTO;
import com.api.tresvetas.catalogo.dto.request.AcabadoRequestDTO;
import com.api.tresvetas.catalogo.dto.response.AcabadoResponseDTO;
import com.api.tresvetas.catalogo.dto.update.AcabadoUpdateDTO;
import com.api.tresvetas.catalogo.service.AcabadoService;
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
 * Describe el controlador REST AcabadoController del dominio catalogo y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/acabados")
public class AcabadoController {

    private final AcabadoService acabadoService;

    @GetMapping
    /**
     * Ejecuta la operación getAllAcabados definida por este componente.
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<List<AcabadoResponseDTO>>> getAllAcabados(
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Listado de acabados.",
                acabadoService.getAllAcabados(),
                request
        );
    }

    @GetMapping("/{id}")
    /**
     * Ejecuta la operación getAcabadoById definida por este componente.
     * @param id parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<AcabadoResponseDTO>> getAcabadoById(
            @PathVariable Integer id,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Información del acabado.",
                acabadoService.getAcabadoById(id),
                request
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PRODUCCION')")
    @PostMapping
    /**
     * Ejecuta la operación createAcabado definida por este componente.
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<AcabadoResponseDTO>> createAcabado(
            @Valid @RequestBody AcabadoRequestDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.CREATED,
                "Acabado creado correctamente.",
                acabadoService.create(dto),
                request
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    /**
     * Ejecuta la operación updateAcabado definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<AcabadoResponseDTO>> updateAcabado(
            @PathVariable Integer id,
            @Valid @RequestBody AcabadoUpdateDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Acabado actualizado correctamente.",
                acabadoService.update(id, dto),
                request
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}")
    /**
     * Ejecuta la operación patchAcabado definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<AcabadoResponseDTO>> patchAcabado(
            @PathVariable Integer id,
            @Valid @RequestBody AcabadoPatchDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Acabado actualizado correctamente.",
                acabadoService.patch(id, dto),
                request
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    /**
     * Ejecuta la operación deleteAcabado definida por este componente.
     * @param id parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<Void> deleteAcabado(
            @PathVariable Integer id
    ) {
        acabadoService.delete(id);

        return ResponseEntity.noContent().build();
    }
}