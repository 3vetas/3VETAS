package com.api.tresvetas.usuarios.service;

import com.api.tresvetas.usuarios.dto.patch.PersonaPatchDTO;
import com.api.tresvetas.usuarios.dto.response.PersonaResponseDTO;
import com.api.tresvetas.usuarios.dto.update.PersonaUpdateDTO;

/**
 * Representa componente de servicio PersonaService del dominio usuarios. Su comportamiento se define por sus operaciones y relaciones declaradas en esta clase.
 *
 * @author Jabier Zurro Aduriz
 */
public interface PersonaService {

    PersonaResponseDTO getPersonById(Integer id);

    PersonaResponseDTO update(Integer id, PersonaUpdateDTO dto);

    PersonaResponseDTO patch(Integer id, PersonaPatchDTO dto);
    
    boolean isOwner(Integer id, String email);

}