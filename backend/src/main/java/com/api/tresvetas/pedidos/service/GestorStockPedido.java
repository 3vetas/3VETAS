package com.api.tresvetas.pedidos.service;

import com.api.tresvetas.catalogo.entity.MovimientoStock;
import com.api.tresvetas.catalogo.entity.Tablero;
import com.api.tresvetas.catalogo.entity.TipoMovimientoStock;
import com.api.tresvetas.catalogo.repository.MovimientoStockRepository;
import com.api.tresvetas.common.exception.base.NotFoundException;
import com.api.tresvetas.optimizaciones.entity.DetalleOptimizacion;
import com.api.tresvetas.optimizaciones.entity.Optimizacion;
import com.api.tresvetas.pedidos.entity.Pedido;
import com.api.tresvetas.usuarios.entity.Usuario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Actualiza las existencias de tableros asociadas a los cambios de estado de un pedido y registra los movimientos de stock correspondientes.
 *
 * @author Jabier Zurro Aduriz
 */
@Component
@RequiredArgsConstructor
public class GestorStockPedido {

    private final MovimientoStockRepository movimientoStockRepository;
    private final EntityManager entityManager;

    /**
     * Ejecuta la operación actualizarStock definida por este componente.
     * @param pedido parámetro de la operación
     * @param anteriores parámetro de la operación
     * @param nuevas parámetro de la operación
     * @param usuario parámetro de la operación
     * @return resultado de la operación
     */
    public boolean actualizarStock(
            Pedido pedido, List<Optimizacion> anteriores,
            List<Optimizacion> nuevas, Usuario usuario) {

        Map<Integer, Integer> diferencias = obtenerCantidades(nuevas);

        obtenerCantidades(anteriores).forEach(
                (id, cantidad) -> diferencias.merge(
                        id, -cantidad, Integer::sum));

        Map<Integer, Tablero> tableros = new TreeMap<>();

        for (var entrada : diferencias.entrySet()) {
            int diferencia = entrada.getValue();

            if (diferencia == 0) {
                continue;
            }

            Tablero tablero = entityManager.find(
                    Tablero.class, entrada.getKey(),
                    LockModeType.PESSIMISTIC_WRITE);

            if (tablero == null) {
                throw new NotFoundException("Tablero no encontrado");
            }

            entityManager.refresh(tablero, LockModeType.PESSIMISTIC_WRITE);

            if (diferencia > 0
                    && (!Boolean.TRUE.equals(tablero.getActivo())
                    || diferencia > tablero.getStockActual())) {

                return false;
            }

            tableros.put(tablero.getId(), tablero);
        }

        for (var entrada : tableros.entrySet()) {
            Tablero tablero = entrada.getValue();
            int diferencia = diferencias.get(entrada.getKey());

            tablero.setStockActual(tablero.getStockActual() - diferencia);

            MovimientoStock movimiento = new MovimientoStock();

            movimiento.setTablero(tablero);
            movimiento.setTipoMovimiento(diferencia > 0
                    ? TipoMovimientoStock.salida
                    : TipoMovimientoStock.entrada);
            movimiento.setCantidad(Math.abs(diferencia));
            movimiento.setUsuario(usuario);
            movimiento.setObservaciones(
                    "Actualización de existencias del pedido " + pedido.getId());

            movimientoStockRepository.save(movimiento);
        }

        return true;
    }

    private Map<Integer, Integer> obtenerCantidades(
            List<Optimizacion> optimizaciones) {

        Map<Integer, Integer> cantidades = new TreeMap<>();

        for (Optimizacion optimizacion : optimizaciones) {
            for (DetalleOptimizacion detalle : optimizacion.getDetalles()) {
                cantidades.merge(detalle.getTablero().getId(),
                        detalle.getCantidad(), Integer::sum);
            }
        }

        return cantidades;
    }
}