package com.api.tresvetas.catalogo.controller;

import com.api.tresvetas.catalogo.dto.patch.TableroPatchDTO;
import com.api.tresvetas.catalogo.dto.request.TableroRequestDTO;
import com.api.tresvetas.catalogo.dto.response.TableroResponseDTO;
import com.api.tresvetas.catalogo.dto.update.TableroUpdateDTO;
import com.api.tresvetas.catalogo.service.TableroService;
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
 * Describe el controlador REST TableroController del dominio catalogo y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/tableros")
public class TableroController {

    private final TableroService tableroService;

    @GetMapping
    /**
     * Ejecuta la operación getAllTableros definida por este componente.
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<List<TableroResponseDTO>>> getAllTableros(
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Listado de tableros.",
                tableroService.getAllTableros(),
                request
        );
    }

    @GetMapping("/{id}")
    /**
     * Ejecuta la operación getTableroById definida por este componente.
     * @param id parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<TableroResponseDTO>> getTableroById(
            @PathVariable Integer id,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Información del tablero.",
                tableroService.getTableroById(id),
                request
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PRODUCCION')")
    @PostMapping
    /**
     * Ejecuta la operación createTablero definida por este componente.
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<TableroResponseDTO>> createTablero(
            @Valid @RequestBody TableroRequestDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.CREATED,
                "Tablero creado correctamente.",
                tableroService.create(dto),
                request
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    /**
     * Ejecuta la operación updateTablero definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<TableroResponseDTO>> updateTablero(
            @PathVariable Integer id,
            @Valid @RequestBody TableroUpdateDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Tablero actualizado correctamente.",
                tableroService.update(id, dto),
                request
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}")
    /**
     * Ejecuta la operación patchTablero definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<TableroResponseDTO>> patchTablero(
            @PathVariable Integer id,
            @Valid @RequestBody TableroPatchDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Tablero actualizado correctamente.",
                tableroService.patch(id, dto),
                request
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    /**
     * Ejecuta la operación deleteTablero definida por este componente.
     * @param id parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<Void> deleteTablero(
            @PathVariable Integer id
    ) {
        tableroService.delete(id);

        return ResponseEntity.noContent().build();
    }
}