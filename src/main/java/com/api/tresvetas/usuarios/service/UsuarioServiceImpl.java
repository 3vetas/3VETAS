package com.api.tresvetas.usuarios.service;

import com.api.tresvetas.common.exception.base.NotFoundException;
import com.api.tresvetas.usuarios.dto.patch.UsuarioPatchDTO;
import com.api.tresvetas.usuarios.dto.response.UsuarioResponseDTO;
import com.api.tresvetas.usuarios.entity.Persona;
import com.api.tresvetas.usuarios.entity.Rol;
import com.api.tresvetas.usuarios.entity.Usuario;
import com.api.tresvetas.usuarios.mapper.UsuarioMapper;
import com.api.tresvetas.usuarios.repository.PersonaRepository;
import com.api.tresvetas.usuarios.repository.UsuarioRepository;
import com.api.tresvetas.usuarios.repository.RolRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Representa componente de servicio UsuarioServiceImpl del dominio usuarios. Su comportamiento se define por sus operaciones y relaciones declaradas en esta clase.
 *
 * @author Jabier Zurro Aduriz
 */
@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PersonaRepository personaRepository;
    private final UsuarioMapper usuarioMapper;
    private final RolRepository rolRepository;

    @Override
    @Transactional(readOnly = true)
    /**
     * Ejecuta la operación getCurrentUser definida por este componente.
     * @param email parámetro de la operación
     * @return resultado de la operación
     */
    public UsuarioResponseDTO getCurrentUser(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .filter(u -> Boolean.TRUE.equals(u.getActivo()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "El usuario no existe o no está activo."
                ));

        return toResponseDTO(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    /**
     * Ejecuta la operación getAllUsers definida por este componente.
     * @return resultado de la operación
     */
    public List<UsuarioResponseDTO> getAllUsers() {
        return usuarioRepository.findAll().stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    /**
     * Ejecuta la operación getUserById definida por este componente.
     * @param id parámetro de la operación
     * @return resultado de la operación
     */
    public UsuarioResponseDTO getUserById(Integer id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "No se ha encontrado el usuario."
                ));

        return toResponseDTO(usuario);
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación patch definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     * @return resultado de la operación
     */
    public UsuarioResponseDTO patch(Integer id, UsuarioPatchDTO dto) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "No se ha encontrado el usuario."
                ));

        if (dto.getRolId() != null) {
            Rol rol = rolRepository.findById(dto.getRolId())
                    .orElseThrow(() -> new NotFoundException(
                            "No se ha encontrado el rol."
                    ));

            usuario.setRol(rol);
        }

        return toResponseDTO(usuarioRepository.save(usuario));
    }

    private UsuarioResponseDTO toResponseDTO(Usuario usuario) {
        Persona persona = personaRepository.findByUsuarioId(usuario.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "No se han encontrado los datos personales del usuario."
                ));

        return usuarioMapper.toResponseDTO(usuario, persona);
    }
}