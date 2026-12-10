package com.api.tresvetas.usuarios.service;

import com.api.tresvetas.usuarios.dto.patch.DireccionPatchDTO;
import com.api.tresvetas.usuarios.dto.request.DireccionRequestDTO;
import com.api.tresvetas.usuarios.dto.response.DireccionResponseDTO;
import com.api.tresvetas.usuarios.dto.update.DireccionUpdateDTO;
import java.util.List;

/**
 * Representa componente de servicio DireccionService del dominio usuarios. Su comportamiento se define por sus operaciones y relaciones declaradas en esta clase.
 *
 * @author Jabier Zurro Aduriz
 */
public interface DireccionService {

    List<DireccionResponseDTO> getAllAddresses(Integer personaId);

    DireccionResponseDTO getAddressById(Integer id);

    DireccionResponseDTO create(Integer personaId, DireccionRequestDTO dto);

    DireccionResponseDTO update(Integer id, DireccionUpdateDTO dto);

    DireccionResponseDTO patch(Integer id, DireccionPatchDTO dto);

    void delete(Integer id);
    
    boolean isOwner(Integer id, String email);

}