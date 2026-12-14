package com.api.tresvetas.usuarios.service;

import com.api.tresvetas.common.exception.base.NotFoundException;
import com.api.tresvetas.usuarios.dto.patch.DireccionPatchDTO;
import com.api.tresvetas.usuarios.dto.request.DireccionRequestDTO;
import com.api.tresvetas.usuarios.dto.response.DireccionResponseDTO;
import com.api.tresvetas.usuarios.dto.update.DireccionUpdateDTO;
import com.api.tresvetas.usuarios.entity.Direccion;
import com.api.tresvetas.usuarios.entity.Persona;
import com.api.tresvetas.usuarios.mapper.DireccionMapper;
import com.api.tresvetas.usuarios.repository.DireccionRepository;
import com.api.tresvetas.usuarios.repository.PersonaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Representa componente de servicio DireccionServiceImpl del dominio usuarios. Su comportamiento se define por sus operaciones y relaciones declaradas en esta clase.
 *
 * @author Jabier Zurro Aduriz
 */
@Service
@RequiredArgsConstructor
public class DireccionServiceImpl implements DireccionService {

    private final DireccionRepository direccionRepository;
    private final PersonaRepository personaRepository;
    private final DireccionMapper direccionMapper;

    @Override
    @Transactional(readOnly = true)
    /**
     * Ejecuta la operación getAllAddresses definida por este componente.
     * @param personaId parámetro de la operación
     */
    public List<DireccionResponseDTO> getAllAddresses(Integer personaId) {
        findPersonById(personaId);

        return direccionRepository.findByPersonaId(personaId).stream()
                .map(direccionMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    /**
     * Ejecuta la operación getAddressById definida por este componente.
     * @param id parámetro de la operación
     */
    public DireccionResponseDTO getAddressById(Integer id) {
        return direccionMapper.toResponseDTO(findAddressById(id));
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación create definida por este componente.
     * @param personaId parámetro de la operación
     * @param dto parámetro de la operación
     */
    public DireccionResponseDTO create(
            Integer personaId,
            DireccionRequestDTO dto
    ) {
        Persona persona = findPersonById(personaId);

        Direccion direccion = direccionMapper.toEntity(dto);
        direccion.setPersona(persona);

        return direccionMapper.toResponseDTO(
                direccionRepository.save(direccion)
        );
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación update definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     */
    public DireccionResponseDTO update(Integer id, DireccionUpdateDTO dto) {
        Direccion direccion = findAddressById(id);

        direccionMapper.updateEntity(dto, direccion);

        return direccionMapper.toResponseDTO(
                direccionRepository.save(direccion)
        );
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación patch definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     */
    public DireccionResponseDTO patch(Integer id, DireccionPatchDTO dto) {
        Direccion direccion = findAddressById(id);

        direccionMapper.patchEntity(dto, direccion);

        return direccionMapper.toResponseDTO(
                direccionRepository.save(direccion)
        );
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación delete definida por este componente.
     * @param id parámetro de la operación
     */
    public void delete(Integer id) {
        Direccion direccion = findAddressById(id);

        direccionRepository.delete(direccion);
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
        return direccionRepository.findById(id)
                .map(direccion -> direccion.getPersona().getUsuario().getEmail().equals(email))
                .orElse(false);
    }

    private Direccion findAddressById(Integer id) {
        return direccionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "No se ha encontrado la dirección."
                ));
    }

    private Persona findPersonById(Integer id) {
        return personaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "No se ha encontrado la persona."
                ));
    }
}