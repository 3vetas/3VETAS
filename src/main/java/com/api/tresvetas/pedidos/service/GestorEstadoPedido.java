package com.api.tresvetas.pedidos.service;

import com.api.tresvetas.common.exception.base.ConflictException;
import com.api.tresvetas.optimizaciones.entity.Optimizacion;
import com.api.tresvetas.pedidos.entity.LineaPedido;
import com.api.tresvetas.pedidos.entity.Pedido;
import com.api.tresvetas.pedidos.entity.PedidoEstado;
import com.api.tresvetas.pedidos.repository.PedidoEstadoRepository;
import com.api.tresvetas.pedidos.repository.PedidoRepository;
import com.api.tresvetas.usuarios.entity.Usuario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Gestiona las transiciones de estado de los pedidos, valida las condiciones de modificación y registra los cambios en el historial.
 *
 * @author Jabier Zurro Aduriz
 */
@Component
@RequiredArgsConstructor
public class GestorEstadoPedido {

    private static final long PLAZO_MODIFICACION_HORAS = 2;

    private final PedidoRepository pedidoRepository;
    private final PedidoEstadoRepository pedidoEstadoRepository;
    private final ValidadorPedido validadorPedido;
    private final GestorStockPedido gestorStockPedido;
    private final EntityManager entityManager;

    /**
     * Ejecuta la operación cambiarEstado definida por este componente.
     * @param pedido parámetro de la operación
     * @param usuario parámetro de la operación
     * @param estado parámetro de la operación
     * @param comentario parámetro de la operación
     */
    public void cambiarEstado(
            Pedido pedido, Usuario usuario,
            String estado, String comentario) {

        String actual = pedido.getEstado();

        if ("cancelado".equals(estado)) {
            cancelarPedido(pedido, usuario, comentario);
            return;
        }

        if (!"PRODUCCION".equals(usuario.getRol().getNombre())) {
            throw new ConflictException(
                    "El usuario no puede realizar esta transición");
        }

        switch (estado) {
            case "aceptado" -> {
                validarEstadoActual(actual, "pendiente");
                aceptarPedido(pedido, usuario);
            }

            case "rechazado" -> {
                validarEstadoActual(actual, "pendiente");

                if (comentario == null || comentario.isBlank()) {
                    throw new ConflictException(
                            "Debe indicarse el motivo del rechazo");
                }
            }

            case "en_produccion" ->
                validarEstadoActual(actual, "aceptado");

            case "finalizado" ->
                validarEstadoActual(actual, "en_produccion");

            case "entregado" ->
                validarEstadoActual(actual, "finalizado");

            default -> throw new ConflictException(
                    "Transición de estado no permitida");
        }

        registrarEstado(pedido, estado, comentario, usuario);
    }

    /**
     * Ejecuta la operación validarPedido definida por este componente.
     * @param pedido parámetro de la operación
     * @param usuario parámetro de la operación
     */
    public void validarPedido(Pedido pedido, Usuario usuario) {
        List<Optimizacion> optimizaciones = obtenerOptimizaciones(pedido);

        String incidencia = validadorPedido.comprobarOptimizaciones(
                optimizaciones);

        if (incidencia == null
                && !gestorStockPedido.actualizarStock(
                        pedido, List.of(), optimizaciones, usuario)) {

            incidencia = "Stock insuficiente para aceptar el pedido";
        }

        if (incidencia != null) {
            registrarEstado(pedido, "pendiente", incidencia, null);
            return;
        }

        registrarEstado(pedido, "aceptado",
                "Validación automática satisfactoria", null);
    }

    /**
     * Ejecuta la operación registrarEstado definida por este componente.
     * @param pedido parámetro de la operación
     * @param estado parámetro de la operación
     * @param comentario parámetro de la operación
     * @param usuario parámetro de la operación
     */
    public void registrarEstado(
            Pedido pedido, String estado,
            String comentario, Usuario usuario) {

        pedido.setEstado(estado);

        PedidoEstado historial = new PedidoEstado();

        historial.setPedido(pedido);
        historial.setEstado(estado);
        historial.setComentario(comentario);
        historial.setUsuario(usuario);

        pedido.getHistorialEstados().add(
                pedidoEstadoRepository.saveAndFlush(historial));
    }

    /**
     * Ejecuta la operación validarPropietario definida por este componente.
     * @param pedido parámetro de la operación
     * @param usuario parámetro de la operación
     */
    public void validarPropietario(Pedido pedido, Usuario usuario) {
        if (!pedido.getPersona().getUsuario().getId()
                .equals(usuario.getId())) {

            throw new ConflictException(
                    "El pedido no pertenece al usuario");
        }
    }

    /**
     * Ejecuta la operación validarPedidoModificable definida por este componente.
     * @param pedido parámetro de la operación
     */
    public void validarPedidoModificable(Pedido pedido) {
        if (!"pendiente".equals(pedido.getEstado())
                && !"aceptado".equals(pedido.getEstado())) {

            throw new ConflictException(
                    "El estado actual no permite modificar el pedido");
        }

        if (plazoExpirado(pedido)) {
            throw new ConflictException(
                    "Ha expirado el plazo de modificación del pedido");
        }
    }

    /**
     * Ejecuta la operación iniciarProduccionAutomatica definida por este componente.
     */
    public void iniciarProduccionAutomatica() {
        LocalDateTime fechaLimite = LocalDateTime.now(ZoneOffset.UTC)
                .minusHours(PLAZO_MODIFICACION_HORAS);

        List<Integer> ids = pedidoRepository
                .findByEstadoAndFechaPedidoLessThanEqual(
                        "aceptado", fechaLimite
                )
                .stream()
                .map(Pedido::getId)
                .sorted()
                .toList();

        for (Integer id : ids) {
            Pedido pedido = entityManager.find(
                    Pedido.class, id, LockModeType.PESSIMISTIC_WRITE);

            if (pedido == null) {
                continue;
            }

            entityManager.refresh(pedido, LockModeType.PESSIMISTIC_WRITE);

            if ("aceptado".equals(pedido.getEstado())
                    && plazoExpirado(pedido)) {

                registrarEstado(pedido, "en_produccion",
                        "Entrada automática en producción por expiración "
                        + "del plazo de dos horas", null);
            }
        }
    }

    private void aceptarPedido(Pedido pedido, Usuario usuario) {
        List<Optimizacion> optimizaciones = obtenerOptimizaciones(pedido);

        String incidencia = validadorPedido.comprobarOptimizaciones(
                optimizaciones);

        if (incidencia != null) {
            throw new ConflictException(incidencia);
        }

        if (!gestorStockPedido.actualizarStock(
                pedido, List.of(), optimizaciones, usuario)) {

            throw new ConflictException("Stock insuficiente");
        }
    }

    private void cancelarPedido(
            Pedido pedido, Usuario usuario, String comentario) {

        validarPropietario(pedido, usuario);
        validarPedidoModificable(pedido);

        if ("aceptado".equals(pedido.getEstado())) {
            gestorStockPedido.actualizarStock(
                    pedido, obtenerOptimizaciones(pedido),
                    List.of(), usuario);
        }

        registrarEstado(pedido, "cancelado",
                comentario != null ? comentario
                        : "Pedido cancelado por el cliente", usuario);
    }

    private List<Optimizacion> obtenerOptimizaciones(Pedido pedido) {
        return pedido.getLineas().stream()
                .map(LineaPedido::getOptimizacion)
                .toList();
    }

    private boolean plazoExpirado(Pedido pedido) {
        return !LocalDateTime.now(ZoneOffset.UTC).isBefore(
                pedido.getFechaPedido().plusHours(PLAZO_MODIFICACION_HORAS));
    }

    private void validarEstadoActual(String actual, String esperado) {
        if (!esperado.equals(actual)) {
            throw new ConflictException(
                    "La transición no está permitida desde el estado " + actual);
        }
    }
}