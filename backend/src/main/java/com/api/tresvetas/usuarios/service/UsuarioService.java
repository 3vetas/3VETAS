package com.api.tresvetas.usuarios.service;

import com.api.tresvetas.usuarios.dto.patch.UsuarioPatchDTO;
import com.api.tresvetas.usuarios.dto.response.UsuarioResponseDTO;
import java.util.List;

/**
 * Representa componente de servicio UsuarioService del dominio usuarios. Su comportamiento se define por sus operaciones y relaciones declaradas en esta clase.
 *
 * @author Jabier Zurro Aduriz
 */
public interface UsuarioService {

    UsuarioResponseDTO getCurrentUser(String email);

    List<UsuarioResponseDTO> getAllUsers();

    UsuarioResponseDTO getUserById(Integer id);
    
    UsuarioResponseDTO patch(Integer id, UsuarioPatchDTO dto);

}