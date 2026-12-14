package com.api.tresvetas.catalogo.service;

import com.api.tresvetas.catalogo.dto.patch.GrosorPatchDTO;
import com.api.tresvetas.catalogo.dto.request.GrosorRequestDTO;
import com.api.tresvetas.catalogo.dto.response.GrosorResponseDTO;
import com.api.tresvetas.catalogo.dto.update.GrosorUpdateDTO;
import java.util.List;

/**
 * Describe el servicio de aplicación GrosorService del dominio catalogo y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
public interface GrosorService {

    List<GrosorResponseDTO> getAllGrosores();

    GrosorResponseDTO getGrosorById(Integer id);

    GrosorResponseDTO create(GrosorRequestDTO dto);

    GrosorResponseDTO update(Integer id, GrosorUpdateDTO dto);

    GrosorResponseDTO patch(Integer id, GrosorPatchDTO dto);

    void delete(Integer id);
}