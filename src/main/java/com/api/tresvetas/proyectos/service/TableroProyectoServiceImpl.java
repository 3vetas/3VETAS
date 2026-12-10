package com.api.tresvetas.proyectos.service;

import com.api.tresvetas.catalogo.entity.Acabado;
import com.api.tresvetas.catalogo.entity.Grosor;
import com.api.tresvetas.catalogo.entity.TipoTablero;
import com.api.tresvetas.catalogo.repository.AcabadoRepository;
import com.api.tresvetas.catalogo.repository.GrosorRepository;
import com.api.tresvetas.catalogo.repository.TableroRepository;
import com.api.tresvetas.catalogo.repository.TipoTableroRepository;
import com.api.tresvetas.common.exception.base.ConflictException;
import com.api.tresvetas.common.exception.base.NotFoundException;
import com.api.tresvetas.optimizaciones.service.OptimizacionService;
import com.api.tresvetas.proyectos.dto.patch.TableroProyectoPatchDTO;
import com.api.tresvetas.proyectos.dto.request.TableroProyectoRequestDTO;
import com.api.tresvetas.proyectos.dto.response.TableroProyectoResponseDTO;
import com.api.tresvetas.proyectos.dto.update.TableroProyectoUpdateDTO;
import com.api.tresvetas.proyectos.entity.Pieza;
import com.api.tresvetas.proyectos.entity.Proyecto;
import com.api.tresvetas.proyectos.entity.TableroProyecto;
import com.api.tresvetas.proyectos.mapper.TableroProyectoMapper;
import com.api.tresvetas.proyectos.repository.ProyectoRepository;
import com.api.tresvetas.proyectos.repository.TableroProyectoRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Describe el servicio de aplicación TableroProyectoServiceImpl del dominio proyectos y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Service
@RequiredArgsConstructor
public class TableroProyectoServiceImpl implements TableroProyectoService {

    private final TableroProyectoRepository tableroProyectoRepository;
    private final ProyectoRepository proyectoRepository;
    private final TipoTableroRepository tipoTableroRepository;
    private final AcabadoRepository acabadoRepository;
    private final GrosorRepository grosorRepository;
    private final TableroRepository tableroRepository;
    private final TableroProyectoMapper tableroProyectoMapper;
    private final PiezaService piezaService;
    private final OptimizacionService optimizacionService;
    private final EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    /**
     * Ejecuta la operación getAllTablerosProyecto definida por este componente.
     * @param proyectoId parámetro de la operación
     */
    public List<TableroProyectoResponseDTO> getAllTablerosProyecto(
            Integer proyectoId
    ) {
        return findProyectoById(proyectoId)
                .getTableros()
                .stream()
                .map(tableroProyectoMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    /**
     * Ejecuta la operación getTableroProyectoById definida por este componente.
     * @param id parámetro de la operación
     */
    public TableroProyectoResponseDTO getTableroProyectoById(Integer id) {
        return tableroProyectoMapper.toResponseDTO(
                findTableroProyectoById(id)
        );
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación create definida por este componente.
     * @param proyectoId parámetro de la operación
     * @param dto parámetro de la operación
     */
    public TableroProyectoResponseDTO create(
            Integer proyectoId,
            TableroProyectoRequestDTO dto
    ) {
        Proyecto proyecto = findProyectoById(proyectoId);

        validateProyectoModificable(proyecto);

        TableroProyecto tableroProyecto =
                tableroProyectoMapper.toEntity(dto);

        tableroProyecto.setProyecto(proyecto);
        tableroProyecto.setTipoTablero(
                findTipoTableroById(dto.getTipoTableroId())
        );
        tableroProyecto.setAcabado(
                findAcabadoById(dto.getAcabadoId())
        );
        tableroProyecto.setGrosor(
                findGrosorById(dto.getGrosorId())
        );

        TableroProyecto tableroGuardado =
                saveTableroProyecto(tableroProyecto);

        if (!proyecto.getTableros().contains(tableroGuardado)) {
            proyecto.getTableros().add(tableroGuardado);
        }

        proyecto.setEstado("borrador");

        if (dto.getPiezas() != null) {
            dto.getPiezas().forEach(pieza ->
                    piezaService.create(tableroGuardado.getId(), pieza)
            );
        }

        return tableroProyectoMapper.toResponseDTO(tableroGuardado);
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación update definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     */
    public TableroProyectoResponseDTO update(
            Integer id,
            TableroProyectoUpdateDTO dto
    ) {
        TableroProyecto tableroProyecto = findTableroProyectoById(id);

        validateProyectoModificable(tableroProyecto.getProyecto());

        TipoTablero tipoTablero =
                findTipoTableroById(dto.getTipoTableroId());
        Acabado acabado =
                findAcabadoById(dto.getAcabadoId());
        Grosor grosor =
                findGrosorById(dto.getGrosorId());

        validatePiezas(tableroProyecto, tipoTablero, acabado, grosor);

        if (!tableroProyecto.getTipoTablero().getId().equals(tipoTablero.getId())
                || !tableroProyecto.getAcabado().getId().equals(acabado.getId())
                || !tableroProyecto.getGrosor().getId().equals(grosor.getId())) {
            optimizacionService.invalidarOptimizaciones(tableroProyecto.getId());
        }

        tableroProyecto.setTipoTablero(tipoTablero);
        tableroProyecto.setAcabado(acabado);
        tableroProyecto.setGrosor(grosor);

        return tableroProyectoMapper.toResponseDTO(
                saveTableroProyecto(tableroProyecto)
        );
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación patch definida por este componente.
     * @param id parámetro de la operación
     * @param dto parámetro de la operación
     */
    public TableroProyectoResponseDTO patch(
            Integer id,
            TableroProyectoPatchDTO dto
    ) {
        TableroProyecto tableroProyecto = findTableroProyectoById(id);

        validateProyectoModificable(tableroProyecto.getProyecto());

        TipoTablero tipoTablero = dto.getTipoTableroId() != null
                ? findTipoTableroById(dto.getTipoTableroId())
                : tableroProyecto.getTipoTablero();

        Acabado acabado = dto.getAcabadoId() != null
                ? findAcabadoById(dto.getAcabadoId())
                : tableroProyecto.getAcabado();

        Grosor grosor = dto.getGrosorId() != null
                ? findGrosorById(dto.getGrosorId())
                : tableroProyecto.getGrosor();

        validatePiezas(tableroProyecto, tipoTablero, acabado, grosor);

        if (!tableroProyecto.getTipoTablero().getId().equals(tipoTablero.getId())
                || !tableroProyecto.getAcabado().getId().equals(acabado.getId())
                || !tableroProyecto.getGrosor().getId().equals(grosor.getId())) {
            optimizacionService.invalidarOptimizaciones(tableroProyecto.getId());
        }

        tableroProyecto.setTipoTablero(tipoTablero);
        tableroProyecto.setAcabado(acabado);
        tableroProyecto.setGrosor(grosor);

        return tableroProyectoMapper.toResponseDTO(
                saveTableroProyecto(tableroProyecto)
        );
    }

    @Override
    @Transactional
    /**
     * Ejecuta la operación delete definida por este componente.
     * @param id parámetro de la operación
     */
    public void delete(Integer id) {
        TableroProyecto tableroProyecto = findTableroProyectoById(id);

        validateProyectoModificable(tableroProyecto.getProyecto());

        Proyecto proyecto = tableroProyecto.getProyecto();
        optimizacionService.invalidarOptimizaciones(id);

        try {
            tableroProyecto.getProyecto()
                    .getTableros()
                    .remove(tableroProyecto);

            tableroProyectoRepository.delete(tableroProyecto);
            tableroProyectoRepository.flush();

            boolean optimizado = !proyecto.getTableros().isEmpty()
                    && proyecto.getTableros().stream().allMatch(tablero ->
                            !optimizacionService.getAllOptimizaciones(tablero.getId()).isEmpty());
            proyecto.setEstado(optimizado ? "optimizado" : "borrador");
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException(
                    "No se puede eliminar el tablero del proyecto porque tiene registros asociados."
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
        return tableroProyectoRepository.findById(id)
                .map(tableroProyecto -> tableroProyecto.getProyecto()
                        .getUsuario()
                        .getEmail()
                        .equals(email))
                .orElse(false);
    }

    private void validateProyectoModificable(Proyecto proyecto) {
        if (entityManager.getLockMode(proyecto) != LockModeType.PESSIMISTIC_WRITE) {
            entityManager.refresh(proyecto, LockModeType.PESSIMISTIC_WRITE);
        }

        if ("pedido".equals(proyecto.getEstado())) {
            throw new ConflictException(
                    "No se pueden modificar los tableros de un proyecto asociado a un pedido."
            );
        }
    }

    private void validatePiezas(
        TableroProyecto tableroProyecto,
        TipoTablero tipoTablero,
        Acabado acabado,
        Grosor grosor
    ) {
        if (tableroProyecto.getPiezas().isEmpty()) {
            return;
        }

        var tablerosCompatibles = tableroRepository
                .findByTipoTableroIdAndAcabadoIdAndGrosorId(
                        tipoTablero.getId(),
                        acabado.getId(),
                        grosor.getId()
                );

        for (Pieza pieza : tableroProyecto.getPiezas()) {
            boolean compatible = tablerosCompatibles.stream()
                    .anyMatch(tablero -> {
                        var formato = tablero.getFormato();

                        boolean fitsNormal =
                                pieza.getAnchoMm().compareTo(formato.getAnchoMm()) <= 0
                                && pieza.getAltoMm().compareTo(formato.getAltoMm()) <= 0;

                        boolean fitsRotated =
                                Boolean.TRUE.equals(pieza.getRotacionPermitida())
                                && pieza.getAnchoMm().compareTo(formato.getAltoMm()) <= 0
                                && pieza.getAltoMm().compareTo(formato.getAnchoMm()) <= 0;

                        return fitsNormal || fitsRotated;
                    });

            if (!compatible) {
                throw new ConflictException(
                        "Las características del tablero no son compatibles con las dimensiones de las piezas del proyecto."
                );
            }
        }
    }

    private TableroProyecto saveTableroProyecto(
            TableroProyecto tableroProyecto
    ) {
        try {
            return tableroProyectoRepository.saveAndFlush(tableroProyecto);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException(
                    "No se puede guardar el tablero del proyecto porque se incumple una restricción de integridad."
            );
        }
    }

    private TableroProyecto findTableroProyectoById(Integer id) {
        return tableroProyectoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "No se ha encontrado el tablero del proyecto."
                ));
    }

    private Proyecto findProyectoById(Integer id) {
        return proyectoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "No se ha encontrado el proyecto."
                ));
    }

    private TipoTablero findTipoTableroById(Integer id) {
        return tipoTableroRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "No se ha encontrado el tipo de tablero."
                ));
    }

    private Acabado findAcabadoById(Integer id) {
        return acabadoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "No se ha encontrado el acabado."
                ));
    }

    private Grosor findGrosorById(Integer id) {
        return grosorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "No se ha encontrado el grosor."
                ));
    }
}