package com.api.tresvetas.catalogo.service;

import com.api.tresvetas.catalogo.dto.patch.FormatoPatchDTO;
import com.api.tresvetas.catalogo.dto.request.FormatoRequestDTO;
import com.api.tresvetas.catalogo.dto.response.FormatoResponseDTO;
import com.api.tresvetas.catalogo.dto.update.FormatoUpdateDTO;
import java.util.List;

/**
 * Describe el servicio de aplicación FormatoService del dominio catalogo y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
public interface FormatoService {

    List<FormatoResponseDTO> getAllFormatos();

    FormatoResponseDTO getFormatoById(Integer id);

    FormatoResponseDTO create(FormatoRequestDTO dto);

    FormatoResponseDTO update(Integer id, FormatoUpdateDTO dto);

    FormatoResponseDTO patch(Integer id, FormatoPatchDTO dto);

    void delete(Integer id);
}