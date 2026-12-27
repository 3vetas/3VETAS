package com.api.tresvetas.pedidos.service;

import com.api.tresvetas.common.exception.base.ConflictException;
import com.api.tresvetas.common.exception.base.NotFoundException;
import com.api.tresvetas.optimizaciones.entity.Optimizacion;
import com.api.tresvetas.pedidos.dto.patch.PedidoPatchDTO;
import com.api.tresvetas.pedidos.dto.request.PedidoRequestDTO;
import com.api.tresvetas.pedidos.dto.response.PedidoResponseDTO;
import com.api.tresvetas.pedidos.dto.update.PedidoUpdateDTO;
import com.api.tresvetas.pedidos.entity.LineaPedido;
import com.api.tresvetas.pedidos.entity.Pedido;
import com.api.tresvetas.pedidos.mapper.PedidoMapper;
import com.api.tresvetas.pedidos.repository.LineaPedidoRepository;
import com.api.tresvetas.pedidos.repository.PedidoRepository;
import com.api.tresvetas.proyectos.entity.Proyecto;
import com.api.tresvetas.proyectos.repository.ProyectoRepository;
import com.api.tresvetas.usuarios.entity.Direccion;
import com.api.tresvetas.usuarios.entity.Persona;
import com.api.tresvetas.usuarios.entity.TipoDireccion;
import com.api.tresvetas.usuarios.entity.Usuario;
import com.api.tresvetas.usuarios.repository.DireccionRepository;
import com.api.tresvetas.usuarios.repository.PersonaRepository;
import com.api.tresvetas.usuarios.repository.UsuarioRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Describe el servicio de aplicación PedidoServiceImpl del dominio pedidos y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Service
@RequiredArgsConstructor
@Transactional
public class PedidoServiceImpl implements PedidoService {

    private static final BigDecimal COSTE_CORTE = new BigDecimal("10.00");
    private static final BigDecimal IVA = new BigDecimal("0.21");

    private final PedidoRepository pedidoRepository;
    private final LineaPedidoRepository lineaPedidoRepository;
    private final ProyectoRepository proyectoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PersonaRepository personaRepository;
    private final DireccionRepository direccionRepository;
    private final PedidoMapper pedidoMapper;
    private final ValidadorPedido validadorPedido;
    private final GestorStockPedido gestorStockPedido;
    private final GestorEstadoPedido gestorEstadoPedido;
    private final EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    /**
     * Ejecuta la operación getAllPedidos definida por este componente.
     */
    public List<PedidoResponseDTO> getAllPedidos() {
        return pedidoRepository.findAll().stream()
                .map(pedidoMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    /**
     * Ejecuta la operación getPedidosByUsuario definida por este componente.
     * @param email parámetro de la operación
     */
    public List<PedidoResponseDTO> getPedidosByUsuario(String email) {
        return pedidoRepository.findByPersonaUsuarioEmail(email)
                .stream()
                .map(pedidoMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    /**
     * Ejecuta la operación getPedidoById definida por este componente.
     * @param id parámetro de la operación
     */
    public PedidoResponseDTO getPedidoById(Integer id) {
        return pedidoMapper.toResponseDTO(findPedidoById(id));
    }

    @Override
    /**
     * Ejecuta la operación create definida por este componente.
     * @param email parámetro de la operación
     * @param dto parámetro de la operación
     */
    public PedidoResponseDTO create(String email, PedidoRequestDTO dto) {
        Usuario usuario = findUsuarioByEmail(email);

        Persona persona = personaRepository.findByUsuarioId(usuario.getId())
                .orElseThrow(() -> new NotFoundException(
                        "El usuario no tiene datos personales asociados"));

        Proyecto proyecto = obtenerProyecto(dto.getProyectoId(), usuario);

        List<Optimizacion> optimizaciones = validadorPedido.obtenerOptimizaciones(
                proyecto, dto.getOptimizacionesIds());

        Pedido pedido = pedidoMapper.toEntity(dto);

        pedido.setPersona(persona);
        pedido.setProyecto(proyecto);
        pedido.setDireccionEnvio(obtenerDireccion(
                dto.getDireccionEnvioId(), persona, TipoDireccion.envio));
        pedido.setDireccionFacturacion(obtenerDireccion(
                dto.getDireccionFacturacionId(), persona,
                TipoDireccion.facturacion));
        pedido.setEstado("pendiente");

        calcularImportes(pedido, optimizaciones);
        pedidoRepository.saveAndFlush(pedido);
        sustituirLineas(pedido, optimizaciones);

        gestorEstadoPedido.registrarEstado(
                pedido, "pendiente", "Pedido formalizado", usuario);

        proyecto.setEstado("pedido");

        gestorEstadoPedido.validarPedido(pedido, usuario);

        return guardarPedido(pedido);
    }

    @Override
    /**
     * Ejecuta la operación update definida por este componente.
     * @param id parámetro de la operación
     * @param email parámetro de la operación
     * @param dto parámetro de la operación
     */
    public PedidoResponseDTO update(
            Integer id, String email, PedidoUpdateDTO dto) {

        Pedido pedido = bloquearPedido(id);
        Usuario usuario = findUsuarioByEmail(email);

        gestorEstadoPedido.validarPropietario(pedido, usuario);
        gestorEstadoPedido.validarPedidoModificable(pedido);

        modificarPedido(pedido, usuario,
                dto.getDireccionEnvioId(),
                dto.getDireccionFacturacionId(),
                dto.getOptimizacionesIds());

        return guardarPedido(pedido);
    }

    @Override
    /**
     * Ejecuta la operación patch definida por este componente.
     * @param id parámetro de la operación
     * @param email parámetro de la operación
     * @param dto parámetro de la operación
     */
    public PedidoResponseDTO patch(
            Integer id, String email, PedidoPatchDTO dto) {

        Pedido pedido = bloquearPedido(id);
        Usuario usuario = findUsuarioByEmail(email);

        if (dto.getEstado() != null) {
            if (dto.getDireccionEnvioId() != null
                    || dto.getDireccionFacturacionId() != null
                    || dto.getOptimizacionesIds() != null) {

                throw new ConflictException(
                        "No se puede modificar el contenido y el estado "
                        + "del pedido en la misma operación");
            }

            gestorEstadoPedido.cambiarEstado(
                    pedido, usuario, dto.getEstado(), dto.getComentario());
        } else {
            if (dto.getComentario() != null) {
                throw new ConflictException(
                        "El comentario debe acompañar a un cambio de estado");
            }

            gestorEstadoPedido.validarPropietario(pedido, usuario);
            gestorEstadoPedido.validarPedidoModificable(pedido);

            modificarPedido(pedido, usuario,
                    dto.getDireccionEnvioId(),
                    dto.getDireccionFacturacionId(),
                    dto.getOptimizacionesIds());
        }

        return guardarPedido(pedido);
    }

    @Override
    @Transactional(readOnly = true)
    /**
     * Comprueba si una persona está asociada a un pedido existente.
     * @param personaId identificador de la persona
     * @return {@code true} si existe un pedido asociado
     */
    public boolean tienePedidoParaPersona(Integer personaId) {
        return pedidoRepository.existsByPersona_Id(personaId);
    }

    @Override
    @Transactional(readOnly = true)
    /**
     * Comprueba si un proyecto está asociado a un pedido existente.
     * @param proyectoId identificador del proyecto
     * @return {@code true} si existe un pedido asociado
     */
    public boolean tienePedidoParaProyecto(Integer proyectoId) {
        return pedidoRepository.existsByProyecto_Id(proyectoId);
    }

    @Override
    @Transactional(readOnly = true)
    /**
     * Comprueba si una optimización forma parte de un pedido existente.
     * @param optimizacionId identificador de la optimización
     * @return {@code true} si existe una línea de pedido para la optimización
     */
    public boolean tienePedidoParaOptimizacion(Integer optimizacionId) {
        return pedidoRepository.existsByLineas_Optimizacion_Id(optimizacionId);
    }

    @Override
    @Transactional(readOnly = true)
    /**
     * Ejecuta la operación isOwner definida por este componente.
     * @param id identificador del pedido
     * @param email correo electrónico del propietario
     * @return {@code true} si el pedido pertenece al usuario indicado
     */
    public boolean isOwner(Integer id, String email) {
        return pedidoRepository.findById(id)
                .map(pedido -> pedido.getPersona()
                        .getUsuario().getEmail().equals(email))
                .orElse(false);
    }

    @Override
    /**
     * Ejecuta la operación iniciarProduccionAutomatica definida por este componente.
     */
    public void iniciarProduccionAutomatica() {
        gestorEstadoPedido.iniciarProduccionAutomatica();
    }

    private void modificarPedido(
            Pedido pedido, Usuario usuario,
            Integer direccionEnvioId, Integer direccionFacturacionId,
            List<Integer> optimizacionesIds) {

        if (direccionEnvioId != null) {
            pedido.setDireccionEnvio(obtenerDireccion(
                    direccionEnvioId, pedido.getPersona(),
                    TipoDireccion.envio));
        }

        if (direccionFacturacionId != null) {
            pedido.setDireccionFacturacion(obtenerDireccion(
                    direccionFacturacionId, pedido.getPersona(),
                    TipoDireccion.facturacion));
        }

        if (optimizacionesIds == null) {
            return;
        }

        List<Optimizacion> anteriores = pedido.getLineas().stream()
                .map(LineaPedido::getOptimizacion)
                .toList();

        List<Optimizacion> nuevas = validadorPedido.obtenerOptimizaciones(
                pedido.getProyecto(), optimizacionesIds);

        if ("aceptado".equals(pedido.getEstado())) {
            String incidencia = validadorPedido.comprobarOptimizaciones(nuevas);

            if (incidencia != null) {
                throw new ConflictException(incidencia);
            }

            if (!gestorStockPedido.actualizarStock(
                    pedido, anteriores, nuevas, usuario)) {

                throw new ConflictException(
                        "Stock insuficiente para modificar el pedido");
            }
        }

        sustituirLineas(pedido, nuevas);
        calcularImportes(pedido, nuevas);

        if ("pendiente".equals(pedido.getEstado())) {
            gestorEstadoPedido.validarPedido(pedido, usuario);
        }
    }

    private void calcularImportes(
            Pedido pedido, List<Optimizacion> optimizaciones) {

        BigDecimal materiales = optimizaciones.stream()
                .map(Optimizacion::getCosteEstimado)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal base = materiales.add(COSTE_CORTE)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal importeIva = base.multiply(IVA)
                .setScale(2, RoundingMode.HALF_UP);

        pedido.setCosteCorte(COSTE_CORTE);
        pedido.setDescuento(BigDecimal.ZERO);
        pedido.setBaseImponible(base);
        pedido.setImporteIva(importeIva);
        pedido.setImporteFinal(base.add(importeIva));
    }

    private void sustituirLineas(
            Pedido pedido, List<Optimizacion> optimizaciones) {

        lineaPedidoRepository.deleteAll(pedido.getLineas());
        pedido.getLineas().clear();
        lineaPedidoRepository.flush();

        for (Optimizacion optimizacion : optimizaciones) {
            LineaPedido linea = new LineaPedido();

            linea.setPedido(pedido);
            linea.setOptimizacion(optimizacion);
            linea.setImporte(optimizacion.getCosteEstimado());

            pedido.getLineas().add(lineaPedidoRepository.save(linea));
        }
    }

    private Proyecto obtenerProyecto(Integer id, Usuario usuario) {
        Proyecto proyecto = proyectoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Proyecto no encontrado"));

        entityManager.refresh(proyecto, LockModeType.PESSIMISTIC_WRITE);

        if (!proyecto.getUsuario().getId().equals(usuario.getId())) {
            throw new ConflictException(
                    "El proyecto no pertenece al usuario");
        }

        if (!"optimizado".equals(proyecto.getEstado())) {
            throw new ConflictException(
                    "El proyecto debe estar optimizado");
        }

        return proyecto;
    }

    private Direccion obtenerDireccion(
            Integer id, Persona persona, TipoDireccion tipo) {

        Direccion direccion = direccionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Dirección no encontrada"));

        if (!direccion.getPersona().getId().equals(persona.getId())) {
            throw new ConflictException(
                    "La dirección no pertenece al cliente");
        }

        if (direccion.getTipo() != tipo) {
            throw new ConflictException(
                    "El tipo de dirección no es correcto");
        }

        return direccion;
    }

    private Pedido bloquearPedido(Integer id) {
        Pedido pedido = findPedidoById(id);
        entityManager.refresh(pedido, LockModeType.PESSIMISTIC_WRITE);
        return pedido;
    }

    private Pedido findPedidoById(Integer id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Pedido no encontrado: " + id));
    }

    private Usuario findUsuarioByEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException(
                        "Usuario no encontrado"));
    }

    private PedidoResponseDTO guardarPedido(Pedido pedido) {
        pedidoRepository.saveAndFlush(pedido);
        entityManager.refresh(pedido);

        pedido.getHistorialEstados().forEach(entityManager::refresh);

        return pedidoMapper.toResponseDTO(pedido);
    }
}