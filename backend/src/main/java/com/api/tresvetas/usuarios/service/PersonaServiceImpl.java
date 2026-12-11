package com.api.tresvetas.usuarios.service;

import com.api.tresvetas.common.exception.base.NotFoundException;
import com.api.tresvetas.usuarios.dto.patch.PersonaPatchDTO;
import com.api.tresvetas.usuarios.dto.response.PersonaResponseDTO;
import com.api.tresvetas.usuarios.dto.update.PersonaUpdateDTO;
import com.api.tresvetas.usuarios.entity.Persona;
import com.api.tresvetas.usuarios.mapper.PersonaMapper;
import com.api.tresvetas.usuarios.repository.PersonaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Representa componente de servicio PersonaServiceImpl del dominio usuarios. Su comportamiento se define por sus operaciones y relaciones declaradas en esta clase.
 *
 * @author Jabier Zurro Aduriz
 */
@Service
@RequiredArgsConstructor
public class PersonaServiceImpl implements PersonaService {

    private final PersonaRepository personaRepository;
    private final PersonaMapper personaMapper;

    @Override
    @Transactional(readOnly = true)
    /**
     * Ejecuta la operación getPersonById definida por este componente.
     * @param id parámetro de la operación
     * @return resultado de la operación
     */
    public PersonaResponseDTO getPersonById(Integer id) {
        return personaMapper.toResponseDTO(findPersonById(id));
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación update definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     * @return resultado de la operación
     */
    public PersonaResponseDTO update(Integer id, PersonaUpdateDTO dto) {
        Persona persona = findPersonById(id);

        personaMapper.updateEntity(dto, persona);

        return personaMapper.toResponseDTO(
                personaRepository.save(persona)
        );
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación patch definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     * @return resultado de la operación
     */
    public PersonaResponseDTO patch(Integer id, PersonaPatchDTO dto) {
        Persona persona = findPersonById(id);

        personaMapper.patchEntity(dto, persona);

        return personaMapper.toResponseDTO(
                personaRepository.save(persona)
        );
    }

    @Override
    @Transactional(readOnly = true)
    /**
     * Ejecuta la operación isOwner definida por este componente.
     * @param id parámetro de la operación
     * @param email parámetro de la operación
     * @return resultado de la operación
     */
    public boolean isOwner(Integer id, String email) {
        return personaRepository.findById(id)
                .map(persona -> persona.getUsuario().getEmail().equals(email))
                .orElse(false);
    }

    private Persona findPersonById(Integer id) {
        return personaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "No se ha encontrado la persona."
                ));
    }
}