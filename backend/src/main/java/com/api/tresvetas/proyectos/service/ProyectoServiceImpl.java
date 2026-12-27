package com.api.tresvetas.proyectos.service;

import com.api.tresvetas.common.exception.base.ConflictException;
import com.api.tresvetas.common.exception.base.NotFoundException;
import com.api.tresvetas.proyectos.dto.patch.ProyectoPatchDTO;
import com.api.tresvetas.proyectos.dto.request.ProyectoRequestDTO;
import com.api.tresvetas.proyectos.dto.response.ProyectoResponseDTO;
import com.api.tresvetas.proyectos.dto.update.ProyectoUpdateDTO;
import com.api.tresvetas.proyectos.entity.Proyecto;
import com.api.tresvetas.proyectos.mapper.ProyectoMapper;
import com.api.tresvetas.proyectos.repository.ProyectoRepository;
import com.api.tresvetas.usuarios.entity.Usuario;
import com.api.tresvetas.usuarios.repository.UsuarioRepository;
import jakarta.persistence.EntityManager;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Describe el servicio de aplicación ProyectoServiceImpl del dominio proyectos y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Service
@RequiredArgsConstructor
public class ProyectoServiceImpl implements ProyectoService {

    private final ProyectoRepository proyectoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProyectoMapper proyectoMapper;
    private final TableroProyectoService tableroProyectoService;
    private final EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    /**
     * Ejecuta la operación getAllProyectos definida por este componente.
     */
    public List<ProyectoResponseDTO> getAllProyectos() {
        return proyectoRepository.findAll()
                .stream()
                .map(proyectoMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    /**
     * Ejecuta la operación getProyectosByUsuario definida por este componente.
     * @param email parámetro de la operación
     */
    public List<ProyectoResponseDTO> getProyectosByUsuario(String email) {
        return proyectoRepository.findByUsuarioEmail(email)
                .stream()
                .map(proyectoMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    /**
     * Ejecuta la operación getProyectoById definida por este componente.
     * @param id parámetro de la operación
     */
    public ProyectoResponseDTO getProyectoById(Integer id) {
        return proyectoMapper.toResponseDTO(findProyectoById(id));
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación create definida por este componente.
     * @param email parámetro de la operación
     * @param dto parámetro de la operación
     */
    public ProyectoResponseDTO create(
            String email,
            ProyectoRequestDTO dto
    ) {
        Usuario usuario = findUsuarioByEmail(email);

        Proyecto proyecto = proyectoMapper.toEntity(dto);

        proyecto.setUsuario(usuario);
        proyecto.setEstado("borrador");

        Proyecto proyectoGuardado =
                proyectoRepository.saveAndFlush(proyecto);

        if (dto.getTableros() != null) {
            dto.getTableros().forEach(tablero ->
                    tableroProyectoService.create(
                            proyectoGuardado.getId(), tablero
                    )
            );
        }

        entityManager.flush();
        entityManager.refresh(proyectoGuardado);

        return proyectoMapper.toResponseDTO(proyectoGuardado);
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación update definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     */
    public ProyectoResponseDTO update(
            Integer id,
            ProyectoUpdateDTO dto
    ) {
        Proyecto proyecto = findProyectoById(id);

        proyectoMapper.updateEntity(dto, proyecto);

        return saveProyecto(proyecto);
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación patch definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     */
    public ProyectoResponseDTO patch(
            Integer id,
            ProyectoPatchDTO dto
    ) {
        Proyecto proyecto = findProyectoById(id);

        proyectoMapper.patchEntity(dto, proyecto);

        return saveProyecto(proyecto);
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación delete definida por este componente.
     * @param id parámetro de la operación
     */
    public void delete(Integer id) {
        Proyecto proyecto = findProyectoById(id);

        if ("pedido".equals(proyecto.getEstado())) {
            throw new ConflictException(
                    "No se puede eliminar un proyecto asociado a un pedido."
            );
        }

        try {
            proyectoRepository.delete(proyecto);
            proyectoRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException(
                    "No se puede eliminar el proyecto porque tiene registros asociados."
            );
        }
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
        return proyectoRepository.findById(id)
                .map(proyecto -> proyecto.getUsuario()
                        .getEmail()
                        .equals(email))
                .orElse(false);
    }

    private ProyectoResponseDTO saveProyecto(Proyecto proyecto) {
        Proyecto proyectoGuardado =
                proyectoRepository.saveAndFlush(proyecto);

        entityManager.refresh(proyectoGuardado);

        return proyectoMapper.toResponseDTO(proyectoGuardado);
    }

    private Proyecto findProyectoById(Integer id) {
        return proyectoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "No se ha encontrado el proyecto."
                ));
    }

    private Usuario findUsuarioByEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException(
                        "No se ha encontrado el usuario."
                ));
    }
}