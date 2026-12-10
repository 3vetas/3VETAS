package com.api.tresvetas.usuarios.controller;

import com.api.tresvetas.common.dto.ApiResponse;
import com.api.tresvetas.common.factory.ApiResponseFactory;
import com.api.tresvetas.usuarios.dto.patch.DireccionPatchDTO;
import com.api.tresvetas.usuarios.dto.request.DireccionRequestDTO;
import com.api.tresvetas.usuarios.dto.response.DireccionResponseDTO;
import com.api.tresvetas.usuarios.dto.update.DireccionUpdateDTO;
import com.api.tresvetas.usuarios.service.DireccionService;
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
 * Representa controlador REST DireccionController del dominio usuarios. Su comportamiento se define por sus operaciones y relaciones declaradas en esta clase.
 *
 * @author Jabier Zurro Aduriz
 */
@RestController
@RequiredArgsConstructor
public class DireccionController {

    private final DireccionService direccionService;

    @PreAuthorize("hasRole('ADMIN') or @personaServiceImpl.isOwner(#personaId, principal.subject)")
    @GetMapping("/personas/{personaId}/direcciones")
    /**
     * Ejecuta la operación getAllAddresses definida por este componente.
     * @param personaId parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<List<DireccionResponseDTO>>> getAllAddresses(
            @PathVariable Integer personaId,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Listado de direcciones.",
                direccionService.getAllAddresses(personaId),
                request
        );
    }

    @PreAuthorize("hasRole('ADMIN') or @direccionServiceImpl.isOwner(#id, principal.subject)")
    @GetMapping("/direcciones/{id}")
    /**
     * Ejecuta la operación getAddressById definida por este componente.
     * @param id parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<DireccionResponseDTO>> getAddressById(
            @PathVariable Integer id,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Información de la dirección.",
                direccionService.getAddressById(id),
                request
        );
    }

    @PreAuthorize("hasRole('ADMIN') or @personaServiceImpl.isOwner(#personaId, principal.subject)")
    @PostMapping("/personas/{personaId}/direcciones")
    /**
     * Ejecuta la operación createAddress definida por este componente.
     * @param personaId parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<DireccionResponseDTO>> createAddress(
            @PathVariable Integer personaId,
            @Valid @RequestBody DireccionRequestDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.CREATED,
                "Dirección creada correctamente.",
                direccionService.create(personaId, dto),
                request
        );
    }

    @PreAuthorize("hasRole('ADMIN') or @direccionServiceImpl.isOwner(#id, principal.subject)")
    @PutMapping("/direcciones/{id}")
    /**
     * Ejecuta la operación updateAddress definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<DireccionResponseDTO>> updateAddress(
            @PathVariable Integer id,
            @Valid @RequestBody DireccionUpdateDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Dirección actualizada correctamente.",
                direccionService.update(id, dto),
                request
        );
    }

    @PreAuthorize("hasRole('ADMIN') or @direccionServiceImpl.isOwner(#id, principal.subject)")
    @PatchMapping("/direcciones/{id}")
    /**
     * Ejecuta la operación patchAddress definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<DireccionResponseDTO>> patchAddress(
            @PathVariable Integer id,
            @Valid @RequestBody DireccionPatchDTO dto,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Dirección actualizada correctamente.",
                direccionService.patch(id, dto),
                request
        );
    }

    @PreAuthorize("hasRole('ADMIN') or @direccionServiceImpl.isOwner(#id, principal.subject)")
    @DeleteMapping("/direcciones/{id}")
    /**
     * Ejecuta la operación deleteAddress definida por este componente.
     * @param id parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<Void> deleteAddress(
            @PathVariable Integer id
    ) {
        direccionService.delete(id);

        return ResponseEntity.noContent().build();
    }
}