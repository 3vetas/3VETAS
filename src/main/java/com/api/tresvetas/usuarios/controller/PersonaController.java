package com.api.tresvetas.usuarios.controller;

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
@RestController
@RequiredArgsConstructor
@RequestMapping("/personas")
public class PersonaController {

    private final PersonaService personaService;

    @PreAuthorize("hasRole('ADMIN') or @personaServiceImpl.isOwner(#id, principal.subject)")
    @GetMapping("/{id}")
    /**
     * Ejecuta la operación getPersonaById definida por este componente.
     * @param id parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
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