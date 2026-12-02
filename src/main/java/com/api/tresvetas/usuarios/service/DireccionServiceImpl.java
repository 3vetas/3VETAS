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
    public List<DireccionResponseDTO> getAllAddresses(Integer personaId) {
        findPersonById(personaId);

        return direccionRepository.findByPersonaId(personaId).stream()
                .map(direccionMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DireccionResponseDTO getAddressById(Integer id) {
        return direccionMapper.toResponseDTO(findAddressById(id));
    }

    @Override
    @Transactional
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
    public DireccionResponseDTO update(Integer id, DireccionUpdateDTO dto) {
        Direccion direccion = findAddressById(id);

        direccionMapper.updateEntity(dto, direccion);

        return direccionMapper.toResponseDTO(
                direccionRepository.save(direccion)
        );
    }

    @Override
    @Transactional
    public DireccionResponseDTO patch(Integer id, DireccionPatchDTO dto) {
        Direccion direccion = findAddressById(id);

        direccionMapper.patchEntity(dto, direccion);

        return direccionMapper.toResponseDTO(
                direccionRepository.save(direccion)
        );
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Direccion direccion = findAddressById(id);

        direccionRepository.delete(direccion);
    }

    @Override
    @Transactional(readOnly = true)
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