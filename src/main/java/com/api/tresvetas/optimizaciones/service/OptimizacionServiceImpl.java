package com.api.tresvetas.optimizaciones.service;

import com.api.tresvetas.catalogo.entity.Tablero;
import com.api.tresvetas.catalogo.repository.TableroRepository;
import com.api.tresvetas.common.exception.base.ConflictException;
import com.api.tresvetas.common.exception.base.NotFoundException;
import com.api.tresvetas.optimizaciones.dto.patch.OptimizacionPatchDTO;
import com.api.tresvetas.optimizaciones.dto.request.OptimizacionRequestDTO;
import com.api.tresvetas.optimizaciones.dto.response.OptimizacionResponseDTO;
import com.api.tresvetas.optimizaciones.entity.DetalleOptimizacion;
import com.api.tresvetas.optimizaciones.entity.Optimizacion;
import com.api.tresvetas.optimizaciones.entity.UnidadTableroOptimizacion;
import com.api.tresvetas.optimizaciones.mapper.OptimizacionMapper;
import com.api.tresvetas.optimizaciones.repository.DetalleOptimizacionRepository;
import com.api.tresvetas.optimizaciones.repository.DistribucionPiezaRepository;
import com.api.tresvetas.optimizaciones.repository.OptimizacionRepository;
import com.api.tresvetas.optimizaciones.repository.UnidadTableroOptimizacionRepository;
import com.api.tresvetas.proyectos.entity.Proyecto;
import com.api.tresvetas.proyectos.entity.TableroProyecto;
import com.api.tresvetas.proyectos.repository.TableroProyectoRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author Jabier Zurro Aduriz
 */
@Service
@RequiredArgsConstructor
public class OptimizacionServiceImpl implements OptimizacionService {

    private final OptimizacionRepository optimizacionRepository;
    private final DetalleOptimizacionRepository detalleOptimizacionRepository;
    private final UnidadTableroOptimizacionRepository unidadTableroOptimizacionRepository;
    private final DistribucionPiezaRepository distribucionPiezaRepository;
    private final TableroProyectoRepository tableroProyectoRepository;
    private final TableroRepository tableroRepository;
    private final OptimizacionMapper optimizacionMapper;
    private final EntityManager entityManager;
    private final CalculadorOptimizacion calculadorOptimizacion;

    @Override
    @Transactional(readOnly = true)
    public List<OptimizacionResponseDTO> getAllOptimizaciones(
            Integer tableroProyectoId
    ) {
        findTableroProyectoById(tableroProyectoId);

        return findOptimizacionesByTableroProyecto(tableroProyectoId)
                .stream()
                .map(optimizacionMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OptimizacionResponseDTO getOptimizacionById(Integer id) {
        return optimizacionMapper.toResponseDTO(
                findOptimizacionById(id)
        );
    }

    @Override
    @Transactional
    public List<OptimizacionResponseDTO> create(
            OptimizacionRequestDTO dto
    ) {
        TableroProyecto tableroProyecto = findTableroProyectoById(
                dto.getTableroProyectoId()
        );

        Proyecto proyecto = tableroProyecto.getProyecto();

        entityManager.lock(proyecto, LockModeType.PESSIMISTIC_WRITE);

        validarProyectoModificable(proyecto);

        if (tableroProyecto.getPiezas().isEmpty()) {
            throw new ConflictException(
                    "No se puede optimizar una agrupación sin piezas."
            );
        }

        List<Tablero> tableros = findTablerosCompatibles(tableroProyecto);

        if (tableros.isEmpty()) {
            throw new ConflictException(
                    "No existen tableros compatibles disponibles."
            );
        }

        List<Optimizacion> seleccionadas = calculadorOptimizacion
                .calcularAlternativas(tableroProyecto, tableros);

        if (seleccionadas.isEmpty()) {
            throw new ConflictException(
                    "No se ha encontrado ninguna distribución viable "
                    + "con los tableros disponibles."
            );
        }

        eliminarOptimizacionesAnteriores(tableroProyecto.getId());

        List<OptimizacionResponseDTO> respuestas = new ArrayList<>();

        for (Optimizacion optimizacion : seleccionadas) {
            respuestas.add(
                    optimizacionMapper.toResponseDTO(
                            guardarOptimizacion(optimizacion)
                    )
            );
        }

        actualizarEstadoProyecto(proyecto);

        return respuestas;
    }

    @Override
    @Transactional
    public OptimizacionResponseDTO patch(
            Integer id,
            OptimizacionPatchDTO dto
    ) {
        Optimizacion optimizacion = findOptimizacionById(id);

        TableroProyecto tableroProyecto = optimizacion.getTableroProyecto();
        Proyecto proyecto = tableroProyecto.getProyecto();

        entityManager.lock(proyecto, LockModeType.PESSIMISTIC_WRITE);

        validarProyectoModificable(proyecto);

        if (Boolean.TRUE.equals(dto.getSeleccionada())) {
            findOptimizacionesByTableroProyecto(tableroProyecto.getId())
                    .stream()
                    .filter(alternativa ->
                            !Objects.equals(alternativa.getId(), id))
                    .forEach(alternativa ->
                            alternativa.setSeleccionada(false));
        }

        optimizacionMapper.patchEntity(dto, optimizacion);

        Optimizacion guardada = optimizacionRepository.saveAndFlush(
                optimizacion
        );

        return optimizacionMapper.toResponseDTO(guardada);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Optimizacion optimizacion = findOptimizacionById(id);
        Proyecto proyecto = optimizacion.getTableroProyecto().getProyecto();

        entityManager.lock(proyecto, LockModeType.PESSIMISTIC_WRITE);

        validarProyectoModificable(proyecto);

        try {
            optimizacionRepository.delete(optimizacion);
            optimizacionRepository.flush();

            actualizarEstadoProyecto(proyecto);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException(
                    "No se puede eliminar la optimización porque "
                    + "tiene registros asociados."
            );
        }
    }

    @Override
    @Transactional
    public void invalidarOptimizaciones(Integer tableroProyectoId) {
        TableroProyecto tableroProyecto = findTableroProyectoById(tableroProyectoId);
        Proyecto proyecto = tableroProyecto.getProyecto();

        entityManager.lock(proyecto, LockModeType.PESSIMISTIC_WRITE);

        validarProyectoModificable(proyecto);
        eliminarOptimizacionesAnteriores(tableroProyectoId);
        proyecto.setEstado("borrador");
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isOwner(Integer id, String email) {
        return optimizacionRepository.findById(id)
                .map(optimizacion -> optimizacion
                        .getTableroProyecto()
                        .getProyecto()
                        .getUsuario()
                        .getEmail()
                        .equals(email))
                .orElse(false);
    }

    private Optimizacion guardarOptimizacion(
            Optimizacion optimizacion
    ) {
        try {
            Optimizacion guardada = optimizacionRepository.saveAndFlush(
                    optimizacion
            );

            for (DetalleOptimizacion detalle : guardada.getDetalles()) {
                detalleOptimizacionRepository.saveAndFlush(detalle);

                for (UnidadTableroOptimizacion unidad : detalle.getUnidades()) {
                    unidadTableroOptimizacionRepository.saveAndFlush(unidad);

                    distribucionPiezaRepository.saveAll(
                            unidad.getDistribuciones()
                    );
                }
            }

            entityManager.flush();
            entityManager.refresh(guardada);

            return guardada;
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException(
                    "No se ha podido guardar la optimización porque "
                    + "se incumple una restricción de integridad."
            );
        }
    }

    private void eliminarOptimizacionesAnteriores(
            Integer tableroProyectoId
    ) {
        try {
            optimizacionRepository.deleteAll(
                    findOptimizacionesByTableroProyecto(tableroProyectoId)
            );

            optimizacionRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException(
                    "No se pueden sustituir las optimizaciones "
                    + "porque tienen registros asociados."
            );
        }
    }

    private void actualizarEstadoProyecto(Proyecto proyecto) {
        boolean optimizado = !proyecto.getTableros().isEmpty()
                && proyecto.getTableros().stream()
                        .allMatch(tableroProyecto ->
                                !findOptimizacionesByTableroProyecto(
                                        tableroProyecto.getId()
                                ).isEmpty());

        proyecto.setEstado(optimizado ? "optimizado" : "borrador");
    }

    private void validarProyectoModificable(Proyecto proyecto) {
        if ("pedido".equals(proyecto.getEstado())) {
            throw new ConflictException(
                    "No se pueden modificar las optimizaciones "
                    + "de un proyecto convertido en pedido."
            );
        }
    }

    private List<Tablero> findTablerosCompatibles(
            TableroProyecto tableroProyecto
    ) {
        return tableroRepository.findAll()
                .stream()
                .filter(tablero -> Boolean.TRUE.equals(tablero.getActivo()))
                .filter(tablero -> tablero.getStockActual() > 0)
                .filter(tablero -> Objects.equals(
                        tablero.getTipoTablero().getId(),
                        tableroProyecto.getTipoTablero().getId()
                ))
                .filter(tablero -> Objects.equals(
                        tablero.getAcabado().getId(),
                        tableroProyecto.getAcabado().getId()
                ))
                .filter(tablero -> Objects.equals(
                        tablero.getGrosor().getId(),
                        tableroProyecto.getGrosor().getId()
                ))
                .toList();
    }

    private List<Optimizacion> findOptimizacionesByTableroProyecto(
            Integer tableroProyectoId
    ) {
        return optimizacionRepository.findAll()
                .stream()
                .filter(optimizacion -> Objects.equals(
                        optimizacion.getTableroProyecto().getId(),
                        tableroProyectoId
                ))
                .toList();
    }

    private TableroProyecto findTableroProyectoById(Integer id) {
        return tableroProyectoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "No se ha encontrado la agrupación de tableros."
                ));
    }

    private Optimizacion findOptimizacionById(Integer id) {
        return optimizacionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "No se ha encontrado la optimización."
                ));
    }
}