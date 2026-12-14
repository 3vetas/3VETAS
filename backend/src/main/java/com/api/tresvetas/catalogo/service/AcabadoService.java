package com.api.tresvetas.catalogo.service;

import com.api.tresvetas.catalogo.dto.patch.AcabadoPatchDTO;
import com.api.tresvetas.catalogo.dto.request.AcabadoRequestDTO;
import com.api.tresvetas.catalogo.dto.response.AcabadoResponseDTO;
import com.api.tresvetas.catalogo.dto.update.AcabadoUpdateDTO;
import java.util.List;

/**
 * Describe el servicio de aplicación AcabadoService del dominio catalogo y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
public interface AcabadoService {

    List<AcabadoResponseDTO> getAllAcabados();

    AcabadoResponseDTO getAcabadoById(Integer id);

    AcabadoResponseDTO create(AcabadoRequestDTO dto);

    AcabadoResponseDTO update(Integer id, AcabadoUpdateDTO dto);

    AcabadoResponseDTO patch(Integer id, AcabadoPatchDTO dto);

    void delete(Integer id);
}